# RAILCORE Backend Development Readiness Audit

**Date:** 2026-12-08  
**Scope:** Backend readiness audit only (no backend implementation changes made)  
**Project:** `C:\Users\HP\RAILCORE-COA-PROJECT`  
**Status:** Audit complete; implementation awaiting approval

## 1. Audit Summary

The workspace was inspected before planning. Existing frontend, assets, and documentation were preserved. No frontend code was modified. No Ubuntu/server configuration was performed.

### Inspected sources (source of truth)
- `PROJECT_OVERVIEW.md`
- `README.md`
- `documentation/01-project-planning/REQUIREMENTS_AND_SCOPE.md`
- `documentation/01-project-planning/ASSUMPTIONS_AND_CONSTRAINTS.md`
- `documentation/01-project-planning/DEVELOPMENT_ROADMAP.md`
- `documentation/02-system-design/SYSTEM_ARCHITECTURE.md`
- `documentation/02-system-design/DATA_FLOW_AND_API_PLAN.md`
- `documentation/02-system-design/ARCHITECTURE_DECISIONS.md`
- `documentation/03-ui-ux-design/CLIENT_UI_UX_SPEC.md`
- `documentation/03-ui-ux-design/SERVER_DASHBOARD_UI_UX_SPEC.md`
- `documentation/04-frontend-planning/CLIENT_FRONTEND_PLAN.md`
- `documentation/04-frontend-planning/SERVER_DASHBOARD_PLAN.md`
- `documentation/05-backend-planning/BACKEND_MODULE_PLAN.md`
- `documentation/05-backend-planning/SIMULATION_ENGINE_PLAN.md`
- `documentation/06-testing/TESTING_STRATEGY.md`
- `documentation/07-reports/*` (existing reports)
- `backend/README.md`
- `client-frontend/` (structure, `package.json`, `App.tsx`, dashboard entry)

### Key constraints confirmed
- Academic COA simulation platform; no real railway booking/IRCTC integration.
- Keep client frontend and server dashboard separate; backend is source of simulation truth (ADR-004).
- REST JSON API (ADR-002). Simulated metrics must be labeled/treated as simulated (ADR-003).
- Java 21, Spring Boot 3.x, Maven, MySQL 8.
- Windows development now; Ubuntu Server deployment later (no Ubuntu actions now).
- No fake implementations presented as complete; no mock data in production mode; no hardcoded credentials.

## 2. Existing Backend Status

**Current backend state: placeholder only.**

| Item | Status | Evidence |
|---|---|---|
| `backend/` directory | Present | contains `README.md` only |
| Spring Boot project / Maven (`pom.xml`) | Missing | no pom.xml |
| Java source (`src/main/java`) | Missing | no source tree |
| Application config (`application*.yml/properties`) | Missing | none |
| REST controllers | Missing | none |
| Services/business logic | Missing | none |
| Simulation engine modules | Missing | none |
| JPA entities/repositories | Missing | none |
| DTOs/validation/error handling | Missing | none |
| Database scripts | Missing | no `backend/database/` |
| Tests | Missing | no test sources |
| Actuator/health endpoint | Missing | no running app |
| Environment example/secrets handling | Missing | none |
| Deployment artifacts (systemd/nginx) | Missing | none |

**Conclusion:** No backend functionality exists yet. The backend must be created from scratch under `backend/` while preserving the existing README as reference or replacing it with an implemented backend README (after approval).

## 3. Existing Frontend / Integration Status (for alignment)

- `client-frontend/` is a Vite + React + TypeScript prototype (React 18, Vite 6; no router/API client/state library yet). 
- Current UI is a passenger-portal home/dashboard shell (`App.tsx`, `components/dashboard/*`, intro overlay). It includes nav targets for search/availability/booking/PNR/refund/bookings/help/about but no backend API wiring.
- No frontend calls to backend endpoints were found; no API base URL config is present.
- `server-dashboard/` exists as a placeholder (`README.md` only).
- Implication: backend API can be designed to the documented contract, but frontend integration will require later explicit frontend work (not part of this task).

## 4. Missing Components (Required)

### Project/bootstrap
- Maven Spring Boot project (`pom.xml`, wrapper optional, `.gitignore` entries as needed).
- `src/main/java/com/railcore/...` package structure.
- `src/main/resources/application.yml`, `application-dev.yml`, `application-prod.yml` (env-driven).
- `.env.example` / environment variable documentation (no secrets).

### API layer
- Health/meta endpoints.
- Simulation configuration endpoints.
- Cache/VM/IEEE754/IO/concurrency simulation endpoints.
- Metrics and simulation history endpoints.
- Request/response DTOs, validation annotations, consistent error envelope.
- Global exception handler (`@ControllerAdvice`) and domain exceptions.

### Domain/service layer
- Simulation orchestration services (no business logic in controllers).
- Configuration validation service/rules.
- Metric aggregation/history service.
- Deterministic seeded execution support where applicable.

### Simulation engine (COA modules)
- Workload generator (synthetic rail-ticketing request patterns; simulated).
- Cache simulator: direct-mapped, set-associative, fully associative.
- Replacement policies: LRU, FIFO, Random (seeded).
- Write policies: write-through, write-back (and documented allocation assumption).
- Metrics: hit/miss/ratios/AMAT.
- Virtual memory: paging + TLB, FIFO/LRU page replacement, page fault/EAT metrics.
- IEEE 754 single-precision arithmetic for fare/refund simulation (bit-field representation + rounding delta).
- I/O simulation: programmed I/O, interrupt-driven I/O.
- DMA simulation: burst and cycle-stealing modes.
- Concurrency/workload processing model (simulated workers/queue), throughput/latency stats.
- Clear labeling/separation of simulated metrics vs real host measurements.

### Persistence (MySQL 8)
- Database creation script.
- Schema/table scripts with PK/FK/indexes/constraints.
- Minimal development seed data (only where necessary).
- JPA entities/repositories for configs/runs/metrics/history.

### Testing/docs/deployment readiness
- JUnit 5 unit tests for calculations/simulation algorithms.
- Integration test plan and initial Spring context/API tests (as implemented).
- Backend README, Windows/MySQL setup, API docs, schema docs, test plan.
- Ubuntu deployment guide, systemd template, Nginx reverse-proxy example, rollback instructions.

## 5. Proposed Backend Architecture

### 5.1 Layering
```text
Controller (REST, DTO validation only)
  -> Service (orchestration, transactions, use-case flow)
      -> Simulation Engine (pure COA logic/calculations)
      -> Metrics/History Service
      -> Repository (Spring Data JPA)
          -> MySQL 8
```

Rules:
- Controllers: request/response mapping + validation trigger only; no simulation/math/business logic.
- Services: orchestrate runs, persist results, map domain <-> DTO.
- Simulation engine: deterministic, testable Java classes; no Spring web/DB coupling.
- Repositories: persistence only.
- All outputs marked as simulated/modelled where applicable.

### 5.2 Proposed package structure
```text
backend/
  pom.xml
  .env.example
  database/
    01_create_database.sql
    02_schema.sql
    03_seed_dev.sql
  deploy/
    railcore-backend.service
    nginx-railcore.conf
  docs/ (or backend README + markdown docs)
  src/main/java/com/railcore/coa/
    RailcoreCoaApplication.java
    config/
    controller/
    service/
    repository/
    entity/
    dto/
      common/
      simulation/
      metrics/
    exception/
    simulation/
      cache/
      memory/
      floatingpoint/
      io/
      concurrency/
      common/
    metrics/
  src/main/resources/
    application.yml
    application-dev.yml
    application-prod.yml
  src/test/java/com/railcore/coa/
```

### 5.3 API style (proposed)
- Base path: `/api/v1`
- JSON request/response DTOs.
- Consistent envelope:
```json
{
  "success": true,
  "simulated": true,
  "data": {},
  "error": null,
  "timestamp": "ISO-8601"
}
```
- Error envelope includes `code`, `message`, `details`, `path`, `timestamp`.
- Validation errors return 400 with field-level details.
- No stack traces in responses.

## 6. Database Design Proposal (MySQL 8)

Database name (dev default): `railcore_coa` (overridable by env). All scripts idempotent where safe.

### 6.1 Tables (minimum)

1. `simulation_config`
- Purpose: reusable named configuration presets.
- Columns: `id` (PK, BIGINT), `name`, `module_type` (ENUM/string), `config_json` (JSON), `created_at`, `updated_at`.
- Constraints: unique (`name`, `module_type`).
- Index: `module_type`, `created_at`.

2. `simulation_run`
- Purpose: simulation history / run metadata.
- Columns: `id` (PK, BIGINT/UUID char), `module_type`, `config_id` (FK nullable), `status` (SUCCESS/FAILED/VALIDATION_ERROR), `seed` (nullable), `simulated` (bool default true), `requested_by` (nullable), `input_json` (JSON), `summary_json` (JSON), `error_message` (nullable), `started_at`, `completed_at`, `duration_ms`.
- FKs: `config_id -> simulation_config.id`.
- Indexes: `module_type`, `status`, `started_at`, `config_id`.

3. `cache_simulation_result`
- Purpose: cache-level metrics.
- Columns: `id` (PK), `run_id` (FK unique), `mapping_type`, `replacement_policy`, `write_policy`, `l1_size_bytes`, `l2_size_bytes`, `block_size_bytes`, `l1_hits`, `l1_misses`, `l2_hits`, `l2_misses`, `total_accesses`, `l1_hit_ratio`, `l2_hit_ratio`, `global_hit_ratio`, `amat_cycles`, `memory_writes`, `notes_json`.
- FK: `run_id -> simulation_run.id` ON DELETE CASCADE.

4. `vm_simulation_result`
- Purpose: VM/TLB/paging metrics.
- Columns: `id`, `run_id` (FK unique), `page_size_bytes`, `tlb_entries`, `num_frames`, `page_replacement_policy`, `total_references`, `tlb_hits`, `tlb_misses`, `page_faults`, `tlb_hit_ratio`, `page_fault_rate`, `eat_ns`, `notes_json`.

5. `ieee754_result`
- Purpose: IEEE 754 calculation record.
- Columns: `id`, `run_id` (FK unique), `operation_type` (FARE/REFUND/GENERIC), `input_a`, `input_b` (nullable), `result_decimal`, `result_hex`, `sign_bit`, `exponent_bits`, `mantissa_bits`, `rounding_note`, `delta_value`.

6. `io_simulation_result`
- Purpose: programmed/interrupt/DMA metrics.
- Columns: `id`, `run_id` (FK unique), `io_mode` (PROGRAMMED_IO/INTERRUPT_DRIVEN/DMA), `dma_mode` (nullable: BURST/CYCLE_STEALING), `data_size_bytes`, `cpu_busy_cycles`, `cpu_idle_cycles`, `bus_cycles`, `interrupt_count`, `throughput_value`, `latency_cycles`, `notes_json`.

7. `concurrency_simulation_result`
- Purpose: concurrent workload metrics.
- Columns: `id`, `run_id` (FK unique), `worker_count`, `request_count`, `workload_profile`, `avg_latency_ms_model`, `p95_latency_ms_model` (nullable), `throughput_rps_model`, `queue_max`, `contention_events`, `notes_json`.

8. `api_request_log` (optional/minimal, dev-safe)
- Purpose: request history for dashboard/client history endpoints.
- Columns: `id`, `endpoint`, `method`, `simulated_operation` (nullable), `client_id` (nullable), `status_code`, `duration_ms`, `created_at`, `summary_json`.
- Indexes: `created_at`, `client_id`, `simulated_operation`.
- Note: no sensitive payloads; can be disabled in prod by config.

### 6.2 Design notes
- Use numeric types for metrics; JSON only for flexible config/trace summaries.
- Keep schema normalized for core metrics but avoid over-modeling traces.
- No real train schedule/PNR/ticket inventory tables. Any "train/PNR/booking" operation is simulated by service logic and recorded as simulation/request history, not as real reservation state.
- Dev seed data: only sample simulation configs (cache/vm/io/concurrency) and no credentials.

## 7. API Design Proposal

All endpoints prefixed with `/api/v1`. All simulation responses include `simulated: true`.

### 7.1 Health / meta
- `GET /actuator/health` (Actuator) and/or `GET /api/v1/health` (simple app health DTO).
- `GET /api/v1/meta/config-options` — allowed enums/ranges/defaults for UI forms.

### 7.2 Simulation configuration
- `POST /api/v1/configs` — create config preset.
- `GET /api/v1/configs` — list presets (filter by module type).
- `GET /api/v1/configs/{id}` — get preset.
- `PUT /api/v1/configs/{id}` — update preset.
- `DELETE /api/v1/configs/{id}` — delete preset.

### 7.3 Cache simulation
- `POST /api/v1/simulations/cache/run` — run cache simulation.
- Request DTO: mapping, replacementPolicy, writePolicy, l1/l2/block sizes, latencies, access sequence or workload profile, seed.
- Response DTO: runId, config echo, hits/misses/ratios, AMAT, per-level summary, simulated=true.

### 7.4 Virtual memory simulation
- `POST /api/v1/simulations/vm/run` — run VM/TLB/page replacement simulation.
- Request: page size, frame count, TLB entries, page replacement (FIFO/LRU), reference sequence/workload, latencies, seed.
- Response: TLB hits/misses, page faults, fault rate, EAT, trace summary.

### 7.5 IEEE 754 calculations
- `POST /api/v1/simulations/ieee754/calculate` — compute IEEE 754 single-precision representation/arithmetic.
- Request: operation (FARE_TOTAL/REFUND/ADD/SUBTRACT/MULTIPLY), operands, rounding note options.
- Response: decimal result, 32-bit binary/hex, sign/exponent/mantissa, stored float value, rounding delta.

### 7.6 I/O and DMA simulation
- `POST /api/v1/simulations/io/run` — run programmed I/O / interrupt-driven / DMA simulation.
- Request: mode, dmaMode (BURST/CYCLE_STEALING when DMA), data size, cycle/overhead params, seed where relevant.
- Response: CPU busy/idle, bus cycles, interrupts, transfer time/latency, throughput.

### 7.7 Concurrent workload generation / processing
- `POST /api/v1/simulations/concurrency/run` — generate synthetic workload and process concurrently (simulated).
- Request: workloadProfile (READ_HEAVY/WRITE_HEAVY/MIXED/BURST), requestCount, workerCount, seed, operation mix.
- Response: runId, generated workload summary, throughput, avg/p95 latency (modelled), queue stats.

### 7.8 Simulation metrics / history
- `GET /api/v1/simulations/runs` — history list (filters: moduleType, status, from/to, limit).
- `GET /api/v1/simulations/runs/{runId}` — run details + typed result.
- `GET /api/v1/metrics/summary` — aggregate metrics for dashboard cards.
- `GET /api/v1/metrics/timeseries` — chart-ready series (simulated run metrics over time).

### 7.9 Simulated client-operation endpoints (alignment with docs; simulated only)
To align with existing client/frontend plan without inventing real rail data:
- `POST /api/v1/client/search` (simulated)
- `POST /api/v1/client/availability` (simulated)
- `POST /api/v1/client/bookings` (simulated)
- `GET /api/v1/client/pnr/{pnr}` (simulated deterministic lookup/generation)
- `POST /api/v1/client/refunds` (simulated; uses IEEE 754 logic)
- `GET /api/v1/client/history` (simulated request history)

These endpoints will return synthetic, clearly labeled simulation responses and must not claim real schedules/ticket inventory/bookings.

### 7.10 DTO/validation rules (examples)
- Enums validated (`@NotNull`, custom enum validators where needed).
- Sizes/counts/latencies: `@Positive`, `@Min`, `@Max` (bounded for safety).
- Power-of-two validation where required (cache line/block/size as per rule).
- Mapping/associativity compatibility checks.
- Replacement policy compatibility (VM supports FIFO/LRU).
- `seed` optional integer.
- Workload/request counts capped to safe limits for academic demo.

## 8. COA Simulation Requirements Mapping

| Requirement | Planned implementation | Measurable output |
|---|---|---|
| Direct-mapped / set-associative / fully associative cache | `simulation/cache` mapping strategies + address breakdown | tag/index/offset decisions, hits/misses by mapping |
| LRU / FIFO / Random replacement | `simulation/cache` replacement policies (seeded Random) | evictions, miss/hit outcomes |
| Write-through / write-back | write policy handlers | memory writes, dirty evictions, AMAT impact inputs |
| Hit/miss ratio & AMAT | `metrics` calculators | L1/L2/global hit ratios, AMAT cycles |
| Virtual memory paging + TLB | `simulation/memory` page table + TLB model | TLB hits/misses, translated access result |
| FIFO/LRU page replacement | page replacement strategies | page faults, replacements |
| Page-fault metrics | VM metrics aggregator | page faults, fault rate, EAT |
| IEEE 754 floating-point calculations | `simulation/floatingpoint` float32 utility | sign/exponent/mantissa, hex/binary, rounding delta |
| Programmed I/O, interrupt-driven I/O, DMA | `simulation/io` mode simulators | CPU busy/idle, interrupts, transfer latency |
| DMA burst and cycle-stealing | DMA mode strategy | bus cycles, CPU stall/interleave metrics |
| Concurrent request processing | `simulation/concurrency` simulated worker pool/queue | throughput, avg/p95 model latency, queue stats |
| Simulation cycles / quantitative results | all modules return numeric metrics | run summary + persisted metrics/history |

**Measurement integrity rule:** all engine outputs are modelled/simulated values from configured parameters. No real hardware cycle counters/PMU metrics will be presented as simulator outputs.

## 9. Testing and Documentation Plan

### 9.1 Unit tests (JUnit 5)
- Cache mapping index/tag calculation (direct/set/fully associative).
- Replacement behavior (LRU/FIFO/Random with seed).
- Write-through vs write-back memory write/dirty eviction counts.
- AMAT/hit-ratio calculators.
- VM translation/TLB hit-miss and FIFO/LRU page replacement.
- IEEE 754 bit decomposition and rounding delta cases.
- I/O programmed vs interrupt overhead calculations.
- DMA burst vs cycle-stealing cycle/latency calculations.
- Concurrency queue/latency/throughput aggregation.
- Validation rules for invalid configs.

### 9.2 Integration tests
- Spring context loads with test profile.
- Controller validation/error envelope tests (MockMvc).
- Health endpoint test.
- Repository/JPA schema smoke test (MySQL test profile or Testcontainers if approved/available; fallback H2 only for non-MySQL-specific smoke tests, with MySQL used for real dev/prod).
- End-to-end simulation run endpoint persists history/result.

### 9.3 Documentation to produce
- `backend/README.md` (replace placeholder after implementation).
- `backend/docs/WINDOWS_DEVELOPMENT_SETUP.md`
- `backend/docs/MYSQL_SETUP.md`
- `backend/docs/API_DOCUMENTATION.md`
- `backend/docs/DATABASE_SCHEMA.md`
- `backend/docs/TEST_PLAN.md`
- `backend/docs/UBUNTU_DEPLOYMENT_GUIDE.md`
- `backend/docs/ENVIRONMENT_VARIABLES.md`
- `backend/database/` SQL scripts with comments.

## 10. Deployment Readiness Plan (No execution now)

### 10.1 Build/run artifacts
- Maven build: `mvn clean package` (Windows dev).
- Runnable JAR: `backend/target/railcore-coa-backend-<version>.jar`.
- Production profile: `SPRING_PROFILES_ACTIVE=prod`.

### 10.2 Config/secrets
- Environment variables for DB URL/user/password, port, CORS origins, log level.
- `.env.example` with placeholder values only.
- No credentials committed.

### 10.3 Ubuntu deployment support files (templates only)
- `deploy/railcore-backend.service` (systemd, runs as non-root service user, env file).
- `deploy/nginx-railcore.conf` (reverse proxy to backend port).
- Deployment guide: copy JAR, create env file, configure systemd, configure Nginx, start/enable service.
- Rollback: keep previous JAR, stop service, switch symlink/JAR, restart, verify health.

## 11. Risks / Decisions Needing Confirmation

1. **Client simulated-operation endpoints:** docs include client rail-operation endpoints; implement as simulated endpoints (recommended) or limit to simulation-only endpoints. Recommendation: implement simulated endpoints with strict "simulated" labeling and no real data.
2. **Persistence depth:** store full trace vs summary+metrics only. Recommendation: store summary + metrics + optional bounded trace sample for performance.
3. **MySQL test strategy:** use Testcontainers (Docker) for real MySQL integration tests, or MySQL local test DB. Needs confirmation based on available dev environment.
4. **Port/CORS defaults:** propose `8080` backend, configurable CORS origins for local frontend/dev.
5. **API versioning:** adopt `/api/v1` now to avoid breaking frontend later.

## 12. Implementation Phases (after approval)

### Phase A — Project skeleton & config
- Create Maven Spring Boot project structure under `backend/`.
- Add dependencies, actuator, validation, JPA, MySQL driver, test deps.
- Add env-driven profiles and `.env.example`.
- Add base package structure and application entrypoint.

### Phase B — Database & persistence foundation
- Add `backend/database/01_create_database.sql`, `02_schema.sql`, `03_seed_dev.sql`.
- Add JPA entities/repositories for configs/runs/results/logs.
- Add schema documentation.

### Phase C — Common API/DTO/error framework
- Add response/error DTOs, exception types, global exception handler.
- Add health/meta controllers and config CRUD skeleton.
- Add validation utilities.

### Phase D — Core simulation engine (pure logic + unit tests)
- Implement cache simulator (mapping/replacement/write/AMAT).
- Implement VM/TLB/page replacement.
- Implement IEEE 754 calculator.
- Implement I/O/DMA simulator.
- Implement concurrency/workload simulator.
- Add JUnit 5 tests per module.

### Phase E — Service orchestration & persistence wiring
- Implement services to run simulations, persist run/history/metrics.
- Wire controllers to services.
- Add metrics summary/history endpoints.

### Phase F — Client-simulated operation endpoints (if approved)
- Add simulated search/availability/booking/PNR/refund/history endpoints.
- Ensure no real rail data and clear simulated labeling.

### Phase G — Docs, tests, deployment artifacts
- Complete backend docs and API/schema/test documentation.
- Add systemd/Nginx templates and Ubuntu deployment/rollback guide.
- Run Maven tests/build on Windows and report actual results.

## 13. Files to be Created / Modified (Proposed)

### Modify
- `backend/README.md` (replace placeholder with real backend setup/usage after implementation)
- `project-management/CHANGELOG.md` (append backend implementation entries when work is done)
- `project-management/TASK_TRACKER.md` (add backend execution tasks/status when approved)

### Create (backend implementation)
- `backend/pom.xml`
- `backend/.env.example`
- `backend/.gitignore` (if needed for backend target/env files)
- `backend/src/main/java/com/railcore/coa/RailcoreCoaApplication.java`
- `backend/src/main/java/com/railcore/coa/config/*`
- `backend/src/main/java/com/railcore/coa/controller/*`
- `backend/src/main/java/com/railcore/coa/service/*`
- `backend/src/main/java/com/railcore/coa/repository/*`
- `backend/src/main/java/com/railcore/coa/entity/*`
- `backend/src/main/java/com/railcore/coa/dto/common/*`
- `backend/src/main/java/com/railcore/coa/dto/simulation/*`
- `backend/src/main/java/com/railcore/coa/dto/metrics/*`
- `backend/src/main/java/com/railcore/coa/exception/*`
- `backend/src/main/java/com/railcore/coa/simulation/cache/*`
- `backend/src/main/java/com/railcore/coa/simulation/memory/*`
- `backend/src/main/java/com/railcore/coa/simulation/floatingpoint/*`
- `backend/src/main/java/com/railcore/coa/simulation/io/*`
- `backend/src/main/java/com/railcore/coa/simulation/concurrency/*`
- `backend/src/main/java/com/railcore/coa/simulation/common/*`
- `backend/src/main/java/com/railcore/coa/metrics/*`
- `backend/src/main/resources/application.yml`
- `backend/src/main/resources/application-dev.yml`
- `backend/src/main/resources/application-prod.yml`
- `backend/src/test/java/com/railcore/coa/**/*Test.java`

### Create (DB/deploy/docs)
- `backend/database/01_create_database.sql`
- `backend/database/02_schema.sql`
- `backend/database/03_seed_dev.sql`
- `backend/deploy/railcore-backend.service`
- `backend/deploy/nginx-railcore.conf`
- `backend/docs/WINDOWS_DEVELOPMENT_SETUP.md`
- `backend/docs/MYSQL_SETUP.md`
- `backend/docs/API_DOCUMENTATION.md`
- `backend/docs/DATABASE_SCHEMA.md`
- `backend/docs/TEST_PLAN.md`
- `backend/docs/UBUNTU_DEPLOYMENT_GUIDE.md`
- `backend/docs/ENVIRONMENT_VARIABLES.md`

### Create (audit/report)
- `documentation/07-reports/RAILCORE_BACKEND_DEVELOPMENT_READINESS_AUDIT.md` (this report)

## 14. Approval Gate

No backend implementation has been started. Per instructions, work stops here pending approval.

**Requested approval decision:** approve Phase A-C skeleton + DB scripts first, or approve full Phase A-G implementation in one go.
