# RAILCORE Backend Phase E Implementation Report

## Scope (Phase E only)
Implemented simulation execution wiring only:
- REST execution endpoints (POST /api/v1/simulations/{module}/run)
- Request validation + service orchestration
- Existing Phase D engine execution
- Result mapping + MySQL/JPA persistence (simulation_run + module result table)
- Run history/detail and metrics aggregation APIs
- JUnit 5 / Spring integration tests

Not implemented (approval gate): Phase F (/api/v1/client/*), Phase G, frontend changes, Ubuntu deployment/config changes.

## Execution Flow (implemented)
REST Controller -> @Valid request DTO -> SimulationExecutionService (validate/parse/build config) -> Phase D engine simulate() -> map result DTO/map -> persist SimulationRunEntity + module result entity (transactional) -> ApiResponse JSON

- Success path: creates simulation_run (status SUCCESS, simulated=true, timestamps/duration) and one module result row, stores summary JSON.
- Validation path: rejects bad input with existing global error envelope (VALIDATION_ERROR / BAD_REQUEST), does not execute engine.
- Not-found path: missing run/config returns NOT_FOUND envelope.

## New / Modified Java Classes
### New
- controller/SimulationExecutionController.java (5 execution endpoints)
- service/SimulationExecutionService.java (orchestration, mapping, persistence)
- dto/simulation/CacheRunRequest.java, CacheAccessRequest.java, VmRunRequest.java, Ieee754RunRequest.java, IoRunRequest.java, ConcurrencyRunRequest.java
- dto/simulation/SimulationRunDetailResponse.java
- src/test/resources/application-test.yml (H2 isolated test profile)
- 	est/.../controller/SimulationExecutionApiTest.java
- 	est/.../service/SimulationExecutionConcurrencyTest.java

### Modified
- controller/SimulationRunController.java (pagination params; module metrics endpoint)
- service/SimulationRunService.java (paged history, detail with persisted result summary, module metrics aggregation from persisted rows)
- dto/metrics/SimulationRunResponse.java (added 
esultSummary)
- 
epository/SimulationRunRepository.java and 5 result repositories (pagination/count/findByRunId/findByRunIdIn)
- 	est/.../controller/SimulationRunApiTest.java (pagination/metrics assertions; test-profile/cleanup fix)
- 	est/.../controller/HealthAndConfigApiTest.java, 	est/.../RailcoreCoaApplicationTests.java (test profile)

### Phase D engines
Reused as-is (no algorithm rewrite): CacheSimulator, VmSimulator, Ieee754Analyzer/Ieee754ArithmeticSimulator, IoSimulator, ConcurrencySimulator.

## REST Endpoints Added / Completed
- POST /api/v1/simulations/cache/run
- POST /api/v1/simulations/vm/run
- POST /api/v1/simulations/ieee754/run
- POST /api/v1/simulations/io/run
- POST /api/v1/simulations/concurrency/run
- GET /api/v1/simulations/runs (supports moduleType, optional page,size; returns legacy list when no pagination params for A-C compatibility)
- GET /api/v1/simulations/runs/{id} (returns persisted run detail + result summary)
- GET /api/v1/metrics/summary (real persisted aggregate counts)
- GET /api/v1/metrics/{moduleType} (real persisted module metrics)

## Request/Response Examples (representative)
### Cache run request
`json
{
  "name":"cache-smoke","mappingType":"DIRECT_MAPPED","cacheSizeBytes":64,"blockSizeBytes":16,"associativity":1,
  "replacementPolicy":"LRU","writePolicy":"WRITE_THROUGH","hitLatencyCycles":1,"missPenaltyCycles":10,
  "accesses":[{"address":0,"type":"READ"},{"address":16,"type":"READ"},{"address":0,"type":"READ"},{"address":32,"type":"READ"}]
}
`

### Cache run response (actual MySQL smoke, trimmed)
`json
{"success":true,"simulated":true,
 "data":{"id":7,"moduleType":"CACHE","status":"SUCCESS","simulated":true,"durationMs":478,
 "result":{"hits":1,"misses":3,"hitRatio":0.25,"missRatio":0.75,"amatCycles":8.5,"memoryWrites":0,"evictions":0,...}},
 "error":null,"path":"/api/v1/simulations/cache/run"}
`

### Invalid request (integration test behavior)
Returns HTTP 400 with error.code="BAD_REQUEST" / validation envelope (no engine execution).

### Missing run
GET /api/v1/simulations/runs/999999 -> HTTP 404 error.code="NOT_FOUND".

## Database / Persistence
- Reused existing schema tables (simulation_run, cache_simulation_result, m_simulation_result, ieee754_result, io_simulation_result, concurrency_simulation_result).
- **No schema migration created** (no essential schema change required).
- Mapping notes (documented, schema-compatible):
  - Cache: Phase D engine is single-level; persisted into existing L1/global columns (L2=0), details in 
otes_json; API returns actual hit/miss/hitRatio/missRatio/AMAT.
  - VM: persisted page faults/TLB hits/misses/hit ratio/fault rate/EAT; page hits/hit ratio included in notes/API result.
  - IEEE754: persisted operation/operands/result decimal/hex/sign/exponent/mantissa/rounding note/delta; full step/format breakdown returned in API result.
  - I/O: persisted cycles/cpu busy-idle/bus/interrupt/throughput/latency; transfer units/utilization/steps in notes/API result.
  - Concurrency: existing columns reused for compatibility (p95_latency_ms_model stores parallel makespan cycles; 	hroughput_rps_model stores parallel throughput tasks/1000 cycles; contention stores overhead cycles). Canonical speedup/efficiency/makespan/worker loads/completed task count stored in 
otes_json and API result.

## Tests / Verification (actual)
Executed in ackend/:
- mvn test -> **BUILD SUCCESS**
  - **Tests run: 56, Failures: 0, Errors: 0, Skipped: 0**
- mvn -DskipTests clean package -> **BUILD SUCCESS**
  - Jar: ackend/target/railcore-coa-backend-0.1.0-SNAPSHOT.jar

Test coverage added for Phase E:
- All 5 execution endpoints (valid requests) + persistence assertions (SimulationExecutionApiTest)
- Invalid config/input (cache empty accesses) -> 400
- Missing run id -> 404
- Run-history pagination/filter endpoint and module metrics endpoint (SimulationRunApiTest)
- Concurrent simulation execution requests persist distinct runs (SimulationExecutionConcurrencyTest, 4 parallel concurrency runs)
- Existing A-D tests retained and passing (context + health/config + simulation algorithm tests)

## MySQL Verification (actual)
- Environment: local Windows MySQL 8.4 (MySQL80 service running), DB 
ailcore_coa configured via existing env vars (DB_* present; password not printed).
- Started packaged jar on port 18081 and verified: GET /api/v1/health -> databaseConnected:true.
- Executed real HTTP POST: POST /api/v1/simulations/cache/run -> HTTP 201, success:true, status:SUCCESS, run id=7, metrics returned.
- Verified MySQL rows (actual query):
  - simulation_run: id 7, module_type CACHE, status SUCCESS, duration_ms 478
  - cache_simulation_result: run_id 7, DIRECT_MAPPED, total_accesses 4, l1_hits 1, l1_misses 3, global_hit_ratio 0.250000, amat_cycles 8.5000
- Smoke jar process stopped after verification.

MySQL integration note: automated JUnit/Spring tests ran on H2 test profile (isolated). Real MySQL persistence was smoke-verified for health + cache execution path as above; not every endpoint was manually smoke-called against MySQL in this session.

## Security / Reliability
- No credentials hardcoded; DB config remains env-var based.
- Request DTO validation (@Valid, min/max/required fields) + service-level bounds (MAX_ACCESSES=10000, MAX_TASKS=20000, max task cost).
- Global exception handler returns safe error envelopes; no DB credentials/internal stack traces exposed.
- Transactional service methods used for persistence.

## Known Limitations / Issues
- Concurrency result DB columns are semantically reused for schema compatibility (canonical names in API result/notes_json).
- Cache DB schema is L1/L2-shaped while engine is single-level; represented compatibly.
- Automated integration tests use H2 (create-drop) for isolation; MySQL was smoke-verified but not used for the full JUnit suite.
- Validation failures are returned as errors and not persisted as simulation_run rows (by design in current flow).
- No Phase F client simulation endpoints and no Phase G hardening/deployment work.

## Remaining Work (next phases)
- Phase F: simulated passenger/client endpoints (/api/v1/client/*) and client-safe flows using simulated data only.
- Phase G: hardening, fuller MySQL integration test pipeline, Docker/Ubuntu deployment packaging, observability/security hardening, frontend integration as separately approved.

---

## Phase E Closure Addendum (2026-12-09, approved plan)

### Closure actions completed
- Added invalid-input tests for VM, IEEE754, I/O, and concurrency execution endpoints; each asserts HTTP 400 and no simulation_run/module-result persistence.
- Added isolated rollback test SimulationExecutionRollbackTest (MockBean forces result-repo save failure) proving transaction rollback leaves no simulation_run row.
- Re-ran full Maven test suite and clean package build.
- Ran real local Windows MySQL smoke for all 5 execution endpoints and verified persisted rows + run history/detail/metrics endpoints.

### Test/build evidence (exact)
- mvn test (backend, H2 test profile): **BUILD SUCCESS** — Tests run: **61**, Failures: **0**, Errors: **0**, Skipped: **0**.
- mvn -DskipTests clean package: **BUILD SUCCESS**.

### Real MySQL verification evidence (local dev MySQL 8.4, MySQL80; env vars; no secrets printed)
- Baseline before smoke: simulation_run=1, cache_simulation_result=0, vm_simulation_result=0, ieee754_result=0, io_simulation_result=0, concurrency_simulation_result=0, max_run_id=6.
- GET /api/v1/health on port 18082: HTTP 200, databaseConnected:true.
- POST execution results (HTTP 201, SUCCESS): CACHE id=8 (hits=1, misses=3, hitRatio=0.25, amat=8.5); VM id=9 (pageFaults=6, faultRate=1.0, eatNs=100101.0); IEEE754 id=10 (ADD 0.1+0.2, 0x3E99999A); IO_DMA id=11 (DMA BURST, latency/total 1094 cycles, throughput 0.936015); CONCURRENCY id=12 (speedup 3.980488, makespan 205).
- GET verification: /api/v1/simulations/runs/{8..12} returned persisted details; /api/v1/simulations/runs?moduleType=CACHE&page=0&size=5 returned paged history; /api/v1/metrics/summary and module metrics for CACHE/VM/IEEE754/IO_DMA/CONCURRENCY/FULL returned expected aggregates/notes.
- DB verification (rows present): simulation_run IDs 8-12 present with SUCCESS; matching result rows present for cache(id8), vm(id9), ieee754(id10), io_dma(id11), concurrency(id12).
- Invalid request on MySQL-backed app: POST VM with empty irtualAddresses => HTTP 400 BAD_REQUEST.
- Data safety: no drop/truncate/reset/recreate; no pre-existing records deleted; verification rows 8-12 left in place.

### Approved decisions recorded
- Validation failures return HTTP 400 and do **not** create simulation_run or result records.
- GET /api/v1/metrics/FULL remains explicitly out of scope for Phase E.
- Existing cache/concurrency compatibility mappings preserved and documented (no schema migration).

### Remaining gaps / boundaries
- Automated JUnit suite uses H2 test profile (not MySQL Testcontainers/real-MySQL JUnit). Real MySQL smoke was executed manually for all 5 endpoints.
- Phase F/G not started. Frontend/server dashboard unchanged. No Ubuntu deployment.

## MySQL Cleanup Reconciliation (2026-12-09, targeted)

### Before cleanup (verified)
- Counts: simulation_run=6, cache_simulation_result=1, m_simulation_result=1, ieee754_result=1, io_simulation_result=1, concurrency_simulation_result=1.
- Rows present: IDs 6 (CACHE, SUCCESS, duration 5, requested_by NULL, pre-existing) and 8-12 (the five Phase E verification runs: phasee-closure-cache/vm/ieee/io/concurrency, 2026-12-09 17:46:29-30Z window).
- Child rows confirmed: run 8 -> cache_simulation_result only; run 9 -> vm_simulation_result only; run 10 -> ieee754_result only; run 11 -> io_simulation_result only; run 12 -> concurrency_simulation_result only. Run 6 had no child result rows.

### FK safety confirmation
- cache_simulation_result.run_id, m_simulation_result.run_id, ieee754_result.run_id, io_simulation_result.run_id, concurrency_simulation_result.run_id all reference simulation_run.id with ON DELETE CASCADE (confirmed via information_schema).

### Targeted cleanup executed (no DROP/TRUNCATE/reset/schema recreation)
- Transactional delete: START TRANSACTION; DELETE FROM simulation_run WHERE id IN (8,9,10,11,12) AND requested_by IN ('phasee-closure-cache','phasee-closure-vm','phasee-closure-ieee','phasee-closure-io','phasee-closure-concurrency'); => ROW_COUNT()=5; COMMIT;
- Auto-increment counter not reset.

### After cleanup (verified)
- Counts: simulation_run=1, cache_simulation_result=0, m_simulation_result=0, ieee754_result=0, io_simulation_result=0, concurrency_simulation_result=0.
- Remaining run: **ID 6** (CACHE, SUCCESS, duration 5, requested_by NULL, started_at 2026-12-08 16:30:20) intact.
- No pre-existing records deleted.
