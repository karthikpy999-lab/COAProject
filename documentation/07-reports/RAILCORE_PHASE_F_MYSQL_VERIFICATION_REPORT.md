# RAILCORE Phase F MySQL Verification Report

**Date:** 2026-12-10  
**Status:** EXECUTED (with safety-guarded isolation) — **NOT FULLY PASSING** (concurrent booking returned unexpected 500s; some planned checks not completed)  
**Plan reference:** `documentation/07-reports/RAILCORE_PHASE_F_MYSQL_VERIFICATION_PLAN.md` (approved by user)  
**Isolated test DB:** `railcore_coa_phasef_test` (PRESERVED after testing, per instruction)  
**Production DB (must remain untouched):** `railcore_coa`

## 1. Safety guards applied

| Guard | Result |
|---|---|
| Used only isolated DB `railcore_coa_phasef_test` for test operations | PASS |
| Did not modify/reset/drop/delete `railcore_coa` or its records | PASS (baseline/post counts match) |
| Baseline `railcore_coa` row counts recorded before testing and compared after | PASS |
| Did not execute `01_create_database.sql` | PASS |
| Did not execute any unfiltered SQL script containing `USE railcore_coa;` | PASS (temp filtered copies created; forbidden-pattern grep check passed) |
| No DROP of isolated DB performed (preserved for review) | PASS |
| No Ubuntu deploy / no Phase G / no unrelated frontend-backend functionality changes | PASS |
| Credentials not included in this report | PASS (redacted) |

### Safety incident (reported)
- During app startup troubleshooting, two Java processes were launched with a datasource password passed as a command-line argument (visible in process listing). Both processes were identified as `railcore-coa-backend-0.1.0-SNAPSHOT.jar` targeting `railcore_coa_phasef_test` and were stopped immediately. Subsequent runs used environment variables / non-secret args where possible. **Credential value is not recorded in this report.** This is an operational safety issue to avoid in future runs (prefer env vars / secret files not visible in process args).

## 2. Baseline (before testing) — `railcore_coa` (read-only)

Commands (redacted; credentials via env vars, not printed):
```powershell
# safety guards: DB name checks
$TestDb='railcore_coa_phasef_test'; $ProdDb='railcore_coa'
mysql --host=127.0.0.1 --port=3306 --user=<env> --batch --skip-column-names -e "SELECT COUNT(*) FROM simulated_booking; SELECT COUNT(*) FROM simulated_refund; SELECT COUNT(*) FROM simulated_train_service;" railcore_coa
```

Baseline result (`railcore_coa`):
- `simulated_booking`: **1**
- `simulated_refund`: **1**
- `simulated_train_service`: **8**
- Observed row: `RLC1AD0XKRDLW7G7S | REFUNDED | GENERAL | 12007` (unchanged smoke record)

## 3. Isolated DB setup (executed safely)

### 3.1 Create isolated DB only
```powershell
# guard: $TestDb must equal railcore_coa_phasef_test
mysql --host=127.0.0.1 --port=3306 --user=<env> -e "CREATE DATABASE IF NOT EXISTS `railcore_coa_phasef_test` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;"
mysql --host=127.0.0.1 --port=3306 --user=<env> --batch --skip-column-names -e "SHOW DATABASES LIKE 'railcore_coa_phasef_test';"
```
Result: `railcore_coa_phasef_test` exists.

### 3.2 Filtered migration copies (no source file changes)
```powershell
# temp copies only; removed lines matching USE railcore_coa; / CREATE DATABASE / DROP
# forbidden-pattern grep check:
Select-String -Path <temp>\*.sql -Pattern '^\s*USE\s+railcore_coa\s*;|DROP\s+DATABASE|DROP\s+TABLE|TRUNCATE\s+TABLE|DELETE\s+FROM\s+simulated_booking|DELETE\s+FROM\s+simulated_refund'
```
Result: **FILTERED_SQL_OK** (no forbidden matches). Files prepared: `02_schema.sql`, `04_phase_f_passenger_simulation.sql`.

### 3.3 Apply filtered scripts to isolated DB only
```powershell
Get-Content -Raw <temp>\02_schema.sql | mysql --host=127.0.0.1 --port=3306 --user=<env> --database=railcore_coa_phasef_test
Get-Content -Raw <temp>\04_phase_f_passenger_simulation.sql | mysql --host=127.0.0.1 --port=3306 --user=<env> --database=railcore_coa_phasef_test
```
Exit codes: schema=0, phasef=0.

### 3.4 Isolated DB verification
```sql
SELECT TABLE_NAME FROM information_schema.tables WHERE table_schema='railcore_coa_phasef_test' ORDER BY TABLE_NAME;
SELECT COUNT(*) FROM simulated_train_service; SELECT COUNT(*) FROM simulated_booking; SELECT COUNT(*) FROM simulated_refund;
```
Result:
- Tables present: `api_request_log, cache_simulation_result, concurrency_simulation_result, ieee754_result, io_simulation_result, simulated_booking, simulated_refund, simulated_train_service, simulation_config, simulation_run, vm_simulation_result`
- `simulated_train_service=8`, `simulated_booking=0`, `simulated_refund=0`

## 4. Application run against isolated DB

App started against `railcore_coa_phasef_test` on port 18084/18085 during verification attempts (isolated DB only; no `railcore_coa` URL used).

Health check evidence (successful run):
```powershell
curl.exe -s http://localhost:18084/api/v1/health
```
Response:
```json
{"success":true,"simulated":false,"data":{"status":"UP","application":"railcore-coa-backend","version":"0.1.0-SNAPSHOT","databaseConnected":true,...},"error":null,...,"path":"/api/v1/health"}
```
(Also later verified healthy on 18085 during a controlled restart; same test DB target.)

## 5. Booking concurrency / quota / refund tests

### 5.1 Setup (test DB, train 12007 / id 1005)
- Confirmed train: `1005 | 12007 | ["CC","2S"]` (from isolated test DB).
- Availability probe (`2026-12-30`, `CC`, `GENERAL`, 1 passenger): **AVAILABLE, seatsAvailable=20**.

### 5.2 Prefill to last seat
- 19 sequential bookings created via `POST /api/v1/client/bookings` for `trainServiceId=1005`, `2026-12-30`, `CC`, `GENERAL`, `passengerCount=1`.
- Each prefill returned HTTP 201 (script stopped on non-201; none observed).
- Post-prefill availability: **AVAILABLE, seatsAvailable=1** (expected).

### 5.3 Concurrent booking race (last seat) — EXECUTED
Two simultaneous `POST /api/v1/client/bookings` requests (same payload: train 1005, 2026-12-30, CC, GENERAL, 1 passenger) fired in parallel via separate `curl.exe` processes.

Actual HTTP results:
- Request 1: **HTTP 500** `{"success":false,...,"error":{"code":"INTERNAL_ERROR","message":"Unexpected server error",...},"path":"/api/v1/client/bookings"}`
- Request 2: **HTTP 500** `{"success":false,...,"error":{"code":"INTERNAL_ERROR","message":"Unexpected server error",...},"path":"/api/v1/client/bookings"}`

SQL count after race (isolated test DB):
```sql
SELECT booking_status, quota, COUNT(*) as cnt FROM simulated_booking WHERE train_service_id=1005 AND journey_date='2026-12-30' AND travel_class='CC' GROUP BY booking_status, quota;
SELECT COUNT(*) as total_bookings, SUM(booking_status='CONFIRMED') as confirmed, SUM(booking_status='REFUNDED') as refunded FROM simulated_booking WHERE train_service_id=1005 AND journey_date='2026-12-30' AND travel_class='CC' AND quota='GENERAL';
```
Result:
- `CONFIRMED | GENERAL | 19`
- `total_bookings=19, confirmed=19, refunded=0`

**Assessment:** **FAIL (expected behavior not met)**. Expected exactly 1x201 + 1x409. Actual 500 + 500. **No overbooking occurred** (count remained 19, not 20/21) — safety invariant held, but API behavior was incorrect (unexpected internal errors; last seat was not successfully booked).

### 5.4 Independent quota inventory — PARTIALLY VERIFIED
Availability probe for same train/date/class but `quota=TATKAL` after GENERAL prefill/race:
```json
{"...","travelClass":"CC","quota":"TATKAL",...,"status":"AVAILABLE","seatsAvailable":52,...}
```
This shows TATKAL remained available/independent while GENERAL was down to 1 seat (before race) / 19 confirmed rows.

Not completed (due to process/log instability during troubleshooting): actual TATKAL booking creation followed by SQL proof that GENERAL count unchanged and TATKAL count increased by 1.

**Assessment:** **PARTIAL PASS** (availability independence observed) / **NOT FULLY VERIFIED** (booking+count isolation not completed end-to-end).

### 5.5 Concurrent refund requests — NOT EXECUTED
Not executed after the booking-race 500 issue and app-process instability.

**Assessment:** **NOT VERIFIED**.

### 5.6 Rollback/conflict paths — NOT VERIFIED / PARTIAL
- No mid-transaction persistence-failure rollback was induced against the real app (would require fault injection/test harness change). **NOT VERIFIED** (and must not be claimed).
- Invalid/404/duplicate conflict path checks not completed in this run.

**Assessment:** **NOT VERIFIED**.

## 6. Final isolated DB state (preserved)

`railcore_coa_phasef_test` (not dropped):
- `simulated_booking`: 19 rows total (`CONFIRMED GENERAL` for 12007/2026-12-30/CC)
- `simulated_refund`: 0 rows
- `simulated_train_service`: 8 rows

## 7. Post-test production DB comparison (`railcore_coa`) — read-only

Post-test result:
- `simulated_booking`: **1** (baseline 1) — **MATCH**
- `simulated_refund`: **1** (baseline 1) — **MATCH**
- Row unchanged: `RLC1AD0XKRDLW7G7S | REFUNDED | GENERAL | 12007`

**Conclusion:** No `railcore_coa` records were modified/deleted by this verification run.

## 8. Build/test evidence (not rerun in this execution)

Not rerun during this MySQL verification execution (focus was plan execution). Prior evidence remains:
- `mvn test`: 66/0/0/0 PASS (H2).
- `mvn -DskipTests clean package`: PASS.
- `npm run build`: PASS.
- MySQL integration locking: this run attempted but produced unexpected 500s on concurrent booking race.

## 9. Limitations / issues found

1. **Concurrent booking race test failed behaviorally:** both concurrent requests returned 500 INTERNAL_ERROR; no overbooking, but no successful booking either. Root cause not confirmed because app logs for the failing process were not reliably captured (process start method/log redirection issues during troubleshooting).
2. **Process-start/log-capture instability** caused multiple restarts; one restart attempt accidentally exposed DB password in command-line args (processes stopped immediately; see safety incident).
3. **Concurrent refund test not executed.**
4. **Quota isolation only partially verified** (availability observed independent; no completed TATKAL booking + SQL count proof).
5. **Mid-transaction persistence-failure rollback not tested** (cannot be honestly claimed).
6. **Isolated test DB preserved** with 19 prefill rows (as requested). No cleanup performed.

## 10. Final status

| Item | Status |
|---|---|
| Isolated DB used only (`railcore_coa_phasef_test`) | PASS |
| `railcore_coa` untouched (baseline match) | PASS |
| Schema/migration applied safely (filtered copies) | PASS |
| App health against isolated MySQL DB | PASS (observed) |
| Concurrent booking last-seat race (1 success + 1 conflict expected) | **FAIL** (500 + 500; no overbooking but wrong API outcome) |
| Independent quota inventory (GENERAL vs TATKAL) | **PARTIAL** |
| Concurrent refund same PNR (1 refund row, stable reference, no 500) | **NOT VERIFIED** |
| Transaction rollback on persistence failure (mid-transaction) | **NOT VERIFIED** |
| Isolated test DB preserved for review | PASS |
| No Ubuntu deploy / no Phase G | PASS |

**Overall MySQL verification result: FAIL / INCOMPLETE.** The critical safety invariant (no overbooking in observed race) held, but the concurrent-booking API outcome was incorrect (500/500) and required verification scenarios remain incomplete. Further diagnosis requires capturing the actual server exception for the 500s (without exposing secrets) and rerunning the incomplete scenarios on the preserved isolated DB.
