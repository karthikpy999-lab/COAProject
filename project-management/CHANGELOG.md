# Changelog

All notable project changes will be recorded here.

## [Unreleased]

## [0.6.0] - 2026-12-10 (Phase G-07 Server Dashboard - local implementation)
### Added
- Real server-dashboard React + TypeScript + Vite application in server-dashboard/ (replaced Phase 0 placeholder README-only state).
- Dashboard pages: Overview (health/DB/service status), Runs/Activity, Metrics & Analysis, Simulation Control, Reports (JSON/CSV export), Settings (local API base URL + refresh interval).
- Real backend API integration: /api/v1/health, /api/v1/meta/config-options, /api/v1/simulations/runs*, /api/v1/metrics/summary, /api/v1/metrics/{moduleType}, /api/v1/configs, simulation run endpoints.
- Loading/error/empty/success states, simulated-metric labeling, no-secrets/no-MySQL-exposure UI.
- Basic Vitest + Testing Library smoke tests and production build config.
- Verification: npm install PASS (retry after transient ECONNRESET), npm test PASS (2/2), npm build PASS, real backend API verification PASS against http://10.24.215.60 (health/summary/runs/meta/metrics by module/run detail + 5 POST simulation endpoints).
- Deployment prep (not deployed): Vite base `/dashboard/` for production build, same-origin API default in production, router basename from BASE_URL, Nginx dashboard config prepared (`server-dashboard/deploy/nginx-dashboard.conf`), report `documentation/07-reports/RAILCORE_G07_UBUNTU_DEPLOYMENT_PREPARATION.md`.

### Notes
- User-requested label: "Phase G-07" dashboard. Readiness plan/tracker maps server dashboard to G-08; G-07 in tracker is LAN client connectivity (separately tracked). Tracker updated accordingly.
- No backend business logic/schema changes. No deployment performed.

## [0.1.0] - 2026-12-07 (Phase 0)
### Added
- Created `RAILCORE-COA-PROJECT/` workspace structure (documentation, client-frontend, server-dashboard, backend, assets, project-management).
- Added root `README.md` and `PROJECT_OVERVIEW.md`.
- Added planning docs: requirements/scope, roadmap, assumptions/constraints.
- Added system design docs: architecture, data flow/API draft, architecture decisions.
- Added UI/UX docs: design tokens, client spec, server dashboard spec.
- Added frontend planning docs for client and dashboard.
- Added backend planning docs: module plan (13 mandatory modules) and simulation engine plan.
- Added testing strategy and report outline.
- Added task tracker, changelog, development notes.
- Added component README placeholders and references doc.

### Notes
- Phase 0 only: no implementation, no server changes, no fake simulation outputs.
- Existing workspace files were not modified or deleted.
- Synopsis PDF (`COA_PBL.pdf`) located but not machine-extracted in-session; reconciliation required.


## [0.2.0] - 2026-12-08 (Backend Phases A-C)
### Added
- Spring Boot 3.4 + Maven backend foundation under `backend/` (Java 21, `com.railcore.coa`).
- Env-var based configuration (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, etc.), `.env.example`, Actuator health exposure.
- MySQL 8 schema scripts (`backend/database/01_create_database.sql`, `02_schema.sql`, `03_seed_dev.sql`).
- JPA entities and repositories for simulation configs/runs/result tables.
- REST foundation with consistent response/error envelope and global validation/exception handling.
- Implemented endpoints: `/api/v1/health`, `/api/v1/meta/config-options`, `/api/v1/configs` CRUD, `/api/v1/simulations/runs*`, `/api/v1/metrics/summary`.
- JUnit 5/MockMvc tests, backend docs, and Ubuntu deployment templates (not deployed).

### Notes
- Phases D/E/F not implemented (no simulation execution engines/endpoints, no simulated passenger client endpoints).
- No frontend changes. No secrets committed.


## [0.3.0] - 2026-12-08 (Backend Phase D)
### Added
- Cache simulation engine (`simulation/cache`): direct-mapped, set-associative, fully associative; LRU/FIFO/Random (seeded); write-through/write-back; hit/miss/ratio/AMAT; trace output.
- Virtual memory simulation engine (`simulation/memory`): virtual-to-physical translation, TLB lookup/replacement, FIFO/LRU page replacement, page faults/hit ratio/TLB hit ratio/EAT.
- IEEE 754 simulation engine (`simulation/floatingpoint`): float32 bit-field analysis, add/multiply/subtract educational steps, rounding/precision-loss and edge-case handling.
- I/O simulation engine (`simulation/io`): programmed I/O, interrupt-driven I/O, DMA burst/cycle-stealing, modelled cycle/CPU/bus/throughput metrics.
- Concurrency simulation engine (`simulation/concurrency`): sequential vs parallel modelled comparison, overheads, deterministic workload generation, thread-safe execution verification.
- JUnit 5 algorithm tests for all Phase D modules (cache/VM/IEEE754/IO/concurrency).

### Notes
- Phase D engines are implemented and unit-tested only; no Phase E REST execution endpoints or persistence wiring added.
- No Phase F client simulation endpoints added. No frontend/Ubuntu/credential changes.

## [0.4.1] - 2026-12-09 (Backend Phase E Closure)
### Added
- Invalid-input execution API tests for VM, IEEE754, I/O and concurrency (400 + no persisted run/result rows).
- Isolated DB failure/transaction rollback test (SimulationExecutionRollbackTest) proving no partial simulation_run persistence.

### Verified
- mvn test: BUILD SUCCESS, 61 tests, 0 failures, 0 errors, 0 skipped.
- mvn -DskipTests clean package: BUILD SUCCESS.
- Real local Windows MySQL smoke (env vars, no secrets printed): all 5 execution endpoints persisted and were verified via run detail/history/metrics (run IDs 8-12). No DB reset/drop/truncate; no pre-existing records deleted.

### Decisions (approved)
- Validation failures return HTTP 400 and do not create simulation_run or result records.
- GET /api/v1/metrics/FULL remains explicitly out of scope for Phase E.
- Existing cache/concurrency compatibility mappings preserved with documentation (no schema migration).
## [0.4.0] - 2026-12-09 (Backend Phase E)
### Added
- Simulation execution REST endpoints for cache/VM/IEEE754/IO/concurrency (`/api/v1/simulations/*/run`).
- `SimulationExecutionService` orchestration: validate input, run Phase D engine, map metrics, persist run + module result.
- Run detail + paged history support and module metrics endpoint (`/api/v1/metrics/{moduleType}`) based on persisted results.
- Integration tests for execution endpoints, invalid input, missing run IDs, persistence, pagination/filtering, and concurrent requests.

### Notes
- No Phase F client endpoints, no Phase G hardening/deploy, no frontend/Ubuntu changes.
- Automated tests use H2 test profile; MySQL smoke verification performed for health + cache execution persistence.


## [0.5.0] - 2026-12-10 (Phase F - Simulated Passenger Operations)
### Added
- Additive MySQL migration `backend/database/04_phase_f_passenger_simulation.sql` (simulated train catalogue, bookings, refunds; no destructive ops).
- Passenger simulation APIs: `/api/v1/client/search`, `/availability`, `/bookings`, `/pnr/{pnr}`, `/refunds`, `/history`.
- Backend entities/repos/DTOs/service/controller for illustrative search, deterministic simulated availability, synthetic PNR booking, simulated refund/cancellation, demo history.
- Frontend typed API client and integrated workflows for Search/Availability/Booking/PNR/Refund/History + Help/About disclosures.
- `PassengerClientApiTest` and Phase F documentation/report updates.

### Verification
- `mvn test` PASS (63 tests, 0 failures, 0 errors, 0 skipped). `mvn -DskipTests clean package` PASS.
- `npm run build` PASS.
- Local MySQL smoke E2E PASS: search->availability->booking(PNR)->pnr lookup->refund->history (simulated only).

### Notes
- No real railway/IRCTC/inventory/payment/PNR integration. No Ubuntu deployment. No Phase G.

## [0.5.1] - 2026-12-10 (Phase F Concurrency Hardening)
### Changed
- Booking: transactional pessimistic lock on `simulated_train_service` row (`PESSIMISTIC_WRITE`) before availability recalculation; confirmed-booking count now filtered by exact train/date/class/**quota** (independent quota pools).
- Refund: transactional pessimistic lock on `simulated_booking` row by PNR; duplicate refund requests return existing refund reference/stable result (idempotent) with no duplicate refund row.
- Global exception mapping: pessimistic lock contention and data-integrity conflicts mapped to HTTP 409 `CONFLICT` (safe retry/no unexpected 500 for known races).

### Added
- `PassengerConcurrencyServiceTest` (H2): concurrent booking contention (1 seat remaining), quota isolation (GENERAL vs TATKAL), concurrent refund idempotency.
- Concurrency hardening report: `documentation/07-reports/RAILCORE_PHASE_F_CONCURRENCY_HARDENING_REPORT.md`.

### Verification
- `mvn test` PASS (66 tests, 0 failures, 0 errors, 0 skipped).
- `mvn -DskipTests clean package` PASS (BUILD SUCCESS).
- `npm run build` PASS.
- MySQL integration concurrency/locking tests: **NOT VERIFIED** (Docker/Testcontainers unavailable; H2-only results do not prove MySQL lock semantics).

### Notes
- No schema change. No DB record deletion. No credentials changed. No Ubuntu deployment. No Phase G.


## [0.5.2] - 2026-12-10 (Phase F Closure / Phase G Planning)
### Changed
- Phase F formally closed with documented limitations (user-approved). No further Phase F concurrency hardening; no DB schema/booking-refund logic changes.
- `documentation/07-reports/RAILCORE_PHASE_F_FINAL_VERIFICATION_REPORT.md` updated: Maven package retry PASS recorded; Section 14 added (accepted known limitations: booking-race 500/500 on isolated MySQL with no overbooking observed, refund concurrency MySQL runtime not fully verified, quota isolation partially MySQL-verified, rollback fault-injection not proven, demo clientScopeKey not auth, no browser E2E, simulated COA metrics only).

### Added
- `documentation/07-reports/RAILCORE_PHASE_G_READINESS_AND_IMPLEMENTATION_PLAN.md` (requirements audit + Phase G implementation/deployment plan; planning only, no deployment executed).

### Notes
- Preserved all Phase A-F functionality. No Ubuntu deployment. No production config/credential changes. No Phase G execution started.
