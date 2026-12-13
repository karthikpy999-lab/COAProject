# RAILCORE Phase F MySQL Verification Plan (Read-Only Planning)

**Date:** 2026-12-10  
**Status:** PLAN ONLY — no DB created, no SQL executed, no source code modified, no existing `railcore_coa` altered  
**Project:** `C:\Users\HP\RAILCORE-COA-PROJECT`  
**Target existing DB (MUST NOT TOUCH):** `railcore_coa`

## 1. Inspection summary (evidence basis)

### Spring Boot / DB config inspected
- `backend/src/main/resources/application.yml` (main): datasource default `jdbc:mysql://localhost:3306/railcore_coa?...`, username `${DB_USERNAME:root}`, password `${DB_PASSWORD:}` (env var), `spring.jpa.hibernate.ddl-auto: validate`, port `${SERVER_PORT:8080}`.
- `backend/src/main/resources/application-dev.yml`: logging only.
- `backend/src/main/resources/application-prod.yml`: logging only.
- `backend/src/test/resources/application-test.yml`: H2 in-memory (`MODE=MySQL`, `ddl-auto:create-drop`) — used by existing JUnit tests; **not MySQL**.
- `backend/pom.xml`: MySQL connector (`com.mysql:mysql-connector-j`) and H2 test dependency present. **No Testcontainers/Flyway/Liquibase/Failsafe**.

### Migration scripts inspected
- `backend/database/01_create_database.sql` — creates `railcore_coa` (hardcoded). **Unsafe for isolated test DB as-is.**
- `backend/database/02_schema.sql` — contains `USE railcore_coa;` (line 5) and creates core Phase A–E tables. **Contains hardcoded DB name.**
- `backend/database/03_seed_dev.sql` — contains `USE railcore_coa;` and inserts dev seed. **Not required for concurrency verification; unsafe as-is.**
- `backend/database/04_phase_f_passenger_simulation.sql` — contains `USE railcore_coa;`; additive CREATE TABLE/INSERT IGNORE for Phase F tables. **Unsafe as-is due to USE statement.**

### Entity/repository/concurrency code inspected
- `SimulatedBookingEntity` persists `quota` (`travel_class`, `quota`, `booking_status`, `journey_date`, `train_service_id` present).
- `SimulatedTrainServiceRepository.findActiveByIdForUpdate(id)` — `@Lock(PESSIMISTIC_WRITE)` JPQL select active train row.
- `SimulatedBookingRepository.findByPnrForUpdate(pnr)` — `@Lock(PESSIMISTIC_WRITE)` by PNR.
- `SimulatedBookingRepository.countByTrainServiceIdAndJourneyDateAndTravelClassAndQuotaAndBookingStatus(...)` — quota-aware count.
- `PassengerSimulationService.book()` — transactional: lock train row, recalculate availability under lock, count confirmed by exact train/date/class/quota, conflict if insufficient, save booking.
- `PassengerSimulationService.refund()` — transactional: lock booking row by PNR, return existing refund if present (idempotent), conflict if already refunded/cancelled without refund row, else create refund + mark booking REFUNDED.
- `GlobalExceptionHandler` maps lock/data-integrity conflicts to HTTP 409.
- Existing test: `PassengerConcurrencyServiceTest` (H2, SpringBootTest) covers booking contention, quota isolation, refund idempotency. **H2 does not prove MySQL lock semantics.**

## 2. Safety constraints (mandatory)

- **Never touch `railcore_coa`.** Every command must target only the dedicated test DB name.
- Dedicated test DB name (fixed): `railcore_coa_phasef_test` (contains `_phasef_test` suffix; clearly non-production).
- No DROP/ALTER on `railcore_coa`; no DELETE/TRUNCATE on `railcore_coa` tables.
- No credentials printed. Use existing env vars (`$env:DB_USERNAME`, `$env:DB_PASSWORD`) or placeholders; never echo them.
- No schema changes to migration source files. Only temp filtered copies may be created for execution.
- All destructive cleanup is limited to `railcore_coa_phasef_test` and guarded by explicit name checks.
- Stop if any safety check fails.

## 3. Can a dedicated DB be safely isolated?

**Yes, with safeguards.** Isolation is possible because:
- App DB URL is env-configurable (`DB_URL`).
- Schema can be applied to a separately named DB.
- Tests can run against a separate JDBC URL.

**Blocking hazards identified (must be handled in execution plan):**
1. `01_create_database.sql` creates `railcore_coa` — **DO NOT RUN**.
2. `02_schema.sql`, `03_seed_dev.sql`, `04_phase_f_passenger_simulation.sql` contain `USE railcore_coa;` — **DO NOT RUN AS-IS**. Running as-is would switch to `railcore_coa`.
3. `createDatabaseIfNotExist` is false in default URL (good), but operator must not point to `railcore_coa`.

## 4. Execution plan (for approval; not executed now)

### Phase 0 — Preflight safety checks (read-only)
```powershell
# Confirm working dir
Set-Location C:\Users\HP\RAILCORE-COA-PROJECT

# Safety variables (no secrets)
$TestDb = 'railcore_coa_phasef_test'
$ProdDb = 'railcore_coa'
if ($TestDb -eq $ProdDb -or $TestDb -notmatch '_phasef_test$') { throw 'UNSAFE DB NAME' }

# Confirm MySQL reachable (no password printed). Uses env vars already present.
mysql --host=127.0.0.1 --port=3306 --user=$env:DB_USERNAME --password=$env:DB_PASSWORD -e "SELECT 1;" 2>$null

# Confirm prod DB exists and capture baseline counts (read-only)
mysql --host=127.0.0.1 --port=3306 --user=$env:DB_USERNAME --password=$env:DB_PASSWORD --batch -e "SELECT DATABASE();" $ProdDb 2>$null
mysql --host=127.0.0.1 --port=3306 --user=$env:DB_USERNAME --password=$env:DB_PASSWORD --batch -e "SELECT COUNT(*) AS bookings FROM simulated_booking; SELECT COUNT(*) AS refunds FROM simulated_refund;" $ProdDb 2>$null
```
**Expected:** `SELECT 1` returns 1; prod DB name is `railcore_coa`; baseline counts recorded (currently expected 1 booking / 1 refund from prior smoke, but record actual).

### Phase 1 — Create dedicated isolated test DB (only test DB)
```powershell
$TestDb = 'railcore_coa_phasef_test'
$ProdDb = 'railcore_coa'
if ($TestDb -eq $ProdDb) { throw 'UNSAFE' }

# Create ONLY the test DB (explicit name). Do NOT run 01_create_database.sql.
mysql --host=127.0.0.1 --port=3306 --user=$env:DB_USERNAME --password=$env:DB_PASSWORD -e "CREATE DATABASE IF NOT EXISTS \`$TestDb\` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;" 2>$null

# Verify it exists and is empty of app tables
mysql --host=127.0.0.1 --port=3306 --user=$env:DB_USERNAME --password=$env:DB_PASSWORD --batch -e "SHOW DATABASES LIKE 'railcore_coa_phasef_test';" 2>$null
```
**Expected:** database listed. No tables yet.

### Phase 2 — Apply schema/migration to isolated DB safely
**Do NOT run migration files as-is** because they contain `USE railcore_coa;`.

```powershell
$TestDb = 'railcore_coa_phasef_test'
$tmp = Join-Path $env:TEMP 'railcore-phasef-mysql-verify'
New-Item -ItemType Directory -Force -Path $tmp | Out-Null

# Create filtered temp copies (remove USE railcore_coa lines). Source files remain unchanged.
foreach ($f in '02_schema.sql','04_phase_f_passenger_simulation.sql') {
  (Get-Content "backend\database\$f") |
    Where-Object { $_ -notmatch '^\s*USE\s+railcore_coa\s*;\s*$' } |
    Set-Content -LiteralPath (Join-Path $tmp $f) -Encoding UTF8
}

# Safety review: ensure no USE railcore_coa remains in temp copies
Select-String -Path (Join-Path $tmp '*.sql') -Pattern 'USE\s+railcore_coa|DROP\s+DATABASE|DROP\s+TABLE|TRUNCATE' 
# Expected: only no matches (exit 1 / no output). STOP if any match.

# Apply to TEST DB only (explicit --database)
mysql --host=127.0.0.1 --port=3306 --user=$env:DB_USERNAME --password=$env:DB_PASSWORD --database=$TestDb 2>$null < (Join-Path $tmp '02_schema.sql')
mysql --host=127.0.0.1 --port=3306 --user=$env:DB_USERNAME --password=$env:DB_PASSWORD --database=$TestDb 2>$null < (Join-Path $tmp '04_phase_f_passenger_simulation.sql')

# Verify tables in TEST DB only
mysql --host=127.0.0.1 --port=3306 --user=$env:DB_USERNAME --password=$env:DB_PASSWORD --batch -e "SELECT TABLE_NAME FROM information_schema.tables WHERE table_schema='$TestDb' ORDER BY TABLE_NAME;" 2>$null
mysql --host=127.0.0.1 --port=3306 --user=$env:DB_USERNAME --password=$env:DB_PASSWORD --batch -e "SELECT COUNT(*) FROM simulated_train_service; SELECT COUNT(*) FROM simulated_booking; SELECT COUNT(*) FROM simulated_refund;" $TestDb 2>$null
```
**Expected:** Phase A-E/F tables present (including `simulation_config`, `simulation_run`, module result tables, `simulated_train_service/booking/refund`). Seed trains = 8, bookings = 0, refunds = 0 in test DB.

**Do NOT apply `03_seed_dev.sql`** (not needed; also contains `USE railcore_coa`).

### Phase 3 — Run app against isolated test DB
```powershell
$TestDb = 'railcore_coa_phasef_test'
# Safety check
if ($TestDb -eq 'railcore_coa') { throw 'UNSAFE' }

$env:DB_URL = "jdbc:mysql://127.0.0.1:3306/$TestDb?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:DB_USERNAME = $env:DB_USERNAME  # already set; do not print
# DB_PASSWORD already set; do not print
$env:SERVER_PORT = '18084'

# Start packaged jar (or mvn spring-boot:run) in background with logs to temp
$logOut = Join-Path $env:TEMP 'railcore-phasef-mysql-verify.out.log'
$logErr = Join-Path $env:TEMP 'railcore-phasef-mysql-verify.err.log'
$proc = Start-Process -FilePath 'java' -ArgumentList @('-jar','C:\Users\HP\RAILCORE-COA-PROJECT\backend\target\railcore-coa-backend-0.1.0-SNAPSHOT.jar') -WorkingDirectory 'C:\Users\HP\RAILCORE-COA-PROJECT\backend' -PassThru -RedirectStandardOutput $logOut -RedirectStandardError $logErr
$proc.Id | Set-Content -LiteralPath (Join-Path $env:TEMP 'railcore-phasef-mysql-verify.pid') -Encoding ascii

# Wait and health check
Start-Sleep -Seconds 20
curl.exe -s http://localhost:18084/api/v1/health
```
**Expected:** health `success:true`, `databaseConnected:true`. **Safety:** confirm `DB_URL` used is test DB only by checking startup command/env in controlled manner (do not print secrets). Also confirm process command line includes test jar/path only.

### Phase 4 — Booking concurrency verification (real MySQL)
Use the test DB through the running app (port 18084). Pick a known seed train from test DB (e.g. train 12007/MAS->SBC CC/2S, id 1005 after seed; confirm via read-only query on test DB).

```powershell
$TestDb='railcore_coa_phasef_test'
# Read-only: get a train id and confirm bucket
mysql --host=127.0.0.1 --port=3306 --user=$env:DB_USERNAME --password=$env:DB_PASSWORD --batch -e "SELECT id,train_number,classes_json FROM simulated_train_service WHERE train_number='12007';" $TestDb 2>$null

# Prepare availability probe (same API used by app)
$date = (Get-Date).AddDays(20).ToString('yyyy-MM-dd')
# probe via API
$probe = '{"trainServiceId":1005,"journeyDate":"'+$date+'","travelClass":"CC","quota":"GENERAL","passengers":1}'
# use Invoke-RestMethod / curl for single request
```

**Concurrency test (PowerShell jobs, truly parallel HTTP requests):**
```powershell
# For final-seat race: pre-fill GENERAL/CC bucket to leave exactly 1 seat remaining by making (available-1) sequential bookings via API.
# Then fire 2 simultaneous booking requests for same train/date/class/quota.
$jobs = 1..2 | ForEach-Object {
  Start-Job -ScriptBlock {
    param($url,$body)
    try {
      $r = Invoke-WebRequest -Uri $url -Method Post -ContentType 'application/json' -Body $body -UseBasicParsing
      return @{ status=$r.StatusCode; body=$r.Content }
    } catch {
      if ($_.Exception.Response) {
        $sr = New-Object IO.StreamReader($_.Exception.Response.GetResponseStream())
        return @{ status=[int]$_.Exception.Response.StatusCode; body=$sr.ReadToEnd() }
      }
      return @{ status=-1; body=$_.Exception.Message }
    }
  } -ArgumentList 'http://localhost:18084/api/v1/client/bookings', $bookingJson
}
$results = $jobs | Wait-Job | Receive-Job
$jobs | Remove-Job
$results | ForEach-Object { "STATUS=$($_.status)"; $_.body }
```
**Expected:** exactly 1 HTTP 201/success CONFIRMED; exactly 1 HTTP 409 CONFLICT. No 500.

**SQL count verification (test DB only):**
```powershell
mysql --host=127.0.0.1 --port=3306 --user=$env:DB_USERNAME --password=$env:DB_PASSWORD --batch -e "SELECT booking_status,COUNT(*) FROM simulated_booking WHERE train_service_id=1005 AND journey_date='$date' AND travel_class='CC' AND quota='GENERAL' GROUP BY booking_status;" $TestDb 2>$null
```
**Expected:** CONFIRMED count = prefill + 1 (equals original available), no overbooking.

### Phase 5 — Independent GENERAL vs TATKAL verification
```powershell
# After GENERAL bookings, check TATKAL availability for same train/date/class.
# Book 1 TATKAL seat; verify GENERAL count unchanged and TATKAL decreased by 1.
```
**Expected SQL/API evidence:**
- TATKAL availability before/after GENERAL booking unchanged.
- GENERAL availability decreases only when GENERAL booking succeeds.
- TATKAL booking creates row with `quota='TATKAL'`; GENERAL CONFIRMED count unchanged.
- Counts by quota:
  `SELECT quota, booking_status, COUNT(*) ... GROUP BY quota, booking_status;`

### Phase 6 — Simultaneous refund verification
```powershell
# Create one confirmed booking (GENERAL) -> capture PNR.
# Fire 4-10 simultaneous refund POSTs for same PNR.
# Collect HTTP statuses/bodies.
```
**Expected:**
- All responses are non-500. Preferred/expected with current code: all 200 with same `refundReference` (idempotent path under lock) OR one 200 and others 409; **must not be 500**.
- Exactly 1 row in `simulated_refund` for that booking.
- Booking status is `REFUNDED`.
- All returned refund references identical.

**SQL verification (test DB):**
```powershell
mysql --host=127.0.0.1 --port=3306 --user=$env:DB_USERNAME --password=$env:DB_PASSWORD --batch -e "SELECT b.pnr,b.booking_status,COUNT(r.id) AS refund_rows, GROUP_CONCAT(DISTINCT r.refund_reference) AS refs FROM simulated_booking b LEFT JOIN simulated_refund r ON r.booking_id=b.id WHERE b.pnr='$pnr' GROUP BY b.id,b.pnr,b.booking_status;" $TestDb 2>$null
```
**Expected:** `booking_status=REFUNDED`, `refund_rows=1`, one ref.

### Phase 7 — Transaction rollback when persistence fails
Because source code must not be modified and no DB fault injection tool is installed, use **safe black-box failure modes** against the isolated test DB:

1. **Booking rollback check (constraint/validation path):** submit invalid booking (missing/invalid class or bad payload) and confirm no new booking row created.
2. **Refund rollback/idempotency safety:** refund unknown PNR -> 404, no refund row. Refund already refunded booking -> 409/idempotent response, no extra row.
3. **DB-side failure simulation (controlled, test DB only):** temporarily revoke INSERT on `simulated_refund` for the app session user *is not safe without admin/user management*; alternatively stop app and run a transaction manually in test DB that inserts refund then `ROLLBACK` to prove atomicity pattern — but this tests MySQL, not app code.

**Limitation (must be reported):** true app-level persistence-failure rollback (e.g., fail booking insert after lock) cannot be proven without code fault injection or a mock. Existing H2 unit/service rollback test covers simulation execution rollback but not passenger booking/refund forced mid-transaction failure. This item is **PARTIALLY VERIFIABLE** in read-only plan; full proof needs an approved test harness change.

**SQL count-before/after pattern:**
```powershell
# capture counts before
# perform failing request
# capture counts after; expect identical
```

### Phase 8 — Cleanup (dedicated test DB only)
```powershell
$TestDb='railcore_coa_phasef_test'
$ProdDb='railcore_coa'
# HARD SAFETY GUARDS
if ($TestDb -ne 'railcore_coa_phasef_test') { throw 'REFUSE: unexpected test db name' }
if ($TestDb -eq $ProdDb) { throw 'REFUSE: prod db' }

# Stop app process by recorded PID only after confirming command line belongs to this jar/test port
$pid = Get-Content (Join-Path $env:TEMP 'railcore-phasef-mysql-verify.pid')
# Confirm process is java -jar ...railcore-coa-backend... and uses test port context before stop
Get-CimInstance Win32_Process -Filter "ProcessId=$pid" | Select-Object ProcessId,CommandLine
# Stop-Process -Id $pid -Force  (only after confirmation)

# Drop ONLY the dedicated test DB
mysql --host=127.0.0.1 --port=3306 --user=$env:DB_USERNAME --password=$env:DB_PASSWORD -e "DROP DATABASE IF EXISTS \`railcore_coa_phasef_test\`;" 2>$null

# Verify prod DB untouched
mysql --host=127.0.0.1 --port=3306 --user=$env:DB_USERNAME --password=$env:DB_PASSWORD --batch -e "SHOW DATABASES LIKE 'railcore_coa_phasef_test'; SELECT COUNT(*) FROM simulated_booking; SELECT COUNT(*) FROM simulated_refund;" $ProdDb 2>$null
```
**Expected:** test DB absent; `railcore_coa` counts unchanged from Phase 0 baseline.

### Phase 9 — Evidence capture (no secrets)
Capture to `documentation/07-reports/` or temp logs (no passwords/URLs with credentials):
- Commands run (redacted) and exit codes.
- App health JSON.
- Each concurrent booking/refund HTTP status + JSON body.
- SQL count snapshots (test DB) before/after each scenario.
- `railcore_coa` baseline and post-check counts (must match).
- Process ID/command line confirmation before stop.
- Final pass/fail table.

## 5. Expected results matrix

| Scenario | Expected result |
|---|---|
| 2 concurrent bookings for last available seat (same train/date/class/quota) | 1x 201 CONFIRMED, 1x 409 CONFLICT, no 500; confirmed count = prior+1 |
| GENERAL booking when TATKAL has seats | GENERAL count increases only; TATKAL availability/count unchanged |
| TATKAL booking | TATKAL count increases only; GENERAL unchanged |
| N simultaneous refunds same PNR | 0x 500; 1 refund row; same refund reference in all successful idempotent responses; booking REFUNDED |
| Invalid request / not found | 4xx with standard error envelope; no row count change |
| Prod DB guard | `railcore_coa` booking/refund counts identical to baseline |

## 6. Risks / blockers

- **Migration scripts contain `USE railcore_coa;`** — safe execution requires temp filtered copies (not source modification). This is manageable but must be done carefully.
- **No Testcontainers/Docker** — cannot auto-provision disposable MySQL; manual dedicated DB is the path.
- **True app rollback-on-persistence-failure** not fully provable without fault injection/test harness change.
- **MySQL credentials exist in env vars** — commands must not echo them.
- **Port/process conflicts** — use dedicated port 18084 and PID file.
- **Locking proof is behavioral** (observed outcomes/counts) plus code inspection; MySQL internal lock traces not captured unless general_log enabled (not recommended).

## 7. Approval gate

**No action taken.** This is a plan only. Execution requires explicit user approval and must follow every safety check above. If any safety check fails (wrong DB name, USE statement found in temp SQL, prod count drift, unexpected process), stop immediately.

**Recommended approval decision:** approve execution of Phases 0-9 against `railcore_coa_phasef_test` only, with mandatory pre/post `railcore_coa` count verification.
