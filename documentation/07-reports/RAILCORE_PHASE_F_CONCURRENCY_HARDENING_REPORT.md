# RAILCORE Phase F Concurrency Hardening Report

**Date:** 2026-12-10  
**Scope:** Phase F booking/refund concurrency hardening only (code + tests + docs). No Phase G. No Ubuntu deploy. No schema change. No DB record deletion.

## 1. Backup / working state
- Timestamped backup (before edits): `backend/.backups/phase-f-concurrency-pre-20261210_003500/` (src, pom.xml, docs) and `client-frontend/.backups/phase-f-concurrency-pre-20261210_003500/` (src).
- Working tree: not a git repo (`git status` -> not a git repository). Working-tree state recorded by backup + this report.
- Changed files (Phase F hardening scope):
  - `backend/src/main/java/com/railcore/coa/repository/SimulatedBookingRepository.java`
  - `backend/src/main/java/com/railcore/coa/repository/SimulatedTrainServiceRepository.java`
  - `backend/src/main/java/com/railcore/coa/service/PassengerSimulationService.java`
  - `backend/src/main/java/com/railcore/coa/exception/GlobalExceptionHandler.java`
  - `backend/src/test/java/com/railcore/coa/service/PassengerConcurrencyServiceTest.java` (new)
  - docs/reports/task tracker/changelog (this report + updates)

## 2. Schema decision
- **No schema change applied.** No migration created/applied.
- `simulated_booking` already persists `quota` (verified in entity and live schema). Independent quota accounting was implemented using existing persisted `quota` field.
- Existing production-like smoke records were **not modified/deleted**.

## 3. Booking concurrency hardening (implemented)

### Locking/sequence
`PassengerSimulationService.book()` is `@Transactional` and now follows:
1. Begin transaction (Spring `@Transactional`).
2. Acquire pessimistic lock on active train-service row: `trainRepo.findActiveByIdForUpdate(trainServiceId)` (`PESSIMISTIC_WRITE` JPQL query).
3. Recalculate simulated availability **while holding the lock** via `computeAvailabilityLocked(...)` (no stale pre-lock result reused).
4. Count CONFIRMED bookings for the exact train + journey date + travel class + quota:
   `countByTrainServiceIdAndJourneyDateAndTravelClassAndQuotaAndBookingStatus(..., "CONFIRMED")`.
5. Reject with `ConflictException` (HTTP 409) if insufficient seats remain.
6. Persist booking and commit (lock released at transaction end).

`availability()` also uses `findActiveByIdForUpdate()` + `computeAvailabilityLocked()` under `@Transactional` so availability reads serialize with booking mutations for the same train row.

### Quota isolation
- Quota is normalized and included in both availability calculation and confirmed-booking count (`...AndQuotaAndBookingStatus`).
- GENERAL and TATKAL (and other supported quotas) use independent simulated inventory buckets because the booked-seat count is filtered by quota.
- The deterministic base component also includes quota (existing behavior retained).

### Lock/error handling
- `GlobalExceptionHandler` now maps `PessimisticLockingFailureException` / `CannotAcquireLockException` to HTTP 409 `CONFLICT` with retry-safe message.
- `DataIntegrityViolationException` mapped to HTTP 409 `CONFLICT` (safe fallback; no partial commit continuation).
- No DB exception is caught inside a transaction to continue work on a rollback-only transaction.

## 4. Refund concurrency hardening (implemented)

`PassengerSimulationService.refund()` is `@Transactional` and now follows:
1. Begin transaction.
2. Lock booking row by PNR: `bookingRepo.findByPnrForUpdate(pnr)` (`PESSIMISTIC_WRITE`).
3. Check existing refund by booking id.
4. If existing refund exists, return existing reference/stable result (idempotent).
5. If booking already REFUNDED/CANCELLED (and no existing refund row found), return consistent 409 conflict.
6. Otherwise create one refund and update booking to REFUNDED in same transaction (`saveAndFlush` refund, save booking).
7. Commit both changes together.

Duplicate refund rows remain prevented by existing DB unique constraint (`uq_sim_refund_booking`) as defense-in-depth; handler maps integrity conflicts to 409.

## 5. Automated tests added

New: `backend/src/test/java/com/railcore/coa/service/PassengerConcurrencyServiceTest.java` (`@SpringBootTest`, `@ActiveProfiles("test")`, isolated H2 test data; cleans its own tables in `@BeforeEach`).

- **A. Booking contention:** pre-fills bucket to leave exactly 1 simulated seat remaining, starts 2 concurrent booking requests (latch/barrier). Asserts exactly 1 success, exactly 1 conflict, and final confirmed count == available (no overbooking).
- **B. Quota isolation:** books GENERAL and verifies TATKAL availability unchanged; books TATKAL and verifies GENERAL unchanged; counts filtered by quota.
- **C. Refund concurrency/idempotency:** creates one booking, fires 4 concurrent refund requests. Asserts no unexpected exceptions, all returned same refund reference, exactly 1 refund row, booking ends REFUNDED.
- **D. Transaction integrity:** covered partially by transactional service design + existing rollback test pattern in suite (`SimulationExecutionRollbackTest` remains passing). A dedicated booking/refund forced-failure rollback test was **not added** in this pass (risk noted below).

### MySQL locking verification status
- **H2 tests:** PASS (see evidence). H2 validates service logic/transaction flow but **does NOT prove MySQL row-lock/pessimistic-lock behavior**.
- **MySQL integration concurrency tests:** **NOT VERIFIED / NOT EXECUTED**. Docker/Testcontainers not available in environment (`docker` command not found) and no isolated MySQL test schema was created to avoid touching local DB records. Per instructions, H2-only results are not claimed as MySQL locking proof.

## 6. Verification evidence

### Backend tests
- Command: `cd backend; mvn test`
- Result: **BUILD SUCCESS**
- **Tests run: 66, Failures: 0, Errors: 0, Skipped: 0**
- Includes new `PassengerConcurrencyServiceTest` (3 tests) and all existing Phase A-F tests.

### Backend package
- Command: `cd backend; mvn -DskipTests clean package`
- Result: **BUILD SUCCESS** (Total time 35.036 s, 2026-12-10T00:47:50+05:30)

### Frontend build
- Command: `cd client-frontend; npm run build`
- Result: **PASS** (`vite v6.4.6`, 36 modules transformed, built in 5.03s)

## 7. Limitations / remaining risks
- MySQL pessimistic-lock semantics not proven by automated MySQL integration test in this environment (**NOT VERIFIED**).
- Booking lock is on the train-service row (`SELECT ... FOR UPDATE` on train row). This serializes bookings for the same train (safe) but is broader than a per-(train,date,class,quota) bucket lock; acceptable for demo/low contention.
- Quota isolation is enforced by application query/count logic using persisted `quota`; there is no separate DB inventory table/constraint per bucket (no schema change approved).
- No dedicated forced-failure rollback test for booking/refund persistence paths added.
- Availability endpoint now takes a pessimistic lock (transactional) to avoid stale reads; this is stricter than before but may reduce concurrency.
- Existing local MySQL smoke records remain unchanged.

## 8. Final status
- Code-only hardening applied for booking/refund concurrency paths.
- No schema change. No DB record deletion. No Phase G. No Ubuntu deployment.
- H2 regression/concurrency-service tests pass; MySQL locking remains NOT VERIFIED by MySQL integration runtime.
