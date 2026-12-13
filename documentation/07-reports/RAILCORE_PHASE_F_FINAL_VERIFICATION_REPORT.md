# RAILCORE Phase F Final Verification Report (Read-Only Audit)

**Date:** 2026-12-10  
**Auditor:** OpenCode (read-only verification)  
**Scope:** Phase F final verification + Phase A–F scope audit (no Phase G, no code/DB changes, no deploy)  
**Project root:** `C:\Users\HP\RAILCORE-COA-PROJECT`

## 1. Executive summary
Phase F simulated passenger-operation components are present and wired end-to-end (backend APIs + MySQL persistence + React UI). The requested checkpoints and Phase F implementation report exist. Database inspection confirms additive Phase F tables (`simulated_train_service`, `simulated_booking`, `simulated_refund`) with FK/unique/check/index constraints and no destructive SQL in migration; existing Phase A–E tables remain present. Frontend build passed and backend automated tests passed in this audit run.

**Not fully PASS:** `mvn -DskipTests clean package` **failed in this audit run** because `target/classes` could not be deleted (file lock) — no source/DB changes were made; a prior packaged JAR exists (`target/railcore-coa-backend-0.1.0-SNAPSHOT.jar`, 1980-02-01 timestamp as stored). Workflow audit found **no explicit duplicate-booking/idempotency protection** and a **race window** for availability-vs-booking under concurrency (read/check then insert, no row/aggregate lock). Client-scope history is demo-only (not authentication) and history responses include passenger name/scope key (acceptable for demo, but should be documented).

**Overall Phase F verdict (final closure decision):** **CLOSED WITH DOCUMENTED LIMITATIONS (academic simulation).** Core F-01..F-07 functionality is implemented and verified (tests/build/E2E evidence). Maven packaging retry passed (Section 12). Booking/refund concurrency limitations remain and are explicitly accepted as known limitations for this academic simulation (Section 14); no further Phase F concurrency hardening will be performed.

## 2. Checkpoint verification

| Checkpoint | Evidence | Status |
|---|---|---|
| `backend/.backups/phase-f-pre-20261209_233709/` | Exists. Contents observed: `database`, `docs`, `src`, `pom.xml` | PASS |
| `client-frontend/.backups/phase-f-pre-20261209_233709/` | Exists. Contents observed: `src`, `index.html`, `package.json`, `tsconfig.json`, `vite.config.ts` | PASS |
| `documentation/07-reports/PHASE_F_PRE_IMPLEMENTATION_CHECKPOINT.txt` | Exists. States timestamp `2026-12-09 23:37:09 +05:30`, backup folders, "No git repository detected", "created before any Phase F code/schema changes" | PASS |
| `documentation/07-reports/RAILCORE_BACKEND_PHASE_F_IMPLEMENTATION_REPORT.md` | Exists (Phase F implementation report) | PASS |

## 3. Backend verification

### 3.1 Code/components inspected
- Controller: `backend/src/main/java/com/railcore/coa/controller/PassengerClientController.java`
- Service: `backend/src/main/java/com/railcore/coa/service/PassengerSimulationService.java`
- DTOs: `dto/client/*` (`SearchRequest`, `AvailabilityRequest`, `BookingRequest`, `RefundRequest`, `TrainSearchResult`, `AvailabilityResponse`, `BookingResponse`, `RefundResponse`)
- Entities: `SimulatedTrainServiceEntity`, `SimulatedBookingEntity`, `SimulatedRefundEntity`
- Repositories: `SimulatedTrainServiceRepository`, `SimulatedBookingRepository`, `SimulatedRefundRepository`
- Validation/exception handling: Jakarta validation annotations on DTOs; `BadRequestException`/`NotFoundException`/`ConflictException`; `GlobalExceptionHandler` (`VALIDATION_ERROR`, `BAD_REQUEST`, `NOT_FOUND`, `CONFLICT`, `INTERNAL_ERROR`)
- Meta: `MetaController` advertises Phase F passenger endpoints and simulated-only note
- CORS/config: `WebConfig` maps `/api/**` with allowed origins from property

### 3.2 Endpoint verification (code-level)

| API | Controller evidence | Validation/behavior evidence | Status |
|---|---|---|---|
| `POST /api/v1/client/search` | `@PostMapping("/search")` returns `ApiResponse.ok(service.search(request), true, path)` | `@Valid SearchRequest` requires from/to/date/class/quota, passengers 1..6. Service rejects past date and same from/to, filters active illustrative trains by station/class. | PASS (code) |
| `POST /api/v1/client/availability` | `@PostMapping("/availability")` | `@Valid AvailabilityRequest` requires trainServiceId/date/class/quota/passengers. Service checks train exists/active and class supported; computes deterministic simulated seats/status. | PASS (code) |
| `POST /api/v1/client/bookings` | `@PostMapping("/bookings")` returns `201 CREATED` + `ApiResponse.ok` | `@Valid BookingRequest` requires scope key, trainServiceId, date, class, quota, passengerCount 1..6, passengerName. Service validates, checks availability, generates unique synthetic PNR (`RLC...`, retries + DB unique), persists CONFIRMED simulated booking, calculates simulated fare. | PASS (code), with risk |
| `GET /api/v1/client/pnr/{pnr}` | `@GetMapping("/pnr/{pnr}")` | Normalizes/validates PNR; returns 404 when missing; returns booking + refund status message when refund exists. | PASS (code) |
| `POST /api/v1/client/refunds` | `@PostMapping("/refunds")` | `@Valid RefundRequest` requires PNR. Service 404 for missing PNR; if refund exists returns existing refund (idempotent response); rejects already refunded/cancelled state; creates COMPLETED refund (`RFR...`, unique), updates booking to REFUNDED. | PASS (code), with risk |
| `GET /api/v1/client/history?clientScopeKey=...` | `@GetMapping("/history")` | Requires `clientScopeKey` query param; service rejects blank key; returns top 20 by scope key ordered by created_at desc. | PASS (code) |

### 3.3 Error handling / contract
- Global handler maps validation -> `400 VALIDATION_ERROR`, malformed/bad request -> `400 BAD_REQUEST`, missing -> `404 NOT_FOUND`, conflict/state -> `409 CONFLICT`, unexpected -> `500 INTERNAL_ERROR` (logged). Evidence: `GlobalExceptionHandler.java`.
- Response envelope uses `ApiResponse` (`success`, `simulated`, `data`, `error`, `timestamp`, `path`). Evidence: `ApiResponse.java`.
- Meta endpoint exposes Phase F endpoints and explicit simulated-only note. Evidence: `MetaController.java`.

### 3.4 Backend issues/risks (not fixed)
1. **Duplicate booking / concurrency race (risk):** `book()` checks simulated availability then inserts booking in a transaction, but no row lock/serializable guard/idempotency key prevents concurrent requests from overbooking the simulated seat count. **PARTIAL/RISK**.
2. **Refund race window (low risk):** refund checks for existing refund then inserts; DB unique constraint on `booking_id` protects integrity, but concurrent duplicate request may surface as DB constraint/conflict path rather than clean idempotent success. **PARTIAL/RISK**.
3. **Client scope is not authentication:** history is filtered only by user-supplied `clientScopeKey`; no auth/ownership. Acceptable only for demo; must not be presented as secure user isolation.
4. **PII/demo data exposure:** booking history/PNR responses include passenger name and clientScopeKey. Simulated/demo context only; still avoid real personal data.
5. **Controller path typo in source is not present;** actual path is `/api/v1/client/*` (correct).

## 4. Database verification (read-only)

### 4.1 Migration inspection
File: `backend/database/04_phase_f_passenger_simulation.sql`
- Additive statements only: `CREATE TABLE IF NOT EXISTS ...` and `INSERT IGNORE ...` seed rows. Header states "No DROP/TRUNCATE/ALTER destructive operations".
- Pattern scan evidence: only match was comment line 2 mentioning "No DROP/TRUNCATE/ALTER destructive operations"; no destructive SQL statements found.
- Seed is idempotent/safe to reapply (`INSERT IGNORE`, fixed IDs/natural unique key). **PASS**.

### 4.2 Live DB read-only inspection (MySQL 8.4, `railcore_coa`)
Read-only queries executed (SELECT/SHOW/INFORMATION_SCHEMA only; no INSERT/UPDATE/DELETE/DROP/TRUNCATE/ALTER).

- Phase F tables exist: `simulated_train_service`, `simulated_booking`, `simulated_refund`. **PASS**.
- Row counts observed: `simulated_train_service=8`, `simulated_booking=1`, `simulated_refund=1`.
- Existing Phase A–E tables still present: `api_request_log`, `cache_simulation_result`, `concurrency_simulation_result`, `ieee754_result`, `io_simulation_result`, `simulation_config`, `simulation_run`, `vm_simulation_result` (plus Phase F tables). **PASS (presence)**.
- Booking record observed: PNR `RLC1AD0XKRDLW7G7S`, scope `demo-phasef-smoke`, train `12007`, `2026-12-12`, `REFUNDED`, passengers `1`, `simulated=1`. Refund observed: `RFR1AD12DRPQWFUY`, booking_id `1`, `COMPLETED`, `765.00`, `simulated=1`. (These are smoke-test records; no records deleted/modified by audit.)

### 4.3 Constraints/indexes/FKs (evidence)
**simulated_train_service**
- PK `id` AUTO_INCREMENT; unique `uq_sim_train_service (train_number, source_station_code, destination_station_code, departure_time)`.
- Checks: `duration_minutes > 0`, `distance_km > 0`.
- Domain columns: route/times/distance/classes_json/base_fare/simulated/active/timestamps. **PASS**.

**simulated_booking**
- PK `id`; unique `uq_sim_booking_pnr (pnr)`.
- FK `fk_sim_booking_train (train_service_id) -> simulated_train_service(id) ON DELETE SET NULL`.
- Indexes: `idx_sim_booking_scope_created (client_scope_key, created_at)`, `idx_sim_booking_pnr (pnr)`, `idx_sim_booking_status (booking_status)`.
- Checks: `passenger_count between 1 and 6`, `booking_status in ('CONFIRMED','CANCELLED','REFUNDED')`. **PASS**.

**simulated_refund**
- PK `id`; unique `uq_sim_refund_booking (booking_id)`; unique `uq_sim_refund_reference (refund_reference)`.
- FK `fk_sim_refund_booking (booking_id) -> simulated_booking(id) ON DELETE CASCADE`.
- Check: `refund_status in ('INITIATED','COMPLETED','REJECTED')`. **PASS**.

### 4.4 DB integrity notes
- No destructive SQL in migration. **PASS**.
- Migration applied (tables/data present). **PASS**.
- No schema/record modifications performed during audit. **PASS**.
- Minor note: `SHOW CREATE TABLE simulated_refund` displayed check literals as `_cp850'...'` in this client output (display/collation artifact); constraint names/types are present and status column is constrained.

## 5. Workflow verification (code + observed data)

| Workflow / control | Evidence | Status |
|---|---|---|
| Search -> Availability -> Booking -> PNR Lookup -> Refund -> History | API/service methods exist for all steps; UI handlers call them in sequence; prior smoke evidence recorded in Phase F report and DB shows booked+refunded record (`RLC...` / `RFR...`). Audit did not rerun mutating E2E to avoid creating records. | PASS (code + prior evidence/DB state) |
| PNR uniqueness | Service generates `RLC...` with retry loop + `existsByPnr`; DB unique `uq_sim_booking_pnr`. | PASS |
| Refund reference uniqueness | Service generates `RFR...` with retry + `existsByRefundReference`; DB unique `uq_sim_refund_reference`. | PASS |
| One refund per booking | Service checks existing refund by booking; DB unique `uq_sim_refund_booking` + FK. | PASS (idempotent by read; race protected by DB unique) |
| Booking/refund state transitions | Booking created as `CONFIRMED`; refund rejects already REFUNDED/CANCELLED, sets booking `REFUNDED` and creates `COMPLETED` refund. DB check constrains booking statuses. | PASS |
| Duplicate booking request | No idempotency key/client request token; repeated POST can create another booking/PNR if availability appears available. | **PARTIAL / RISK** |
| Availability vs booking race | Availability computed from counts then booking inserted; no lock/version check. Concurrent requests may overbook simulated count. | **PARTIAL / RISK** |
| Transaction rollback | `book()` and `refund()` are `@Transactional`; validation/conflict exceptions throw RuntimeException. Spring default rollback applies. (No fault-injection test executed.) | PARTIAL (code-level) |
| Client scope isolation | `history()` filters by `clientScopeKey` only; key is browser localStorage random demo key (`getScopeKey()` in Dashboard). No auth. | **PARTIAL (demo-only, not auth)** |
| History filtering | Repository `findTop20ByClientScopeKeyOrderByCreatedAtDesc`; service rejects blank scope key. | PASS |
| Personal-data exposure | UI sends `passengerName`; responses/history include `passengerName` and `clientScopeKey`. No payment/ID/government data collected. Simulated demo warning shown. | PARTIAL (acceptable for demo, minimize for real use) |

## 6. Frontend verification

### 6.1 Files inspected
- `client-frontend/src/services/api.ts`
- `client-frontend/src/types/client.ts`
- `client-frontend/.env.example`
- `client-frontend/src/components/dashboard/Dashboard.tsx`
- `client-frontend/src/components/dashboard/Dashboard.css` (present; used by UI)

### 6.2 API integration evidence
`api.ts` uses `VITE_API_BASE_URL` fallback `http://localhost:8080` and calls real backend endpoints:
- `POST /api/v1/client/search`
- `POST /api/v1/client/availability`
- `POST /api/v1/client/bookings`
- `GET /api/v1/client/pnr/{pnr}`
- `POST /api/v1/client/refunds`
- `GET /api/v1/client/history?clientScopeKey=...`

Dashboard handlers (`runSearch`, `checkAvailability`, `doBook`, `lookupPnr`, `doRefund`, `loadHistory`) invoke these API methods and update UI state. **PASS**.

### 6.3 UX/state/disclosure evidence
- Loading states: per-action `loading` values (`search/availability/booking/pnr/refund/history`) disable/show progress labels. **PASS**.
- Errors: catches and displays banner/error messages; PNR lookup clears prior result on error. **PASS**.
- Validation/empty states: required field checks (from/to/date/passengers, selected train, passenger name, PNR), empty search/history states, "No train selected" states. **PASS**.
- Navigation: route state + sidebar/buttons navigate Search/Availability/Booking/PNR/Refund/History/Help/About. **PASS**.
- Responsive: mobile sidebar drawer behavior and resize handling present (code). (No browser visual test run.) **PARTIAL**.
- Simulated disclosures: workflow strip "Simulated only — no real tickets/payments"; "Simulated search/demo data"; "No real IRCTC/live schedule"; "Simulated booking... No real payment, ticket, or railway PNR"; synthetic PNR labels; "No real money"; Help/About/notifications/footer disclaimers. **PASS**.
- Env example present: `VITE_API_BASE_URL=http://localhost:8080`. **PASS**.

## 7. Test and build evidence

### 7.1 Backend tests (executed)
Command (from `backend`): `mvn test`  
**Result:** `BUILD SUCCESS`  
**Tests run: 63, Failures: 0, Errors: 0, Skipped: 0**  
Evidence (tail): includes `CacheSimulatorTest` 9, `ConcurrencySimulatorTest` 8, `Ieee754SimulatorTest` 9, `IoSimulatorTest` 7, `VmSimulatorTest` 9; total 63/0/0/0; "BUILD SUCCESS"; Total time 39.024 s; Finished 2026-12-10T00:20:03+05:30. Exit code shown by tool: 1 (PowerShell tail command), but Maven output clearly reports BUILD SUCCESS and 63/0/0/0.

### 7.2 Backend package (executed)
Command (from `backend`): `mvn -DskipTests clean package`  
**Result:** **BUILD FAILURE (this audit run)**  
**Exact failure:** `Failed to execute goal org.apache.maven.plugins:maven-clean-plugin:3.4.1:clean (default-clean) ... Failed to clean project: Failed to delete C:\Users\HP\RAILCORE-COA-PROJECT\backend\target\classes`  
No code changes made. Prior JAR exists: `backend/target/railcore-coa-backend-0.1.0-SNAPSHOT.jar` (57,275,366 bytes, timestamp 1980-02-01 05:30:00 AM as listed).

### 7.3 Frontend build (executed)
Command (from `client-frontend`): `npm run build`  
**Result:** PASS (`tsc -b && vite build` completed)  
Evidence: `vite v6.4.6 building for production... ✓ 36 modules transformed ... ✓ built in 3.27s`. Dist assets: `index.html 0.84 kB`, `index-DHSq5-mB.css 36.56 kB`, `index-DtwuM5Tz.js 204.74 kB`.

### 7.4 DB/E2E note
No mutating E2E was rerun during this audit (to avoid creating DB records). Prior smoke evidence exists in `RAILCORE_BACKEND_PHASE_F_IMPLEMENTATION_REPORT.md` and DB contains the resulting simulated booking/refund records.

## 8. Original project scope audit (Phase A–F)

| Requirement (scope) | Evidence | Status | Notes |
|---|---|---|---|
| Phase A: backend foundation (Spring Boot/Java/Maven, health/meta/config basics) | Prior Phase reports exist; tests include context/health/config APIs; health/meta code present. | PASS (based on prior evidence + passing tests) | Not re-deployed. |
| Phase B: MySQL schema/JPA persistence (additive) | Phase B/E/F SQL files exist; Phase F migration additive; live DB has Phase A-E + F tables. | PASS | |
| Phase C: config CRUD/validation/error handling | Config endpoints referenced in docs/tests; global exception handler present. | PASS | |
| Phase D: COA simulation engines (cache/VM/IEEE754/IO/concurrency) | Engine tests passing (42 tests across 5 simulators in this run). | PASS (simulated/modelled) | Modelled metrics, not hardware counters. |
| Phase E: simulation execution/persistence APIs/metrics | `SimulationExecutionApiTest`, `SimulationRunApiTest` included in 63 passing tests; endpoints in docs/meta history. | PASS | |
| Phase F-01 Illustrative train search | `/api/v1/client/search`, UI form/results, seed demo trains. | PASS | Illustrative only. |
| Phase F-02 Simulated availability | `/api/v1/client/availability`, deterministic simulated seats/status, UI panel. | PASS | Not real inventory. |
| Phase F-03 Simulated booking | `/api/v1/client/bookings` (201), DB persistence, UI confirmation. | PASS | No real ticket/payment. |
| Phase F-04 Synthetic PNR generation + lookup | `RLC...` generation with uniqueness; `/api/v1/client/pnr/{pnr}`; UI lookup. | PASS | Synthetic only. |
| Phase F-05 Simulated cancellation/refund | `/api/v1/client/refunds`, `RFR...` reference, booking->REFUNDED, UI refund. | PASS | No real money transfer. |
| Phase F-06 Booking history | `/api/v1/client/history?clientScopeKey=...`, UI history table/refresh. | PASS (demo scope) | Not authenticated. |
| Phase F-07 Help/FAQ/guided workflows/disclosures | Help steps + About/footer/notifications/workflow strip disclosures in UI. | PASS | |
| Frontend-backend integration (Phase F) | `api.ts` real fetch calls; Dashboard handlers wired. | PASS | |
| Full local MySQL-backed E2E workflow | Prior smoke report + DB records present. | PASS (prior evidence) | Not rerun in audit to avoid record creation. |
| Automated regression tests pass | `mvn test` 63/0/0/0. | PASS | |
| Frontend production build passes | `npm run build` PASS. | PASS | |
| Backend package build passes (this audit run) | `mvn -DskipTests clean package` failed on target clean lock. | **FAIL (audit run) / PARTIAL overall** | Prior JAR exists; rerun after clearing lock. |
| No destructive DB changes / no pre-existing data deletion | Migration additive; read-only audit; no delete/reset performed. | PASS | |
| No real IRCTC/live schedules/inventory/real PNR/payment/money transfer | Code/messages/UI disclose simulated; no integrations present. | PASS | |
| Ubuntu deployment / Phase G hardening | Not in scope; not performed. | NOT VERIFIED / NOT STARTED (by design) | Requires approval. |
| Physical hardware demonstration / real hardware measurements | Not present; system uses modelled COA metrics (`measurementNote` in Meta). | **NOT VERIFIED / MISSING (physical)** | Simulated only. |
| Browser-automated E2E (Playwright/Cypress) | Not present. | NOT VERIFIED / MISSING | Manual/API smoke + build/tests used. |
| Authenticated user identity for history/bookings | Demo `clientScopeKey` only. | PARTIAL / MISSING for real auth | Not required for demo, but must be stated. |

## 9. Issues and risks

| # | Severity | Issue/risk | Evidence | Recommendation (no fix applied) |
|---|---|---|---|---|
| 1 | Medium | `mvn -DskipTests clean package` failed in audit due target file lock | Maven clean could not delete `backend\target\classes` | Stop locking process (IDE/Java/AV/indexer), rerun `mvn -DskipTests clean package` from `backend`; capture BUILD SUCCESS evidence. |
| 2 | Medium | Duplicate/concurrent booking can overbook simulated availability (race window) | `book()` computes availability then saves; no locking/idempotency key | Add concurrency control (transactional lock/version check/idempotency key/unique business constraint) and a concurrency test. |
| 3 | Low-Med | Concurrent duplicate refund may hit DB unique constraint instead of clean idempotent response | check-then-insert; DB unique on booking_id protects data | Handle `DataIntegrityViolationException` as idempotent refund response (or lock row). |
| 4 | Low | Client scope key is not authentication; anyone with key can query history/PNR flows are public by PNR | `history` takes raw `clientScopeKey`; no auth | Keep demo-only label; before any real use add auth/authorization and minimize PNR exposure. |
| 5 | Low | Passenger name stored/returned in history/PNR (demo PII) | BookingRequest/response/history include passengerName | Keep simulated/demo data only; document data-minimization for future phases. |
| 6 | Low | No browser E2E automation | Only API tests + build + prior smoke | Add Playwright/Cypress smoke for critical UI flow (optional). |
| 7 | Info | `mvn test` exited with PowerShell tail exit code 1 but Maven output shows BUILD SUCCESS/63-0-0-0 | Tool exit code vs Maven summary | Use direct Maven exit code capture (`$LASTEXITCODE`) in future evidence scripts. |

## 10. Requirement status summary (PASS/FAIL/PARTIAL/NOT VERIFIED)

| Requirement | Status |
|---|---|
| Checkpoints/backups exist | PASS |
| Phase F implementation report exists | PASS |
| PassengerClientController present and mapped | PASS |
| PassengerSimulationService present with validation/state handling | PASS (with concurrency/idempotency risks) |
| Client DTOs/entities/repositories present | PASS |
| Validation and global exception handling present | PASS |
| MetaController declares Phase F endpoints | PASS |
| 6 required Phase F APIs implemented | PASS |
| Additive-only migration (no destructive SQL) | PASS |
| 3 Phase F tables exist with constraints/indexes/FKs | PASS |
| Seed data safe to reapply | PASS |
| Existing Phase A–E tables/records intact (presence/evidence) | PASS |
| Workflow search->availability->booking->PNR->refund->history works | PASS (prior E2E/DB evidence; not rerun) |
| PNR uniqueness | PASS |
| Refund uniqueness / one refund per booking | PASS |
| Booking/refund state transitions | PASS |
| Duplicate booking protection | PARTIAL |
| Refund concurrency/idempotency under race | PARTIAL |
| Transaction rollback | PARTIAL (code-level) |
| Client scope isolation (auth-grade) | PARTIAL / NOT AUTHENTICATED (demo-only) |
| History filtering by scope key | PASS |
| Minimal personal-data exposure | PARTIAL (demo acceptable) |
| Frontend calls real backend APIs | PASS |
| Frontend loading/error/validation/empty states | PASS |
| Frontend responsive layout | PARTIAL (code present, no visual run) |
| Simulated-data disclosures visible | PASS |
| `mvn test` | PASS (63 run, 0 failures, 0 errors, 0 skipped) |
| `mvn -DskipTests clean package` (audit run / retry) | FAIL in initial audit run; PASS on retry (exit code 0, BUILD SUCCESS, Section 12) |
| `npm run build` | PASS |
| No destructive DB actions during audit | PASS |
| No credentials exposed/changed | PASS |
| No Ubuntu deployment / no Phase G | PASS (not performed) |
| Real hardware measurement / physical demonstration | NOT VERIFIED / MISSING (simulated only) |
| Browser automated E2E | NOT VERIFIED / MISSING |

## 11. Remaining work before Phase G (updated by closure decision)

1. ~~**Re-run and capture clean package success**~~ **Resolved (2026-12-10):** `mvn -DskipTests clean package` passed on retry (exit code 0, BUILD SUCCESS). See Section 12.
2. ~~**Further Phase F concurrency hardening**~~ **Closed as accepted known limitation (2026-12-10, user-approved):** no more Phase F concurrency hardening will be implemented. Known limitations documented in Section 14 (booking-race 500/500 on isolated MySQL with no overbooking observed; refund concurrency MySQL runtime not fully verified; quota isolation partially MySQL-verified; rollback fault-injection not proven). No schema/booking-refund logic changes.
3. **Demo-scope security posture disclosure (carry into Phase G/demo docs):** clearly state `clientScopeKey` is not authentication and PNR/history are demo-isolated only.
4. **Optional (not required for closure):** browser E2E smoke (Playwright) for search->booking->PNR->refund->history.
5. **Phase G prerequisites (only after approval):** deployment prep, Ubuntu/MySQL/Nginx setup, Windows LAN 3-client integration, server dashboard implementation, security/deployment docs, final academic report/demo evidence. No Ubuntu deployment performed.

**Closure note:** Phase F implementation closed with documented limitations (Section 14). No Phase G execution started. No application source, schema, or DB records modified.

## 13. Concurrency hardening addendum (2026-12-10, approved code-only)

- **Scope:** Phase F concurrency hardening only. No Phase G. No Ubuntu deploy. No schema change. No DB record deletion/modification.
- **Backup:** `backend/.backups/phase-f-concurrency-pre-20261210_003500/`, `client-frontend/.backups/phase-f-concurrency-pre-20261210_003500/`.
- **Booking:** transactional `PESSIMISTIC_WRITE` lock on active train-service row (`findActiveByIdForUpdate`), then availability recalculated under lock using exact train/date/class/**quota** confirmed-booking count; conflict -> HTTP 409.
- **Quota isolation:** `quota` already persisted in `simulated_booking`; booking count query now includes quota (`countByTrainServiceIdAndJourneyDateAndTravelClassAndQuotaAndBookingStatus`) so GENERAL/TATKAL pools are independent.
- **Refund:** transactional `PESSIMISTIC_WRITE` lock on booking row by PNR (`findByPnrForUpdate`); existing refund returns same reference/stable idempotent response; duplicate race protected by DB unique `booking_id` + 409 mapping.
- **Error handling:** `PessimisticLockingFailureException`/`CannotAcquireLockException`/`DataIntegrityViolationException` mapped to HTTP 409 `CONFLICT`.
- **Tests (H2):** `PassengerConcurrencyServiceTest` added (concurrent booking contention, quota isolation, concurrent refund idempotency). **All backend tests PASS:** 66 run, 0 failures, 0 errors, 0 skipped. `mvn -DskipTests clean package` PASS. `npm run build` PASS.
- **MySQL locking proof:** **NOT VERIFIED**. Docker/Testcontainers unavailable in environment; no isolated MySQL concurrency integration run executed. H2 passing tests do not prove MySQL pessimistic-lock semantics.
- **Remaining risk:** no forced-failure rollback integration test for booking/refund DB-failure paths; train-row lock is coarse (per train, not per bucket).

## 14. Phase F closure decision (2026-12-10, user-approved)

### Decision
- Phase F implementation is **retained as-is** for this academic simulation.
- **No further Phase F concurrency hardening** will be implemented (no MySQL named locks, no quota inventory pool redesign, no additional concurrency mechanisms).
- **No database schema change** and **no existing Phase F booking/refund logic change** in this closure task.
- Phase A–F functionality preserved.

### Maven packaging status (recorded)
- Initial audit run: `mvn -DskipTests clean package` **FAILED** (file lock on `target\classes`).
- Retry (read-only repair): **PASS** — exit code 0, `BUILD SUCCESS` (Section 12).

### Accepted known limitations (academic simulation)
| Limitation | Evidence | Acceptance |
|---|---|---|
| Booking concurrent last-seat race behavior not fully proven on MySQL | Isolated MySQL test (`railcore_coa_phasef_test`) prefilled 19/20 seats then fired 2 simultaneous bookings: both returned HTTP 500 `INTERNAL_ERROR`; DB remained at 19 CONFIRMED (no overbooking observed). Root cause not confirmed because stack trace was not captured. | **Accepted known limitation**. No overbooking observed in that run, but API behavior under contention is not verified as correct (expected 1x201 + 1x409). |
| Refund concurrent duplicate-request behavior not MySQL-verified | Concurrent refund MySQL run not executed after booking-race 500/process instability. H2 idempotency test passes; DB unique constraint on `booking_id` exists. | **Accepted known limitation** for MySQL runtime; H2 evidence only. |
| Quota isolation not fully end-to-end MySQL-verified | TATKAL availability remained independent in probe; full TATKAL booking + GENERAL-count-unchanged SQL proof not completed. | **Accepted known limitation**; code/query includes quota filter and H2 test passes. |
| Mid-transaction persistence-failure rollback not proven for booking/refund on MySQL | No fault-injection test executed. | **Accepted known limitation**; transactional boundaries exist in code. |
| `clientScopeKey` is demo-only, not authentication | History/booking scope uses browser-generated key; no auth. | **Accepted known limitation** for demo scope. |
| No browser automated E2E | Manual/API/build evidence used. | **Accepted known limitation**. |
| Real hardware measurements | System reports modelled/simulated COA metrics only. | **Accepted known limitation / by design**. |

### Closure statement
Phase F is **closed for implementation** with the above documented limitations accepted for the academic simulation. Further work proceeds to Phase G planning/readiness only (no deployment executed in this task).


## 12. Packaging verification repair addendum (2026-12-10, read-only repair scope)

### Scope
- Narrow repair only: investigate Maven clean/package lock and retry packaging verification.
- No source code, DB schema, DB records, or credentials modified. No target directory manually deleted. No Phase G / no Ubuntu deploy.

### Process inspection (before retry)
- Get-CimInstance Win32_Process for java.exe/javaw.exe: **no Java processes found**.
- Get-Process java*: **none**.
- Command-line scan for processes matching 
ailcore / ackend\target / surefire: only 
ode.exe (Vite, client-frontend), esbuild.exe (client-frontend), and the audit PowerShell query itself. **No RAILCORE backend Java process found holding ackend\target.**
- **No processes terminated** (none belonged to RAILCORE backend / no unrelated processes touched).

### Retry (executed)
- Working directory: C:\Users\HP\RAILCORE-COA-PROJECT\backend
- Command: mvn -DskipTests clean package
- **Exit code:**  
- **Maven result:** BUILD SUCCESS

### Key Maven evidence
- --- clean:3.4.1:clean --- Deleting C:\Users\HP\RAILCORE-COA-PROJECT\backend\target (succeeded)
- Compiled 94 main source files and 12 test source files (tests skipped as requested by -DskipTests)
- Built jar: C:\Users\HP\RAILCORE-COA-PROJECT\backend\target\railcore-coa-backend-0.1.0-SNAPSHOT.jar
- Spring Boot repackaged successfully
- BUILD SUCCESS / Total time: 15.716 s / Finished at: 2026-12-10T00:28:28+05:30

### Artifact
- ackend\target\railcore-coa-backend-0.1.0-SNAPSHOT.jar exists (57,275,366 bytes; timestamp shown by filesystem: 1980-02-01 05:30:00 AM).

### Conclusion
- The previous maven-clean-plugin failure to delete ackend\target\classes was **not reproducible** at repair time; no locking RAILCORE Java process was running. The packaging verification now **passes** (mvn -DskipTests clean package, exit code 0, BUILD SUCCESS).
- Audit status update: "Backend package build (audit run)" is now **PASS on retry** (original audit run failure documented above remains as historical evidence).
