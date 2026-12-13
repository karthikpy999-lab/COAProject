# RAILCORE Phase F Concurrency Assessment (Read-Only)

**Date:** 2026-12-10  
**Scope:** Phase F booking/refund concurrency assessment only (no code/DB/schema/record changes, no migrations, no deploy, no Phase G)  
**Project:** `C:\Users\HP\RAILCORE-COA-PROJECT`

## 1. Existing implementation findings

### 1.1 Booking implementation (inspected)
Files inspected:
- `backend/src/main/java/com/railcore/coa/service/PassengerSimulationService.java`
- `backend/src/main/java/com/railcore/coa/controller/PassengerClientController.java`
- `backend/src/main/java/com/railcore/coa/repository/SimulatedBookingRepository.java`
- `backend/src/main/java/com/railcore/coa/repository/SimulatedTrainServiceRepository.java`
- `backend/src/main/java/com/railcore/coa/entity/SimulatedBookingEntity.java`
- `backend/src/main/java/com/railcore/coa/entity/SimulatedTrainServiceEntity.java`
- `backend/src/main/java/com/railcore/coa/entity/SimulatedRefundEntity.java`
- `backend/src/main/java/com/railcore/coa/exception/GlobalExceptionHandler.java`
- `backend/database/04_phase_f_passenger_simulation.sql`
- Existing concurrency test reference: `backend/src/test/java/com/railcore/coa/service/SimulationExecutionConcurrencyTest.java`

Current booking flow (`PassengerSimulationService.book()`, `@Transactional`):
1. Validates request.
2. Loads active train (`findByIdAndActiveTrue`).
3. Validates class.
4. Computes availability via `computeAvailability()`:
   - `base = 60` (hardcoded)
   - `booked = countByTrainServiceIdAndJourneyDateAndTravelClassAndBookingStatus(..., CONFIRMED)`
   - deterministic hash component
   - `seats = max(0, base - deterministic - booked * passengers)`
5. If not available -> throws `ConflictException`.
6. Generates PNR (`existsByPnr` retry loop) and inserts new `SimulatedBookingEntity` with status `CONFIRMED`.
7. Saves booking and returns response.

Observed concurrency controls:
- No `@Version` optimistic locking fields on booking/refund/train entities.
- No repository `@Lock` / pessimistic lock methods.
- No `synchronized`/application lock.
- No DB unique business constraint for “seat inventory” (inventory is derived, not stored).
- No idempotency key/request identifier for booking creation.
- Transaction isolation is default (not explicitly set).

### 1.2 Refund implementation (inspected)
Current refund flow (`PassengerSimulationService.refund()`, `@Transactional`):
1. Normalizes/validates PNR.
2. Loads booking by PNR (404 if missing).
3. Looks up existing refund by `booking_id`; if present returns existing refund response (idempotent response path).
4. Rejects if booking already REFUNDED/CANCELLED.
5. Generates refund reference (`existsByRefundReference` retry loop).
6. Inserts `SimulatedRefundEntity` (COMPLETED, 75% amount) and updates booking status to `REFUNDED`.

DB protections present:
- `simulated_booking.pnr` unique.
- `simulated_refund.booking_id` unique (`uq_sim_refund_booking`) — prevents duplicate refund rows per booking.
- `simulated_refund.refund_reference` unique.
- `simulated_booking.booking_status` CHECK and `simulated_refund.refund_status` CHECK.

### 1.3 Relevant constraint evidence
- `simulated_booking`: PK, unique PNR, FK train_service_id SET NULL, indexes scope/pnr/status, checks passenger_count 1..6 and booking_status in CONFIRMED/CANCELLED/REFUNDED.
- `simulated_refund`: PK, unique booking_id, unique refund_reference, FK booking_id CASCADE, check refund_status in INITIATED/COMPLETED/REJECTED.
- No inventory/capacity table, no per-train/date/class/quota allocation row, no version columns.

## 2. Reproducible race-condition explanations (reasoned)

### RC-1: Concurrent bookings can exceed simulated availability (real race)
**Why possible:**
- Availability is computed from a `COUNT(*)` of CONFIRMED bookings plus deterministic formula.
- Two transactions (T1, T2) can both read the same count (e.g., remaining = 1 seat) before either inserts.
- Both pass the availability check and both insert CONFIRMED bookings.
- No DB constraint enforces “remaining seats >= passengerCount” because remaining seats are not represented as a constrained stored value.

**Reproducible scenario (conceptual):**
- Seed one active train (e.g., CC class).
- Choose date/class/quota/passengers such that `computeAvailability()` returns `seatsAvailable == 1`.
- Start a latch/barrier in test so two threads call `POST /api/v1/client/bookings` for same train/date/class/quota with `passengerCount=1` at the same time.
- Expected bad outcome without hardening: both return 201/CONFIRMED and DB ends with +2 CONFIRMED bookings (capacity exceeded by 1).

**Impact:** simulated availability guarantee can be violated under concurrency.

### RC-2: Concurrent refund requests (duplicate-row protection exists, response consistency risk)
**Why possible:**
- T1 and T2 both find no existing refund (`findByBookingId` returns empty).
- Both proceed past “already refunded/cancelled” check.
- Both create refund entities and try to insert.
- DB unique `uq_sim_refund_booking` allows only one insert to commit.

**Likely outcomes with current code:**
- One request succeeds (COMPLETED, booking REFUNDED).
- Other request may fail with a DB integrity/constraint exception during flush/commit.
- `GlobalExceptionHandler` has no explicit `DataIntegrityViolationException` mapping; it likely falls to generic `Exception` -> **500 INTERNAL_ERROR** (not clean idempotent 200/409).

**State consistency:** DB state remains consistent (only one refund row due unique constraint). API behavior may be inconsistent (success + 500) under race.

### RC-3: PNR/refund-reference generation race
- PNR/refund reference use check-then-insert with random/time suffix retry.
- Unique constraints exist (`pnr`, `refund_reference`), so duplicates are blocked at DB.
- But if a collision slips through the timing window, save may throw integrity exception; no explicit retry-on-constraint for insert. Probability is low, but handling is not fully hardened.

### RC-4: Check-then-act window is the core issue
- For booking, the critical invariant (do not exceed simulated seats) is computed in app memory from mutable aggregate state.
- For refund, invariant is “at most one refund per booking” and is protected by DB unique constraint but not translated into clean application-level idempotency under race.

## 3. Recommended backend changes (safe, minimal)

### Recommendation A (preferred, no schema change): serialize booking decisions per inventory bucket
Implement booking hardening without schema change by introducing a **transactional critical section** for the same simulated-inventory bucket:

**Bucket key:** `(train_service_id, journey_date, travel_class, booking_status='CONFIRMED')` (and quota only if quota is intended to affect capacity; currently quota affects deterministic seats but booked count query ignores quota — see note below).

Suggested approach:
1. In `book()`, keep `@Transactional` (default is acceptable; explicit `REQUIRED`).
2. Acquire a MySQL named lock per bucket before availability check/count:
   - `SELECT GET_LOCK(CONCAT('railcore:booking:', trainId, ':', journeyDate, ':', travelClass), <timeoutSeconds>)`
   - Release with `RELEASE_LOCK(...)` in finally (or after transaction boundary as appropriate). Use a repository/native query helper.
3. Recompute availability **after** lock acquisition.
4. Insert booking only if still available.
5. Ensure lock release on all paths (success/exception).

Why this fits current architecture:
- No schema change.
- Works with existing MySQL.
- Preserves current derived-availability model.
- Avoids complex inventory table redesign.

Cautions:
- Named locks are connection/session-scoped; must use same DB connection and guaranteed release.
- Need timeout handling (`GET_LOCK` returns 0/null) -> map to 409/503 style conflict (“please retry”).
- Must include bucket dimensions consistent with business rule.

### Recommendation B (no schema change): make refund race idempotent at API level
1. Keep existing pre-check (`findByBookingId`) for fast path.
2. Wrap refund creation in try/catch for `DataIntegrityViolationException` (or Spring’s constraint exception).
3. On constraint violation for booking refund uniqueness, re-read existing refund and return it as success (idempotent 200) if present.
4. Optionally also catch unique refund-reference collision and regenerate/retry once.
5. Add `@ExceptionHandler(DataIntegrityViolationException.class)` mapping as fallback (409/clean message), but prefer idempotent success for duplicate refund.

This gives clean behavior under race without schema change.

### Recommendation C (optional defense-in-depth): pessimistic row lock on booking row during refund
- Add repo method to load booking with `PESSIMISTIC_WRITE` (`findByPnrForUpdate`).
- In refund transaction: lock booking row, check status/existing refund, insert refund, update booking.
- DB unique constraint remains the final guard.
- No schema change.

### Important business-rule note (must confirm before implementation)
`computeAvailability()` uses `quota` in deterministic seat calculation but `booked` count query ignores quota (`countByTrainServiceIdAndJourneyDateAndTravelClassAndBookingStatus`). This means quota currently affects initial deterministic availability but not consumed-seat accounting. Concurrent hardening must preserve or deliberately correct this rule. If quota should be isolated, bucket/counting must include quota (and repository query needs quota parameter) — **code change only, no schema change**. This is a logic decision requiring confirmation.

## 4. Database change decision

### Can hardening be implemented without schema change?
**Yes, for the minimal safe fix.**

- **Booking race:** can be mitigated with MySQL named lock per inventory bucket (no schema change). Also possible with booking-row locks only if an inventory row existed, but no such row exists today.
- **Refund race:** already protected against duplicate rows by existing unique constraint on `booking_id`; only application exception handling/idempotency response needs code changes.

### When a schema change would be necessary
A schema change becomes necessary only if we want **DB-enforced inventory correctness** (stronger than app lock), e.g.:
- Add `simulated_seat_allocation` (or inventory) table with one row per `(train_service_id, journey_date, travel_class[, quota])`, `total_seats`, `booked_seats`, version/updated_at.
- Enforce check `booked_seats <= total_seats` and/or update with conditional SQL (`WHERE booked_seats + :n <= total_seats`).
- Use `SELECT ... FOR UPDATE` on that row during booking.

This is **not required** for minimal hardening, but is the strongest long-term design.

### If schema change were requested (NOT approved / NOT applied)
**Exact additive SQL proposal (example only):**
```sql
CREATE TABLE IF NOT EXISTS simulated_seat_allocation (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    train_service_id BIGINT NOT NULL,
    journey_date DATE NOT NULL,
    travel_class VARCHAR(40) NOT NULL,
    quota VARCHAR(40) NOT NULL,
    total_seats INT NOT NULL,
    booked_seats INT NOT NULL DEFAULT 0,
    simulated BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uq_sim_seat_alloc UNIQUE (train_service_id, journey_date, travel_class, quota),
    CONSTRAINT fk_sim_seat_alloc_train FOREIGN KEY (train_service_id) REFERENCES simulated_train_service(id) ON DELETE CASCADE,
    CONSTRAINT chk_sim_seat_alloc_total CHECK (total_seats >= 0),
    CONSTRAINT chk_sim_seat_alloc_booked CHECK (booked_seats >= 0 AND booked_seats <= total_seats)
) ENGINE=InnoDB;
```

**Why existing constraints are insufficient for DB-enforced booking capacity:** existing uniqueness/checks protect row identity and refund duplication, but no table stores mutable remaining/booked seat counters with a constraint; availability is derived from a count + formula in service code.

**Risks:** migration/backfill complexity, defining authoritative total seats (currently formula-based/deterministic), compatibility with existing booking rows, transactional update logic changes, need to reconcile quota dimension. **Requires explicit approval before implementation.**

## 5. Proposed automated tests (no production-like DB writes in assessment)

### T1 - Concurrent booking race (final-seat contention)
- Setup (H2 test profile): one train, fixed date/class/quota where availability computes to exactly 1 seat.
- Use `CountDownLatch`/barrier + `ExecutorService` to start 2 (or N) simultaneous `book()` calls.
- Assert:
  - exactly 1 success (201/CONFIRMED)
  - others fail with 409 CONFLICT (not 500)
  - `simulated_booking` count for bucket increased by exactly 1
  - no overbooking beyond computed availability

### T2 - Multiple identical refund requests
- Setup: one confirmed booking.
- Fire 3-10 concurrent refund requests for same PNR.
- Assert:
  - all responses are clean/idempotent (all 200 with same refund reference) OR one 200 and others 409 with clean message (choose contract; prefer idempotent 200)
  - exactly 1 row in `simulated_refund`
  - booking status is REFUNDED
  - refund amount/reference stable

### T3 - Booking/refund transaction rollback
- Force failure after partial operation (e.g., mock repository save throws / simulate duplicate reference path / invalid state).
- Assert no partial booking/refund persisted (counts unchanged, booking status unchanged).

### T4 - Correct final booking/refund record counts under mixed concurrency
- Run mixed concurrent bookings + refund attempts.
- Assert final counts match accepted operations only; no duplicate refund rows; statuses consistent.

### T5 - Existing Phase A–F regression
- Run full `mvn test` (all existing suites including `PassengerClientApiTest`, simulation APIs/engines, health/config).
- Run frontend `npm run build`.
- No source/DB changes in assessment; tests proposed only.

## 6. Risks and limitations

- **Current risk (confirmed by code):** booking overbooking race is possible.
- **Current risk (confirmed by code):** refund race can produce inconsistent API response (possible 500) while DB remains protected by unique constraint.
- **Named-lock approach limitations:** session/connection affinity matters; lock name length/timeout/release discipline required; deadlock/timeout handling needed.
- **Inventory-model limitation:** availability is formula-based (`base 60 - deterministic - booked*passengers`), not a persisted inventory source of truth.
- **Quota accounting ambiguity:** quota influences deterministic availability but not booked-count query; must be clarified.
- **No automated concurrency test currently exists for booking/refund** (only simulation-run concurrency test exists).
- **Assessment did not execute mutating DB tests** against local production-like DB.

## 7. Exact implementation plan (after approval)

1. **Approval gate:** confirm no schema change (preferred) and confirm quota accounting rule.
2. **Booking hardening (no schema):** add repository/helper for MySQL named lock acquire/release (or JDBC template). In `book()`, lock per bucket, re-check availability inside lock/transaction, then save.
3. **Refund hardening (no schema):** handle `DataIntegrityViolationException` on refund insert by re-reading existing refund and returning idempotent success; optionally map constraint exceptions in `GlobalExceptionHandler`.
4. **Optional:** add PESSIMISTIC_WRITE booking fetch for refund path.
5. **Add tests (H2):** T1-T4 new concurrency/idempotency tests; keep existing tests unchanged.
6. **Run verification:** `mvn test`, `mvn -DskipTests clean package` (backend); `npm run build` (frontend). No destructive DB ops.
7. **Update docs/report** with evidence and residual risks.
8. **Do not start Phase G / no Ubuntu deploy.**

**Assessment status:** complete. No code/schema/DB records changed. Waiting for explicit approval before any implementation.
