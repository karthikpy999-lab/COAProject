# RAILCORE Phase G-04 Deployment Preparation & Correction Report

**Date:** 2026-12-10  
**Phase:** G-04 (Deployment preparation/correction only)  
**Status:** PREPARATION COMPLETED IN WORKSPACE — **NOT DEPLOYED**  
**Project root:** `C:\Users\HP\RAILCORE-COA-PROJECT`  
**Ubuntu target (user-provided):** `coa-server` / last known IP `10.24.215.60` (DHCP may change), Ubuntu Server, Java 21, MySQL 8.4, Nginx installed/active

## Strict compliance statement
- No SSH to Ubuntu. No deployment performed. No Ubuntu system changes.
- No MySQL changes/migrations executed. No destructive SQL generated.
- No UFW enabled/changed.
- No existing JAR rebuilt/replaced. No source/business-logic changes.
- No Phase F business logic or accepted limitations changed.
- No DB schema/migration files changed.
- No credentials exposed (only placeholders/examples documented).

## 1) Files inspected
**Deployment/config/docs (inspected):**
- `backend/deploy/railcore-backend.service`
- `backend/deploy/nginx-railcore.conf`
- `backend/docs/UBUNTU_DEPLOYMENT_GUIDE.md`
- `backend/docs/ENVIRONMENT_VARIABLES.md`
- `backend/.env.example`
- `backend/pom.xml`
- `backend/src/main/resources/application.yml`
- `backend/src/main/resources/application-dev.yml`
- `backend/src/main/resources/application-prod.yml`
- `backend/src/main/java/com/railcore/coa/config/WebConfig.java` (CORS)
- `backend/src/main/java/com/railcore/coa/RailcoreCoaApplication.java` (main class)
- `backend/README.md`
- `backend/database/01_create_database.sql`
- `backend/database/02_schema.sql`
- `backend/database/03_seed_dev.sql`
- `backend/database/04_phase_f_passenger_simulation.sql`
- `backend/src/main/java/com/railcore/coa/entity/*` (table mapping comparison)
- `backend/src/main/java/com/railcore/coa/repository/*`

**Frontend CORS/origin evidence (inspected):**
- `client-frontend/vite.config.ts` (no port override)
- `client-frontend/package.json` (Vite dev/build/preview scripts)
- `client-frontend/.env.example` (`VITE_API_BASE_URL=http://localhost:8080`)
- `client-frontend/src/services/api.ts` (uses `VITE_API_BASE_URL`, default `http://localhost:8080`)
- `server-dashboard/README.md` only; no runnable dashboard frontend config/code found.

**Artifact evidence (inspected, not rebuilt):**
- `backend/target/railcore-coa-backend-0.1.0-SNAPSHOT.jar` (size + SHA256)
- `backend/target/railcore-coa-backend-0.1.0-SNAPSHOT.jar.original`
- JAR manifest (`Build-Jdk-Spec: 21`, `Start-Class: com.railcore.coa.RailcoreCoaApplication`)

## 2) Files changed
- `backend/deploy/railcore-backend.service` (corrected/hardened template + comments)
- `backend/deploy/nginx-railcore.conf` (LAN-compatible, no DNS assumption)
- `backend/.env.example` (deployment-safe placeholders/comments; no secrets)
- `backend/docs/ENVIRONMENT_VARIABLES.md` (clarified CORS/origin evidence and prod env requirements)
- `backend/docs/UBUNTU_DEPLOYMENT_GUIDE.md` (rewritten with exact beginner-friendly deploy/rollback procedure)
- `project-management/TASK_TRACKER.md` (G-02/G-04/G-06 status notes updated; no deployment claimed)
- `documentation/07-reports/RAILCORE_PHASE_G04_DEPLOYMENT_PREPARATION_REPORT.md` (this report)

## 3) Backup location (created before edits)
`C:\Users\HP\RAILCORE-COA-PROJECT\backend\.backups\phase_g04_prep_20261210_104828\`

Contents:
- `railcore-backend.service.bak`
- `nginx-railcore.conf.bak`
- `UBUNTU_DEPLOYMENT_GUIDE.md.bak`
- `ENVIRONMENT_VARIABLES.md.bak`

## 4) Exact changes made

### 4.1 `backend/deploy/railcore-backend.service`
- Kept stable deployed jar name: `/opt/railcore-coa/backend/railcore-coa-backend.jar` (matches guide/install step).
- Added explicit comments: service account/group **must be created** on Ubuntu; do not run as root; env file is server-only.
- Changed `After=` to `network-online.target mysql.service` and added `Wants=network-online.target`.
- Added `UMask=0027`.
- Added safe hardening: `NoNewPrivileges=true`, `PrivateTmp=true`.
- Kept Java 21-compatible command (`/usr/bin/java -jar ...`) and documented runtime verification in guide.
- Preserved restart policy (`Restart=on-failure`, `RestartSec=10`, `SuccessExitStatus=143`).

### 4.2 `backend/deploy/nginx-railcore.conf`
- Removed DNS assumption (`railcore-backend.local`) and replaced with LAN-compatible `server_name _;` + `listen 80 default_server;`.
- Preserved reverse proxy to backend only: `proxy_pass http://127.0.0.1:8080`.
- Preserved forwarding headers (`Host`, `X-Real-IP`, `X-Forwarded-For`, `X-Forwarded-Proto`).
- Added conservative timeouts (`proxy_connect_timeout 10s`, `proxy_send_timeout 60s`, `proxy_read_timeout 60s`).
- No MySQL exposure (no DB port/listener/proxy).

### 4.3 `backend/.env.example` and env docs
- Kept env-var-only secret handling; no real secrets.
- Clarified server-only env file usage (`/etc/railcore-coa/backend.env`), `SPRING_PROFILES_ACTIVE=prod` for Ubuntu, and CORS exact-origin requirement.
- Documented CORS evidence from actual frontend config (no invented origins).

### 4.4 `backend/docs/UBUNTU_DEPLOYMENT_GUIDE.md`
- Replaced with exact beginner-friendly Windows PowerShell / Ubuntu terminal steps for: account creation, directories, transfer, SHA256 verification, env file creation/permissions, service install/start, Nginx config/test/reload, health checks, logs, rollback.
- Added DB migration safety/verification-only SQL and explicit "do not deploy / not executed" status.
- Documented JAR naming strategy and checksum.

## 5) JAR checksum status (preserved)
- Existing JAR (not rebuilt/replaced): `backend\target\railcore-coa-backend-0.1.0-SNAPSHOT.jar`
- SHA256 (verified): `6FFFA1795C8F663752ADB215000D5273335DAA164FA7A8E08E6F57F2601DFAAC`
- Size observed during prep: 57,276,204 bytes
- Manifest evidence: `Build-Jdk-Spec: 21`, `Main-Class: org.springframework.boot.loader.launch.JarLauncher`, `Start-Class: com.railcore.coa.RailcoreCoaApplication`
- Action taken: **none** to JAR. Deployment guide uses copy/rename to stable name `railcore-coa-backend.jar` on Ubuntu **after checksum verification**.

## 6) CORS origin requirements (evidence-based; no invented origins)
**Backend CORS implementation:** `WebConfig.java` reads `app.cors.allowed-origins` and applies it to `/api/**` via `allowedOrigins(...)` (comma-separated). No wildcard used.

**Actual frontend config evidence:**
- `client-frontend/vite.config.ts`: no host/port override (Vite default dev server port **5173**).
- `client-frontend/package.json`: scripts `dev:vite`, `build: tsc -b && vite build`, `preview: vite preview` (Vite defaults apply unless overridden by CLI).
- `client-frontend/.env.example`: `VITE_API_BASE_URL=http://localhost:8080`.
- `client-frontend/src/services/api.ts`: uses `VITE_API_BASE_URL` or defaults to `http://localhost:8080`.

**Server dashboard:** `server-dashboard/` contains only `README.md` (no runnable frontend config/code). No verifiable origin.

**Required for deployment (must be confirmed before enabling clients):**
- Set `APP_CORS_ALLOWED_ORIGINS` in `/etc/railcore-coa/backend.env` to the exact origin(s) where frontend is actually served.
- Allowed origins must include scheme + host + port (when non-default) for every real frontend origin.
- Do **not** use `*`. Do **not** guess ports/hosts.
- LAN examples are placeholders only; real values depend on where frontend runs (Windows client Vite dev server, preview, or static hosting).

## 7) Database migration status (inspected; Ubuntu not touched)

### Migration files inspected
- `backend/database/01_create_database.sql` — `CREATE DATABASE IF NOT EXISTS railcore_coa` (idempotent).
- `backend/database/02_schema.sql` — creates 8 tables/indexes with `IF NOT EXISTS` (simulation core). No DROP/TRUNCATE.
- `backend/database/03_seed_dev.sql` — inserts 3 dev simulation_config rows with `ON DUPLICATE KEY UPDATE` (dev seed). No DROP/TRUNCATE.
- `backend/database/04_phase_f_passenger_simulation.sql` — creates 3 Phase F tables with `IF NOT EXISTS` + `INSERT IGNORE` 8 demo train rows. No DROP/TRUNCATE.

### Entity/repository comparison (code alignment)
Entities/repositories exist for all 11 tables implied by migrations:
- `simulation_config`, `simulation_run`, `cache_simulation_result`, `vm_simulation_result`, `ieee754_result`, `io_simulation_result`, `concurrency_simulation_result`, `api_request_log` (02)
- `simulated_train_service`, `simulated_booking`, `simulated_refund` (04)

### Ubuntu application status (user-reported; NOT VERIFIED remotely)
- User stated Ubuntu MySQL DB has 11 tables including the 3 Phase F passenger simulation tables.
- This is consistent with migrations `02` and `04` already applied. `01` may already have been applied. `03` is dev seed (unknown/not required).

### Safety / rerun notes
- No destructive SQL statements found in migrations.
- `01/02/04` are additive/idempotent by structure (`IF NOT EXISTS`, `INSERT IGNORE`). Still, do not rerun blindly on production-like Ubuntu without review/backup.
- `03` is rerunnable but will update existing seed rows (`ON DUPLICATE KEY UPDATE`) and is dev-oriented.
- Before backend start on Ubuntu: verify DB exists, 11 tables exist, and required Phase F seed table has expected demo rows (read-only checks in deployment guide).

## 8) Remaining blockers (must be resolved before actual deployment)
1. **Ubuntu-side execution not performed (by design):** service user/group, directories, env file, JAR copy, systemd install, Nginx enable/reload, and health checks still pending on Ubuntu.
2. **Real server env values not set (server-only):** `/etc/railcore-coa/backend.env` must be created on Ubuntu with real DB credentials and confirmed CORS origins. No secrets in repo.
3. **CORS origins not finally confirmed:** actual frontend hosting origin(s) for the 3 Windows clients/LAN are not confirmed in repo evidence (client default dev is 5173; server-dashboard has no runnable frontend). Must confirm exact origins before deploy.
4. **Ubuntu MySQL state not directly verified by this agent:** table/migration state is user-reported; run read-only verification on Ubuntu before start.
5. **DHCP IP variability:** target IP may change (`10.24.215.60` last known). Use current IP/hostname at deploy time; Nginx config is IP-agnostic (`server_name _`).
6. **Server-dashboard implementation gap (Phase G-08):** not a G-04 package blocker, but dashboard has no runnable frontend.

## 9) Exact Ubuntu deployment procedure (prepared; do not execute without review)
See `backend/docs/UBUNTU_DEPLOYMENT_GUIDE.md` for full commands (Windows PowerShell vs Ubuntu terminal labeled).

Summary:
1. Windows: verify JAR SHA256.
2. Windows: `scp` versioned JAR + service + nginx config to `/tmp` on Ubuntu.
3. Ubuntu: create `railcore` system user/group and `/opt/railcore-coa/backend`, `/etc/railcore-coa`.
4. Ubuntu: verify JAR SHA256, backup existing JAR as `.prev`, install as `/opt/railcore-coa/backend/railcore-coa-backend.jar`.
5. Ubuntu: create `/etc/railcore-coa/backend.env` from `.env.example` values (real secrets only on server), `chmod 640`.
6. Ubuntu: read-only DB verification (`SHOW TABLES`, expected 11 tables) — no migration execution.
7. Ubuntu: install service, `daemon-reload`, `enable --now`, `status`.
8. Ubuntu: install nginx config, `nginx -t`, reload.
9. Ubuntu: health checks (`/api/v1/health` direct + via Nginx) and `journalctl` logs.

## 10) Rollback procedure
- Stop service, restore `/opt/railcore-coa/backend/railcore-coa-backend.jar.prev` to stable jar name, start service, verify health.
- If env/service/nginx config issue: restore previous files from backups, `systemctl daemon-reload` / `nginx -t` / reload.
- No destructive DB rollback/reset. If DB issue suspected, stop and take backup before any corrective action.

## 11) Requirement verdicts

| Requirement | Verdict | Evidence / notes |
|---|---|---|
| Backup created before editing deployment files | **PASS** | `backend/.backups/phase_g04_prep_20261210_104828/` contains backups of service, nginx, deployment guide, env docs. |
| No existing functionality modified | **PASS** | Only deployment templates/docs/task tracker/report changed; no Java business logic, no frontend logic, no migrations changed. |
| No Phase F business logic / accepted limitations changed | **PASS** | No changes to `PassengerSimulationService` or Phase F controllers/entities/logic. |
| No DB schema or migrations changed | **PASS** | `backend/database/01-04` unchanged; no SQL executed. |
| No credentials exposed | **PASS** | Placeholders only (`CHANGE_ME_ON_SERVER`); no real secrets added; no secret files read/printed. |
| systemd service audited/corrected | **PASS (template corrected; Ubuntu verification pending)** | `backend/deploy/railcore-backend.service` corrected with account note, env file path, stable jar path, Java command, restart/deps/hardening. Ubuntu account/runtime not created/verified (no SSH). |
| JAR filename mismatch corrected consistently | **PASS (strategy documented; no rebuild)** | Stable server name `railcore-coa-backend.jar` used in service/guide; versioned source artifact preserved; copy/rename+SHA256 verification documented. |
| Nginx config corrected (LAN-compatible, no DNS assumption, proxy headers/timeouts, no MySQL exposure) | **PASS** | `backend/deploy/nginx-railcore.conf` uses `server_name _`, proxies to `127.0.0.1:8080`, headers+timeouts set; no MySQL exposure. |
| CORS configuration identified and env-driven | **PASS (evidence-based) / NOT VERIFIED (final deployed origins)** | CORS uses `APP_CORS_ALLOWED_ORIGINS` via `WebConfig`; frontend defaults/evidence documented; actual deployed LAN origins must be confirmed before deploy. No wildcard. |
| DB/migration safety documented | **PASS** | Migrations inspected; additive/idempotent notes recorded; no destructive SQL; Ubuntu DB reported 11 tables but not remotely verified. |
| Deployment + rollback documentation prepared | **PASS** | `backend/docs/UBUNTU_DEPLOYMENT_GUIDE.md` includes exact stepwise procedure and rollback, labeled by shell type. |
| Ubuntu deployment executed/verified | **NOT VERIFIED / NOT PERFORMED** | Explicitly not performed (restricted). |
| G-04 ready for deployment | **NOT READY FOR DEPLOYMENT EXECUTION** (repo prep blockers resolved; operational confirmations pending) | Blockers remain: confirm real CORS origins, create server env/user/dirs on Ubuntu, verify Ubuntu DB state/readiness, perform transfer/install/health checks on approved window. |

## 12) Final acceptance-condition assessment
**G-04 is NOT marked READY FOR DEPLOYMENT EXECUTION yet.**  
Repo-side deployment-package blockers identified in the prior audit were corrected (service template, Nginx LAN config, JAR naming consistency, env/CORS documentation, deployment/rollback guide). Remaining items are deployment-time/operational confirmations on Ubuntu (real CORS origins, server-only env secrets, account/dirs, DB read-only verification, actual install/start/health check) which were not performed by instruction.

**No deployment was performed.** Review this report, then run the documented Ubuntu steps in an approved deployment window.
