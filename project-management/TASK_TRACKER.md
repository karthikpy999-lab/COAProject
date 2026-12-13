# Task Tracker

## Phase 0 ï¿½?" Workspace & Design Foundation (active)
| ID | Task | Status | Notes |
|---|---|---|---|
| P0-01 | Inspect workspace; confirm no existing RAILCORE folder | Done | `C:\Users\HP` inspected; no `RAILCORE-COA-PROJECT` existed |
| P0-02 | Locate/read COA synopsis PDF | Partial | `COA_PBL.pdf` found in WhatsApp Docs (cloud-sync path) but could not be programmatically extracted (locked/IO error). Brief used as working source; reconcile with PDF required |
| P0-03 | Create required folder structure | Done | All required dirs created |
| P0-04 | Create root/project overview docs | Done | README + PROJECT_OVERVIEW |
| P0-05 | Write planning docs (requirements/roadmap/assumptions) | Done |  |
| P0-06 | Write system design docs | Done | Architecture, data flow/API draft, ADRs |
| P0-07 | Write UI/UX specs (client + dashboard + tokens) | Done | Distinct identities documented |
| P0-08 | Write frontend plans | Done |  |
| P0-09 | Write backend/simulation plans | Done | All 13 modules covered |
| P0-10 | Write testing/report/project-management docs | Done |  |
| P0-11 | Final verification & delivery summary | Done | See final response |
| P0.1-01 | Refine client color palette/typography/widgets/motion docs | Done | Replaced red with refined blue; updated 3 client design docs only; server dashboard unchanged |

## Phase 1 ï¿½?" Client Frontend Prototype (not started)
| ID | Task | Status |
|---|---|---|
| P1-01 | Review Phase 0 docs | Pending |
| P1-02 | Scaffold Vite React TS project | Pending |
| P1-03 | Implement design tokens/layout/components | Pending |
| P1-04 | Implement pages with labeled placeholder states | Pending |
| P1-05 | Accessibility/responsive pass | Pending |

## Phase 2 ï¿½?" Server Dashboard Prototype (not started)
| ID | Task | Status |
|---|---|---|
| P2-01 | Scaffold Vite React TS project | Pending |
| P2-02 | Implement dark control-centre system | Pending |
| P2-03 | Implement pages/panels | Pending |

## Phase 3+ (not started)
- Backend scaffold, simulation engine, advanced modules, integration, evaluation/reporting.

## Backend Implementation (approved phases only)
| ID | Task | Status | Notes |
|---|---|---|---|
| B-A | Phase A: Spring Boot + Maven foundation (Java 21, `com.railcore.coa`) | Done | Env-var config, Actuator, profiles, local build verified |
| B-B | Phase B: MySQL scripts + JPA entities/repositories | Done | Scripts executed locally; schema/tables verified |
| B-C | Phase C: REST foundation (health/meta/config/runs/metrics), validation, error handling | Done | Endpoints smoke-tested locally; JUnit/MockMvc tests pass |
| B-D | Phase D: Simulation engines + algorithm tests | Done (approved scope completed) | Cache/VM/IEEE754/IO/Concurrency engines + JUnit 5 tests; no Phase E/F endpoints |
| B-E | Phase E: Simulation execution/orchestration + persistence wiring | Done (closure verified) | Execution endpoints + persistence + history/metrics complete. Closure: 61/0/0/0 tests, clean package PASS, real local MySQL smoke for all 5 modules PASS (IDs 8-12), rollback/invalid-input tests added. Decisions: 400 validation does not persist runs; /metrics/FULL out of scope; cache/concurrency mappings preserved. No Phase F/G. |
| B-F | Phase F: Simulated passenger-operation endpoints (`/api/v1/client/*`) | Closed with documented limitations | F-01..F-07 implemented and retained. Maven package retry PASS. Accepted known limitations (no further hardening): MySQL booking-race behavior not fully proven (isolated test saw 500/500, no overbooking), concurrent refund MySQL runtime not fully verified, quota isolation partially MySQL-verified, mid-transaction rollback not fault-injection tested, demo clientScopeKey not auth, no browser E2E, simulated COA metrics only. No schema/logic changes. |



## Phase G ���?" Planning / Readiness (approved for planning only; no deployment executed)
| ID | Task | Status | Notes |
|---|---|---|---|
| G-01 | Phase G readiness & implementation plan | Done (planning doc) | See `documentation/07-reports/RAILCORE_PHASE_G_READINESS_AND_IMPLEMENTATION_PLAN.md` |
| G-02 | Backend deployment preparation (prod config, secrets handling, startup scripts, jar) | In progress (prep docs/templates corrected) | G-04 prep corrected service/nginx/env/docs; no prod secrets/config deployed; existing JAR not rebuilt |
| G-03 | Ubuntu Server setup (Java/MySQL/Nginx/firewall/users) | Pending | Requires approved Ubuntu access/window |
| G-04 | MySQL secure setup + app DB config / deployment-package prep | Prep done (NOT deployed) | Read-only audit + deployment-prep corrections completed locally (2026-12-10). See `documentation/07-reports/RAILCORE_PHASE_G04_DEPLOYMENT_PACKAGE_AUDIT.md` and `documentation/07-reports/RAILCORE_PHASE_G04_DEPLOYMENT_PREPARATION_REPORT.md`. Actual Ubuntu MySQL secure setup/app config still pending. |
| G-05 | Backend deployment as service on Ubuntu | Pending |  |
| G-06 | Nginx reverse proxy + CORS/origins hardening | Pending | Template corrected for LAN/no-DNS assumption; actual CORS origins must be confirmed before deploy |
| G-07 | Windows client connectivity over LAN (3 clients) | Pending (user reported local/LAN API connectivity progress; 3-client evidence still required) | User reported: frontend localhost:5174, CORS corrected, booking-history/search returned HTTP 200. Formal 3-client LAN evidence still pending. |
| G-08 | Server dashboard implementation & monitoring integration | Done locally + deployment-prepped (NOT deployed) | User-requested as "Phase G-07" dashboard. Real Vite/React/TS app in `server-dashboard/`. npm test PASS (2/2), build PASS, real backend API verification PASS against http://10.24.215.60 (all listed GETs + 5 POST simulation runs). Ubuntu deployment prep: base `/dashboard/`, same-origin prod API default, Nginx config prepared. Reports: `documentation/07-reports/RAILCORE_PHASE_G07_IMPLEMENTATION_REPORT.md`, `documentation/07-reports/RAILCORE_G07_UBUNTU_DEPLOYMENT_PREPARATION.md`. No deployment performed. |
| G-09 | End-to-end integration/testing across 3 Windows clients | Pending |  |
| G-10 | Security checks and deployment documentation | Pending |  |
| G-11 | Final academic report + demonstration evidence | Pending | Must distinguish simulated vs real hardware metrics |
