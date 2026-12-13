# RAILCORE Phase G Readiness and Implementation Plan

**Date:** 2026-12-10  
**Status:** PLANNING ONLY - no deployment executed, no production config changed, no credentials exposed  
**Project:** `C:\Users\HP\RAILCORE-COA-PROJECT`  
**Decision:** Phase F closed with documented limitations; proceed to Phase G planning/readiness assessment only.

## 1. Executive summary

RAILCORE has completed Phase A-F implementation at the application level (backend simulation engines + REST APIs + client frontend workflows + Phase F simulated passenger operations). Core automated checks are green (backend `mvn test` 66/0/0/0, `mvn -DskipTests clean package` PASS on retry, frontend `npm run build` PASS). Phase F was formally closed with accepted known limitations (see Section 3).

**Phase G is not started.** Remaining work is primarily deployment, hardening, operational integration, server-dashboard implementation, 3-client LAN validation, security/documentation, and final academic evidence. This document defines the full Phase G scope, dependencies, risks, verification criteria, and estimated effort. No Ubuntu deployment or production configuration changes were performed.

## 2. Approved decisions / constraints (must hold during Phase G)

- Retain current Phase F implementation; no further Phase F concurrency hardening (no MySQL named locks, no quota inventory pool redesign, no additional concurrency mechanisms).
- No database schema changes for the closed Phase F limitations.
- No modification to existing Phase F booking/refund logic in this planning/closure task.
- Preserve all Phase A-F functionality.
- Do not deploy to Ubuntu until user approves execution.
- Do not modify production configuration or expose credentials.
- Do not omit any original project requirement.
- Physical 3 client laptops are real clients (not simulated cores). Simulated COA metrics must remain clearly labeled as simulated.

## 3. Phase F closure status (recorded)

### 3.1 Packaging verification
- Initial audit run: `mvn -DskipTests clean package` **FAILED** (file lock on `target\classes`).
- Retry (read-only repair, no source/DB changes): **PASS** (`BUILD SUCCESS`, exit code 0). Recorded in `documentation/07-reports/RAILCORE_PHASE_F_FINAL_VERIFICATION_REPORT.md` Section 12.

### 3.2 Accepted known limitations (academic simulation)
| Area | Accepted limitation | Evidence |
|---|---|---|
| Booking concurrency (MySQL runtime) | Two simultaneous last-seat booking requests on isolated MySQL test returned HTTP 500/500 instead of expected 201/409; DB remained at 19 CONFIRMED (no overbooking observed). Root cause not confirmed (stack trace missing). | `RAILCORE_PHASE_F_MYSQL_VERIFICATION_REPORT.md`, `RAILCORE_PHASE_F_MYSQL_CONCURRENCY_ROOT_CAUSE_REPORT.md` |
| Refund concurrency (MySQL runtime) | Concurrent refund MySQL run not executed after booking-race failure/process instability. H2 idempotency test passes; DB unique `booking_id` constraint exists. | Phase F verification/concurrency reports |
| Quota isolation (MySQL end-to-end) | TATKAL availability probe remained independent; full TATKAL booking + GENERAL-count-unchanged SQL proof not completed. H2 quota-isolation test passes; code counts by quota. | MySQL verification report |
| Mid-transaction rollback | No fault-injection proof for booking/refund mid-transaction DB failure on MySQL. Transaction boundaries exist in code. | Verification report |
| Client scope identity | `clientScopeKey` is browser-generated demo scope, not authentication/authorization. | Code/UI/report |
| Browser E2E | No Playwright/Cypress automated browser E2E; API/build/manual evidence used. | Test plan/report |
| Real hardware metrics | COA outputs are modelled/simulated metrics; no real hardware counter measurement. | Meta/API/report |

**Closure statement:** Phase F is closed for implementation with documented limitations accepted for academic simulation.

## 4. Original requirements audit (no omissions)

Status legend: **Done** = implemented/verified in current workspace evidence; **Partial** = implemented but deployment/demo/evidence incomplete; **Missing** = not implemented; **Planned/Doc only** = documented but no runtime artifact.

| # | Original requirement | Current status | Evidence | Remaining Phase G work |
|---|---|---|---|---|
| R1 | 3 separate components: client-frontend, server-dashboard, backend | Partial | `client-frontend/` app exists; `backend/` exists; `server-dashboard/` contains README only (no scaffold/app). | Implement server-dashboard app (G-08), deploy/integrate all three components. |
| R2 | Client frontend on Windows (separate app, distinct UX) | Partial | React+TS+Vite app implemented (`client-frontend/src/*`), build PASS. | Package/run on 3 Windows clients; LAN config; smoke test. |
| R3 | Server dashboard on Windows (separate app, distinct dark control-centre UX) | Missing (runtime) | `server-dashboard/README.md` + UI spec/docs only. | Scaffold and implement dashboard UI, charts, controls, monitoring views (G-08). |
| R4 | Backend Java 21 + Spring Boot + Maven on Ubuntu Server | Partial | Java 21/Spring Boot/Maven backend implemented; local Windows runs/tests pass. Ubuntu deployment not done. | Ubuntu provisioning, service deployment, env config, validation (G-02..G-06). |
| R5 | REST API communication for integration | Partial (local) | Controllers exist for health/meta/config/simulations/metrics/client APIs; client uses REST. | Nginx/reverse proxy/CORS/LAN endpoints; deployed integration tests. |
| R6 | All railway operations labeled as simulated operations | Done (UI/API/docs) | UI disclaimers, API `simulated` flags/messages, docs. | Re-verify in deployed demo and final report. |
| R7 | Mandatory module 1: Synthetic workload generation | Partial | Concurrency/workload-profile simulation support exists (`ConcurrencyRunRequest`/engine/tests); dashboard workload controls not built. | Expose/operate via dashboard; demo scripted workload scenarios. |
| R8 | Module 2: L1/L2 cache + main memory model | Done (engine/API) | Cache engine + execution endpoint + tests + metrics persistence. | Deployed demo + report evidence/graphs. |
| R9 | Module 3: Mapping techniques (direct/set/full) | Done | Engine supports mapping types; tests pass. | Demo comparisons. |
| R10 | Module 4: Replacement policies (LRU/FIFO/Random) | Done | Implemented/tested. | Demo comparisons. |
| R11 | Module 5: Write policies (write-through/write-back) | Done | Implemented/tested. | Demo comparisons. |
| R12 | Module 6: Virtual memory/page tables/TLB | Done | VM/TLB engine + endpoint + tests. | Demo/report evidence. |
| R13 | Module 7: Page replacement FIFO/LRU | Done | Implemented/tested. | Demo comparisons. |
| R14 | Module 8: IEEE 754 single-precision fare/refund | Done | IEEE754 engine + endpoint + tests. | Demo/report evidence (representation/rounding). |
| R15 | Module 9: Programmed I/O and interrupt-driven I/O | Done | I/O engine supports modes; tests. | Demo comparisons. |
| R16 | Module 10: DMA burst and cycle-stealing | Done | I/O/DMA engine supports modes; tests. | Demo comparisons. |
| R17 | Module 11: Parallel processing / concurrent requests | Partial | Concurrency simulation engine exists; real 3-client concurrent request demo on LAN not performed. | 3-Windows-client integration/load demo (G-07/G-09). |
| R18 | Module 12: Performance evaluation and graphs | Partial | Metrics APIs and result persistence exist; server-dashboard graphs not implemented. | Dashboard charts/reports; final graphs in report (G-08/G-11). |
| R19 | Module 13: Exception handling and invalid configurations | Done | Global validation/exception handling; invalid-input tests pass. | Include negative-case demo evidence. |
| R20 | MySQL only if persistence required | Done/Partial | MySQL schema/scripts used; local MySQL verified. Ubuntu MySQL hardening not done. | Secure Ubuntu MySQL setup (G-04). |
| R21 | Physical 3 laptops are real clients, not simulated cores | Partial (doc) | Documented in architecture/report. Actual 3-laptop LAN test not run. | Execute 3-client LAN test and capture evidence (G-07/G-09). |
| R22 | CircuitVerse demonstration | Planned/Doc only | Mentioned in requirements/docs; no artifact/link evidence recorded. | Prepare circuit/demo artifact and include in report (G-11). |
| R23 | CPUlator demonstration | Planned/Doc only | Mentioned in docs; no artifact evidence recorded. | Prepare demo steps/artifact and include in report (G-11). |
| R24 | Tinkercad (optional) | Planned/Doc only | Optional. | Include only if created; otherwise mark N/A. |
| R25 | Accessibility and reduced-motion support | Partial | Client has some reduced-motion handling; dashboard not implemented; full audit not recorded. | Accessibility pass for client+dashboard; evidence checklist (G-08/G-09/G-11). |
| R26 | Testing strategy (unit/integration/manual/COA correctness/demo) | Partial | JUnit/service tests pass; no browser E2E; no deployed integration; no CircuitVerse/CPUlator evidence. | Execute Phase G test plan (G-09/G-11). |
| R27 | Final academic report/demonstration evidence | Missing | Phase reports exist; final academic report/demo pack not complete. | Produce final report and evidence bundle (G-11). |

## 5. Remaining Phase G tasks (detailed)

| ID | Task | Description | Depends on | Exit criteria |
|---|---|---|---|---|
| G-01 | Readiness/implementation plan | This document. | Phase F closure | Plan approved by user. |
| G-02 | Backend deployment preparation | Freeze deployable artifact; define prod env vars (`DB_URL`,`DB_USERNAME`,`DB_PASSWORD`,`SERVER_PORT`,`APP_CORS_ALLOWED_ORIGINS` etc.); create runbook; confirm `mvn test` and package; prepare release notes; no secrets in repo. | G-01 | Reproducible build + runbook + env template (no secrets). |
| G-03 | Ubuntu Server configuration | Install/verify Java 21, MySQL, Nginx, firewall (UFW), service user, directories, time sync; apply OS updates policy; document commands. | G-02 approval | Server baseline checklist complete. |
| G-04 | MySQL security + DB config | Create dedicated DB/user with least privilege; strong password stored outside repo; apply schema/migrations (`01/02/04` as applicable) safely; verify backups/restore procedure; bind/local access rules. | G-03 | DB reachable by app user only; schema verified; no destructive ops. |
| G-05 | Java backend deployment | Copy jar/config; create systemd service; env-file outside repo; logs/journal; health check on boot; restart policy. | G-04 | `systemctl status` active; `/api/v1/health` returns UP on server. |
| G-06 | Nginx reverse proxy | Configure server_name, proxy_pass, timeouts, body size, headers; optional TLS (if cert available); CORS/origin alignment; firewall ports 80/443. | G-05 | Public/LAN endpoint proxies backend; health and APIs reachable. |
| G-07 | Windows client connectivity over LAN | Configure client frontend API base URL for LAN server; build/distribute; verify 3 laptops can reach backend; capture IP/config evidence. | G-06 | 3 Windows clients can load app and call API successfully. |
| G-08 | Server dashboard & monitoring | Scaffold React/Vite TS dashboard; implement required sections (overview, clients, requests, workload control, cache/VM/IEEE754/IO-DMA/parallel, performance graphs, reports, settings); connect to backend APIs/metrics; label simulated vs real metrics. | G-05 (API stable), G-02 | Dashboard builds and displays live backend data/controls. |
| G-09 | Integration/testing across 3 Windows clients | Execute end-to-end scenarios: health, config, all 5 simulations, passenger flow, concurrent requests from 3 clients, invalid config handling; capture logs/screenshots/metrics. | G-06,G-07,G-08 | Test matrix PASS with evidence. |
| G-10 | Security checks & deployment docs | Secret scan, CORS review, DB privileges, open ports, systemd hardening, backup/restore, error exposure review, dependency notes; produce deployment/security runbooks. | G-05,G-06,G-09 | Security checklist signed off; docs complete. |
| G-11 | Final academic report & demonstration evidence | Compile report: objectives, architecture, module demos (all 13), metrics/graphs, 3-client LAN demo, CircuitVerse/CPUlator (and Tinkercad if used), limitations (incl. Phase F accepted), simulated vs real measurements. | G-09,G-10 | Final report/evidence bundle ready for submission/demo. |

## 6. Detailed Phase G implementation plan

### 6.1 Backend deployment preparation (G-02)
- **Inputs:** current `backend/` source, passing tests, existing JAR build process.
- **Actions:**
  1. Confirm clean reproducible build: `mvn test` and `mvn -DskipTests clean package`.
  2. Create production env template (names only, no secrets): `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `SERVER_PORT`, `APP_CORS_ALLOWED_ORIGINS`, `SPRING_PROFILES_ACTIVE=prod`.
  3. Verify `application-prod.yml`/logging settings; ensure no credentials defaults beyond safe local dev.
  4. Define artifact name/checksum capture process.
  5. Prepare rollback: keep previous JAR and DB backup before deployment.
- **Do not do:** hardcode secrets, commit `.env` with real credentials, change app logic.

### 6.2 Ubuntu Server configuration (G-03)
- **Actions:**
  1. Create non-root deploy user and app directory (`/opt/railcore`).
  2. Install Java 21 runtime (matching project), MySQL 8, Nginx, curl, ufw.
  3. Configure UFW: allow SSH (admin IPs if possible), 80/443; deny direct public MySQL 3306.
  4. Set timezone (IST/UTC decision documented), enable NTP.
  5. Confirm disk/log space and journald limits.
- **Verification:** `java -version`, `mysql --version`, `nginx -v`, `ufw status`.

### 6.3 MySQL security and application database configuration (G-04)
- **Actions:**
  1. Create `railcore_coa` (or approved prod DB name) and dedicated least-privilege app user.
  2. Store credentials in root-only env file on server.
  3. Apply migrations in order with review: `01_create_database.sql` (or equivalent manual safe create), `02_schema.sql`, `04_phase_f_passenger_simulation.sql`; apply `03_seed_dev.sql` only if demo seed required and approved.
  4. Run pre/post table counts; no DROP/TRUNCATE/reset.
  5. Configure backup (`mysqldump`) and restore test in isolated temp DB.
- **Verification:** app user can CRUD required tables; cannot drop DB; health shows `databaseConnected:true`.

### 6.4 Java backend deployment (G-05)
- **Actions:**
  1. Copy JAR to `/opt/railcore/backend/`.
  2. Create systemd unit `railcore-backend.service` with `EnvironmentFile`, `User=railcore`, restart on failure.
  3. Start/enable service; inspect `journalctl -u railcore-backend`.
  4. Smoke test local server: `curl http://localhost:8080/api/v1/health`.
- **Verification:** service active after reboot (or restart test), health UP, no secrets in logs.

### 6.5 Nginx reverse proxy (G-06)
- **Actions:**
  1. Configure upstream to backend localhost port.
  2. Proxy `/api/` and `/actuator/health` as needed; set `X-Forwarded-*` headers.
  3. Configure CORS allowed origins for Windows client/dashboard URLs.
  4. Enable gzip (safe types) and request limits.
  5. Optional TLS if certificate available.
- **Verification:** LAN client reaches `http://<server>/api/v1/health`; CORS preflight passes.

### 6.6 Windows client connectivity over LAN (G-07)
- **Actions:**
  1. Set client `VITE_API_BASE_URL` to server LAN URL.
  2. Build client (`npm run build`) and distribute/run on 3 Windows laptops.
  3. Confirm network reachability (ping/TCP 80/443) and DNS/IP usage.
  4. Validate all F-01..F-07 flows from at least one client; basic flow from all 3.
- **Verification:** 3 clients can search/book/PNR/refund/history against deployed backend.

### 6.7 Server dashboard and monitoring (G-08)
- **Current gap:** `server-dashboard/` is README-only.
- **Actions:**
  1. Scaffold Vite React TS app (separate identity, dark control centre).
  2. Implement pages: Server Overview, Client Connections, Request Monitoring, Workload Control, Cache Simulator, VM Simulator, IEEE 754 Fee Processor, I/O & DMA Controller, Parallel Processing, Performance Analysis, Reports, Settings.
  3. Integrate existing APIs: `/api/v1/health`, `/api/v1/meta/config-options`, config CRUD, simulation run endpoints, run history/detail, metrics summary/module metrics.
  4. Add charts (Recharts) for hit ratios/AMAT/page faults/TLB/throughput/speedup/IO-DMA metrics.
  5. Add request/workload controls and clear simulated-metric labels.
  6. If real client-connection telemetry is required, add minimal backend observability endpoint(s) only with approval (separately scoped).
- **Verification:** dashboard build passes; manual scenario runs visible in UI.

### 6.8 Integration and testing across three Windows clients (G-09)
- **Test matrix:**
  1. Health/connectivity from all 3 clients.
  2. Run each COA simulation type (cache/VM/IEEE754/IO/concurrency) via dashboard/API.
  3. Passenger flow on clients (search->availability->booking->PNR->refund->history).
  4. Concurrent requests from 3 clients (load smoke) and observe metrics.
  5. Invalid config/input negative tests.
  6. Network interruption/retry behavior (basic).
- **Evidence:** screenshots, API responses, logs, run IDs, timestamps, test table.

### 6.9 Security checks and deployment documentation (G-10)
- **Checks:** secrets not in git; DB least privilege; no public DB port; firewall rules; CORS restricted; error messages non-sensitive; dependency audit notes; backup/restore; systemd restart policy.
- **Docs:** deployment runbook, rollback runbook, env template (no secrets), admin credentials handling policy (out-of-band), known limitations.

### 6.10 Final academic report and demonstration evidence (G-11)
- **Must include:** problem statement, architecture, all 13 COA modules, formulas/examples, screenshots/graphs, 3-client LAN demo, CircuitVerse/CPUlator evidence (Tinkercad if used), test results, Phase F accepted limitations, and explicit distinction between **real hardware observations** and **simulated COA metrics**.
- **Deliverables:** final report PDF/doc, demo checklist, evidence folder index.

## 7. Dependencies

| Dependency | Needed for | Notes |
|---|---|---|
| User approval to start Phase G execution | G-02+ | Planning only now. |
| Ubuntu server access (SSH/admin) | G-03-G-06 | No access used in this task. |
| Approved DB credentials handling method (env/secret file) | G-04,G-05 | Never commit secrets. |
| LAN IP/hostname + firewall access | G-06,G-07 | Needed for 3-client test. |
| 3 Windows client laptops available | G-07,G-09 | Physical clients. |
| Decision on dashboard scope/API telemetry gaps | G-08 | Client-connection monitoring may need new endpoint if not inferable. |
| CircuitVerse/CPUlator artifacts | G-11 | Required by brief; Tinkercad optional. |

## 8. Risks and mitigations

| Risk | Impact | Mitigation |
|---|---|---|
| Server-dashboard is not implemented | Major Phase G gap | Prioritize G-08 early; use existing APIs; minimal viable monitoring first. |
| Ubuntu environment differences (Java/MySQL/Nginx) | Deployment delays | Preflight checklist and scripted commands; verify versions. |
| Secret leakage in commands/docs | Security incident | Env vars/secret files only; never print passwords; scan docs before commit. |
| DB migration mistake on prod DB | Data loss | No DROP/TRUNCATE/reset; backup before apply; run filtered/approved SQL only. |
| CORS/LAN connectivity issues | Client integration blocked | Explicit origins config, firewall checks, health endpoint smoke from each client. |
| Phase F known concurrency limitation appears in demo | Confusing behavior | Disclose accepted limitation; avoid concurrent last-seat demo script unless fixed later with approval. |
| Insufficient evidence for academic submission | Grading/demo risk | Use G-11 evidence checklist mapped to all 13 modules and 3-client setup. |
| Port/file-lock/process conflicts | Operational confusion | Use systemd-managed process; document ports/PIDs/logs. |

## 9. Verification criteria (Phase G exit)

- [ ] Backend deployed on Ubuntu as managed service; health UP.
- [ ] MySQL secured, migrations applied safely, backup/restore verified.
- [ ] Nginx reverse proxy serves API over LAN; CORS correct.
- [ ] 3 Windows clients connect and complete core flows.
- [ ] All 5 simulation modules runnable via deployed API/dashboard.
- [ ] Invalid-config/error cases return clear non-500 validation/conflict responses.
- [ ] Server dashboard implemented and shows required monitoring/graphs.
- [ ] Performance graphs/report tables generated for demo scenarios.
- [ ] Security checklist passed; no secrets exposed.
- [ ] Final report includes all 13 COA modules, 3-client evidence, CircuitVerse/CPUlator, and simulated-vs-real measurement distinction.
- [ ] Known Phase F limitations documented in final report/demo notes.

## 10. Estimated effort (planning estimate)

| Workstream | Estimate | Confidence |
|---|---:|---|
| G-02 Backend deployment prep | 0.5-1 day | High |
| G-03 Ubuntu server config | 0.5-1 day | Medium |
| G-04 MySQL security + DB config | 0.5-1 day | Medium |
| G-05 Backend systemd deployment | 0.5 day | High |
| G-06 Nginx reverse proxy | 0.5-1 day | Medium |
| G-07 Windows 3-client LAN setup | 0.5-1 day | Medium |
| G-08 Server dashboard implementation | 3-5 days | Low-Medium (largest gap) |
| G-09 Integration/testing (3 clients) | 1-2 days | Medium |
| G-10 Security/docs | 0.5-1 day | High |
| G-11 Final report/demo evidence | 1-2 days | Medium |
| **Total** | **8.5-15.5 days** | Medium |

## 11. Deliverables for Phase G

- Deployment runbook (Ubuntu/Nginx/MySQL/systemd) - no secrets.
- Environment template (variable names only).
- Server dashboard application.
- Integration test matrix and evidence (3 Windows clients).
- Security checklist.
- Final academic report and demonstration evidence pack.
- Updated task tracker/changelog.

## 12. Explicit non-execution statement

This is a planning/readiness deliverable only. **No Ubuntu deployment was executed. No production configuration was modified. No credentials were exposed. No Phase F logic/schema was changed. Phase G execution has not started and awaits user review/approval.**
