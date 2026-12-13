# RAILCORE Phase F MySQL Concurrency Root-Cause Report (Read-Only Diagnosis)

**Date:** 2026-12-10  
**Phase:** MySQL concurrency failure diagnosis (READ-ONLY)  
**Scope constraint:** No source/config/DB schema/DB record changes. No new concurrency test run. No `railcore_coa_phasef_test` drop/recreate. No `railcore_coa` touched. No Ubuntu/Phase G.

## 1. Reviewed evidence (exact failed scenario)

Source: `documentation/07-reports/RAILCORE_PHASE_F_MYSQL_VERIFICATION_REPORT.md`.

### Failing requests (as reported)
- Endpoint: `POST /api/v1/client/bookings`
- Test DB (isolated): `railcore_coa_phasef_test`
- Train: `trainServiceId=1005` (`12007`, `Shatabdi Express (Demo)`, classes `["CC","2S"]`)
- Date: `2026-12-30`
- Class: `CC`
- Quota: `GENERAL`
- passengerCount: `1`
- Setup: 19 sequential prefill bookings succeeded (HTTP 201), availability became `AVAILABLE, seatsAvailable=1`.
- Race: 2 simultaneous booking requests with same payload/train/date/class/quota.

### Actual result
- Request 1: **HTTP 500** body `{"success":false,"simulated":false,"data":null,"error":{"code":"INTERNAL_ERROR","message":"Unexpected server error","details":[]},"timestamp":"2026-12-09T19:36:30.570053300Z","path":"/api/v1/client/bookings"}`
- Request 2: **HTTP 500** body `{"success":false,"simulated":false,"data":null,"error":{"code":"INTERNAL_ERROR","message":"Unexpected server error","details":[]},"timestamp":"2026-12-09T19:36:30.590288700Z","path":"/api/v1/client/bookings"}`
- No overbooking: DB count remained `CONFIRMED GENERAL = 19` (19 total, 0 refunded) for train 1005 / 2026-12-30 / CC / GENERAL.

### What this proves
- Both requests reached Spring MVC and were handled by `GlobalExceptionHandler.handleUnexpected(...)` (that handler returns the exact `INTERNAL_ERROR`/`Unexpected server error` envelope).
- The safety invariant held (no extra CONFIRMED row). But expected behavior (`1 x 201`, `1 x 409`) did **not** occur.

## 2. Live isolated-DB state inspection (read-only)

Inspected `railcore_coa_phasef_test` only (read-only SELECT/SHOW/information_schema). No writes.

- `simulated_train_service` row exists: `id=1005, train_number=12007, active=1, simulated=1`.
- `simulated_booking` rows: 19 rows, all `CONFIRMED`, all `GENERAL`, all `train_service_id=1005`, `journey_date=2026-12-30`, `travel_class=CC`, `passenger_count=1`.
- `simulated_refund`: 0 rows.
- Schema matches entity mappings (see section 5): `quota` column present (`varchar(40) NOT NULL`), booking status/checks/FKs/indexes present as expected.
- MySQL runtime: `@@transaction_isolation=REPEATABLE-READ`, `@@innodb_lock_wait_timeout=50`.

`railcore_coa` was not modified; post-test report confirms baseline match (1 booking / 1 refund).

## 3. Code path inspected

### Booking path
- `PassengerClientController.book(...)` (`backend/src/main/java/com/railcore/coa/controller/PassengerClientController.java`)
  - `@PostMapping("/bookings")`, `@Valid @RequestBody BookingRequest`, returns `201` with `ApiResponse.ok(service.book(request), true, path)`.
- `PassengerSimulationService.book(...)` (`.../service/PassengerSimulationService.java`)
  - `@Transactional`
  - validates request
  - `trainRepo.findActiveByIdForUpdate(req.getTrainServiceId())` (PESSIMISTIC_WRITE) or throws `NotFoundException`
  - validates class
  - normalizes class/quota
  - `computeAvailabilityLocked(train, date, travelClass, quota, passengerCount)` under same tx/lock
  - if not available -> throws `ConflictException` (should map to 409)
  - creates booking, sets PNR via `generateUniquePnr()`, saves, returns response
- `computeAvailabilityLocked(...)`
  - counts confirmed bookings by `bookingRepo.countByTrainServiceIdAndJourneyDateAndTravelClassAndQuotaAndBookingStatus(trainId,date,cls,q,"CONFIRMED")`
  - deterministic seats formula: `base(60) - floorMod(Objects.hash(trainId,date,cls,q),45) - booked*passengers`
  - For the real case: hash=`361991290`, deterministic=`40`, booked=`19`, passengers=`1` => seats=`1` (reproduced with local Java). This matches the observed availability probe (`seatsAvailable=1`).

### Locking/repository
- `SimulatedTrainServiceRepository.findActiveByIdForUpdate` (`.../repository/SimulatedTrainServiceRepository.java`)
  - `@Lock(LockModeType.PESSIMISTIC_WRITE)`
  - `@Query("select t from SimulatedTrainServiceEntity t where t.id = :id and t.active = true")`
- `SimulatedBookingRepository.countByTrainServiceIdAndJourneyDateAndTravelClassAndQuotaAndBookingStatus(...)` derived query.
- `SimulatedBookingRepository.existsByPnr(...)` used by PNR generation.

### Exception mapping
- `GlobalExceptionHandler` (`.../exception/GlobalExceptionHandler.java`) maps:
  - validation -> 400
  - bad request/malformed -> 400
  - not found -> 404
  - `ConflictException` -> 409
  - `PessimisticLockingFailureException`, `CannotAcquireLockException` -> 409
  - `DataIntegrityViolationException` -> 409
  - any other `Exception` -> 500 `INTERNAL_ERROR` and logs `log.error("Unhandled error ...", ex)`.

### Configuration
- `application.yml`: MySQL datasource, `spring.jpa.hibernate.ddl-auto: validate`, `open-in-view: false`, no explicit dialect/lock timeout/transaction isolation overrides.

## 4. Root-cause assessment

## Root cause: **NOT CONFIRMED (stack trace missing)**

The exact exception that triggered the two 500 responses is **not established** because the failing process's exception log/stack trace was not preserved.

### What is ruled out / constrained by evidence

| Hypothesis | Evidence | Status |
|---|---|---|
| Both requests succeeded but response was lost | DB shows 19 confirmed (no +1/+2) | Ruled out |
| Overbooking due to missing lock | DB remained 19, not 20/21 | Ruled out as outcome; lock may still have caused errors |
| Validation failure (400) | Response was 500 INTERNAL_ERROR | Ruled out |
| `ConflictException` not mapped | Handler maps `ConflictException` -> 409 | Ruled out (if thrown) |
| Schema missing `quota` in test DB | `quota` column exists; counts/query shape matches; prefill 19 bookings succeeded | Ruled out |
| Wrong DB target (`railcore_coa`) | Health checks used test DB; test data present in test DB; prod baseline unchanged | Ruled out |
| Lock wait timeout (50s) obvious from timing | Both 500s returned within same second (~20ms apart in timestamps) | Unlikely; timeout would normally block ~50s |
| Deadlock | Possible in theory, but no deadlock evidence/log; only one explicit row lock (`train_service_id=1005`) | Unconfirmed |
| Pessimistic lock query invalid for MySQL/Hibernate | `findActiveByIdForUpdate` is simple JPQL + `@Lock(PESSIMISTIC_WRITE)`; app booted and prefill worked (same code path used for prefill bookings) | Unlikely as primary cause |
| Availability formula bug for this case | Recomputed manually: seats=1 at 19 booked; prefill/availability probe matched | Ruled out |

### Most plausible candidates (unproven)

1. **Unexpected runtime exception inside `book()` before/around PNR generation or persistence** (e.g., null/constraint/mapping issue) — but prefill used same code path and succeeded 19 times; only the two concurrent requests failed. This makes a pure deterministic data bug less likely.
2. **Concurrency-specific JPA/transaction exception not mapped to 409** despite handler mappings. Candidates: a Spring/Hibernate exception type not covered by the three mapped DAO exceptions; or an exception wrapped in a type not matched by current handlers. `PessimisticLockException`/`LockTimeoutException` from JPA are Spring-translated in many cases, but mapping coverage is not proven for this runtime.
3. **Deadlock/lock acquisition failure surfaced as an unmapped exception type**. MySQL is REPEATABLE-READ with InnoDB; two txns locking same PK row should serialize, not deadlock by themselves. Deadlock is less likely than contention.
4. **Transaction marked rollback-only / flush/commit-time exception after an internal conflict**. Both failed with 500 (not one 409). That contradicts the expected "one wins, one conflicts" shape.
5. **Connection/resource issue during high-contention moment** (less likely; immediate 500s, app remained up for later checks).

### Why "both 500" is important
The intended design should produce **at most 1 successful booking** and any competing request should become **409**. Getting **500/500** means either:
- both requests failed before/at the lock boundary with the same unexpected error, or
- both entered a failing path unrelated to normal seat conflict.

The missing stack trace is the blocker for a definitive root cause.

## 5. Schema/mapping compatibility check (read-only)

Checked `simulated_booking` / `simulated_train_service` columns in `railcore_coa_phasef_test` against entities.

- `SimulatedBookingEntity` fields map to existing columns: `id, pnr, client_scope_key, train_service_id, train_number, train_name, source_station, destination_station, journey_date, travel_class, quota, passenger_count, passenger_name, booking_status, fare_amount_inr, currency, simulated, notes, created_at, updated_at` — **present**.
- Required/nullable/nullability aligns (entity marks required fields non-null; DB columns are NOT NULL where expected).
- `train_service_id` is nullable in both (matches `ON DELETE SET NULL` FK).
- `simulated_train_service` columns also align with `SimulatedTrainServiceEntity`.
- `ddl-auto: validate` was active and app started/served health and prefill bookings successfully against test DB.

**Conclusion:** No schema/entity mismatch was found from available evidence.

## 6. Missing evidence (exact)

1. **Original stack trace/exception class** for the two 500 responses (the critical missing artifact).
2. **Server log lines around 2026-12-10 01:06:30 +05:30 / 2026-12-09T19:36:30Z** from the process that served the race (PID 2960 in that run).
3. Confirmation of which process/port handled the race (report context indicates 18084 test app).
4. SQL/lock log (optional) showing lock wait/deadlock if any.

## 7. Safest way to capture evidence in future (no code/DB changes, no password in CLI args)

1. **Use environment variables only** for DB creds/URL (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `SERVER_PORT`) — never `--spring.datasource.password=...`.
2. Start app with redirected logs to files:
   - `Start-Process java -ArgumentList @('-jar','...jar') -RedirectStandardOutput <out.log> -RedirectStandardError <err.log> -NoNewWindow -PassThru`
   - or use `cmd /c "java -jar ...jar >out.log 2>err.log"` with env vars pre-set in the same shell.
3. Confirm process command line contains **no password arg** (`Get-CimInstance Win32_Process ...` check).
4. Run only the failing race scenario (after prefill state already exists in preserved `railcore_coa_phasef_test`).
5. Capture:
   - HTTP status + response bodies for both requests.
   - SQL counts before/after.
   - `Select-String -Path out.log,err.log -Pattern 'ERROR|Exception|Caused by|Pessimistic|Lock|deadlock|rollback|constraint|booking' -Context 2,20`
   - relevant log window around request timestamps.
6. Keep all outputs in temp/report files without credentials.

## 8. Safest proposed correction (AFTER diagnosis is confirmed)

**Do not implement now.** Pending confirmed stack trace.

If stack trace confirms a lock-contention exception type not mapped by current handler:
- map that specific Spring/JPA exception to 409 in `GlobalExceptionHandler` (small, safe).

If stack trace confirms deadlock/lock-timeout behavior causing both requests to fail unexpectedly:
- keep pessimistic lock but add bounded retry only for clearly retryable lock failures, or adjust lock strategy; verify with MySQL race test.

If stack trace confirms transaction/flush ordering issue:
- adjust booking transaction flow (e.g., explicit flush/save ordering) minimally.

**No correction should be applied until the actual exception class/stack trace is captured.**

## 9. Regression tests required (when fix is proposed)

- Existing `PassengerConcurrencyServiceTest` (H2) still passing.
- MySQL isolated-DB race test: 2 concurrent bookings for last seat => 1x201 + 1x409, final confirmed count = initial available.
- MySQL concurrent refunds same PNR => no 500, 1 refund row, stable reference.
- MySQL quota isolation booking+count check.
- Full `mvn test` and frontend build.

## 10. Final diagnosis statement

- **Root cause established:** **No** (insufficient runtime evidence).
- **Definitive evidence available:** failing HTTP 500 bodies, timestamps, request parameters, DB pre/post counts, schema/entity match, code-path inspection, MySQL isolation/timeout settings.
- **Definitive evidence missing:** actual exception stack trace/log for the two 500 responses.
- **Safe next step:** capture logs securely (env vars only, no password CLI args) and rerun only the already-prepared last-seat race against preserved `railcore_coa_phasef_test` to obtain the stack trace.
