# Development Roadmap

## Guiding rule
Foundation before implementation. Do not start full frontend/backend coding until Phase 0 design is reviewed.

## Phase 0 — Workspace & Design Foundation (this phase)
- Inspect workspace; preserve existing files.
- Create `RAILCORE-COA-PROJECT` structure.
- Write planning, architecture, UI/UX, module, testing, and PM docs.
- Define REST API contract (draft) and data models (conceptual).
- **Exit criteria:** structure + docs complete; no conflicts; review-ready.

## Phase 1 — Client Frontend Prototype (after review)
- Scaffold React+TS+Vite+Tailwind in `client-frontend/`.
- Implement design tokens, layout shell, navigation, shared components.
- Build pages with mock/static states (clearly labeled "simulated / no backend").
- Responsive + accessibility pass. No fake "real" results.
- **Exit:** navigable client UI matching spec.

## Phase 2 — Server Dashboard Prototype (after review)
- Scaffold React+TS+Vite+Tailwind in `server-dashboard/`.
- Implement dark control-centre design system and layout.
- Build monitoring/simulator config pages with placeholder states.
- **Exit:** navigable dashboard UI matching spec.

## Phase 3 — Backend Foundation (Ubuntu Server)
- Scaffold Spring Boot (Java 21, Maven) in `backend/`.
- Define API contracts, DTOs, validation, error model.
- Health/config endpoints; CORS for local frontends.
- **Exit:** backend runs locally; API skeleton verified with Postman.

## Phase 4 — Simulation Engine Core
- Implement workload generator.
- Implement memory hierarchy (L1/L2/main), mapping, replacement, write policies.
- Implement metrics collection (hits/misses/AMAT etc.).
- Unit tests per module.

## Phase 5 — Advanced COA Modules
- Virtual memory + TLB + page replacement.
- IEEE 754 fare/refund arithmetic module.
- Programmed I/O, interrupt-driven I/O, DMA (burst/cycle-stealing) models.
- Parallel/concurrent request handling.

## Phase 6 — Integration
- Connect frontends to backend REST APIs.
- Real simulation runs triggered from UI; real computed metrics displayed (labeled as simulated metrics).
- Server dashboard monitoring endpoints.

## Phase 7 — Evaluation, Testing & Reporting
- Run comparison experiments (mapping/replacement/write/VM/IO/DMA).
- Collect graphs/tables; export reports.
- CircuitVerse/CPUlator demos; optional Tinkercad.
- Final documentation and viva prep.

## Dependencies / order notes
- API contract drafted in Phase 0 -> guides Phase 1-3.
- Simulation core (Phase 4) before advanced modules (Phase 5).
- Integration (Phase 6) after stable APIs.
- No Ubuntu/server software changes until explicitly planned and approved.
