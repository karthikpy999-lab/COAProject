# RAILCORE Phase G-04 Deployment Package Audit (Read-Only)

**Date:** 2026-12-10  
**Scope:** Read-only audit of backend deployment package/readiness (Phase G-04). No source changes, no rebuild/replacement, no Ubuntu connection/deploy, no DB changes, no credentials exposed.  
**Project root:** `C:\Users\HP\RAILCORE-COA-PROJECT`  
**Backend:** `C:\Users\HP\RAILCORE-COA-PROJECT\backend`  
**Ubuntu deployment target (given):** `[SERVER_USER]@[SERVER_IP]`

## Evidence collected (read-only)
- Inspected: `backend/pom.xml`, `backend/src/main/resources/application*.yml`, `backend/.env.example`, `backend/.gitignore`, `backend/deploy/*`, `backend/docs/*` (env/deployment docs), `backend/README.md`, `backend/target/*` metadata, `jar tf` contents, `MANIFEST.MF`, SHA256 hash, source package structure.
- Did not inspect any real `.env` secret file contents (none found). Did not print any secret values.

## Check-by-check verdicts

| # | Check | Verdict | Exact evidence |
|---|---|---|---|
| 1 | Latest Spring Boot backend source and Maven configuration verified | **PASS** | `backend/pom.xml`: Spring Boot parent `3.4.5`, group `com.railcore`, artifact `railcore-coa-backend`, version `0.1.0-SNAPSHOT`, Java property `21`, dependencies include web/data-jpa/validation/actuator/mysql-connector-j, test deps spring-boot-starter-test + H2, `spring-boot-maven-plugin` configured. Source present under `backend/src/main/java/com/railcore/coa` (94 Java files; packages: `config, controller, dto, entity, exception, metrics, repository, service, simulation`). Main class: `com.railcore.coa.RailcoreCoaApplication`. |
| 2 | Java 21 compatibility verified | **PASS** | `pom.xml` property `<java.version>21</java.version>`. JAR `META-INF/MANIFEST.MF`: `Build-Jdk-Spec: 21`, `Start-Class: com.railcore.coa.RailcoreCoaApplication`, `Spring-Boot-Version: 3.4.5`. Spring Boot 3.4.x line is Java 21-compatible (project uses 21). |
| 3 | Existing packaged JAR verified (exact path, size, SHA256) | **PASS** | Path: `C:\Users\HP\RAILCORE-COA-PROJECT\backend\target\railcore-coa-backend-0.1.0-SNAPSHOT.jar`. Size: `57,276,204` bytes (also observed as 57,275,366 bytes in earlier repair record; current filesystem listing shows 57,276,204 bytes at audit time). SHA256: `6FFFA1795C8F663752ADB215000D5273335DAA164FA7A8E08E6F57F2601DFAAC` (Get-FileHash). Companion original: `railcore-coa-backend-0.1.0-SNAPSHOT.jar.original` (166,166 bytes, 2026-12-10 00:47:47). JAR timestamp shown by filesystem: `1980-02-01 05:30:00 AM` (reproducible-style jar timestamp) but `.original` timestamp aligns with recent package. |
| 4 | All Phase A-F implementations included | **PASS (source + jar contents evidence)** | JAR contains `BOOT-INF/classes/com/railcore/coa/RailcoreCoaApplication.class`, `.../controller/PassengerClientController.class` (F), `.../service/PassengerSimulationService.class` (F), `.../service/SimulationExecutionService.class` (E), `.../simulation/cache/CacheSimulator.class` (D), `.../simulation/memory/VmSimulator.class` (D), `.../simulation/floatingpoint/Ieee754*.class` (D), `.../simulation/io/IoSimulator.class` (D), `.../simulation/concurrency/ConcurrencySimulator.class` (D), `.../exception/GlobalExceptionHandler.class` (C), and `BOOT-INF/classes/application.yml/.dev.yml/.prod.yml` (A config). Source also contains Phase B schema/migrations under `backend/database/` (`01_create_database.sql`, `02_schema.sql`, `03_seed_dev.sql`, `04_phase_f_passenger_simulation.sql`). Note: SQL migrations are deployment inputs (not inside JAR) and must be transferred/applied separately. |
| 5 | Application configuration and environment-variable requirements inspected | **PASS** | `application.yml`: uses env vars with defaults - `DB_URL` default `jdbc:mysql://localhost:3306/railcore_coa?...`, `DB_USERNAME` default `root`, `DB_PASSWORD` default empty, `SERVER_PORT` default `8080`, `APP_CORS_ALLOWED_ORIGINS` default `http://localhost:5173,http://localhost:3000`; profile default `dev`; `ddl-auto: validate`; actuator health/info exposed. `application-prod.yml`: show-sql off, INFO logging. `.env.example` and `backend/docs/ENVIRONMENT_VARIABLES.md` document same required vars: `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` (secret), optional `SERVER_PORT`, `APP_CORS_ALLOWED_ORIGINS`, `SPRING_PROFILES_ACTIVE`. |
| 6 | Ubuntu deployment templates verified (especially systemd service) | **PASS with mismatch risk** | `backend/deploy/railcore-backend.service`: `User=railcore`, `Group=railcore`, `WorkingDirectory=/opt/railcore-coa/backend`, `EnvironmentFile=/etc/railcore-coa/backend.env`, `ExecStart=/usr/bin/java -jar /opt/railcore-coa/backend/railcore-coa-backend.jar`, `Restart=on-failure`, `WantedBy=multi-user.target`. `backend/deploy/nginx-railcore.conf`: listens 80, `server_name railcore-backend.local`, proxies to `http://127.0.0.1:8080` with forwarded headers. `backend/docs/UBUNTU_DEPLOYMENT_GUIDE.md` present. **Mismatch:** service/guide expect jar named `railcore-coa-backend.jar`, actual artifact is `railcore-coa-backend-0.1.0-SNAPSHOT.jar` (manual rename/copy required). |
| 7 | Backend expects localhost MySQL and database `railcore_coa` (default) | **PASS** | Default `DB_URL` in `application.yml` and `.env.example`: `jdbc:mysql://localhost:3306/railcore_coa?createDatabaseIfNotExist=false&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC`. This is localhost + `railcore_coa` by default; can be overridden by env var `DB_URL` for deployment. |
| 8 | Missing deployment dependencies / configuration mismatches identified | **FAIL (issues found; see risks)** | Issues: (1) JAR name mismatch (`service/guide` use `railcore-coa-backend.jar` vs actual `railcore-coa-backend-0.1.0-SNAPSHOT.jar`). (2) No `/etc/railcore-coa/backend.env` template in `deploy/` (only `.env.example`). (3) Nginx `server_name railcore-backend.local` may not match target IP `[SERVER_IP]`/real hostname. (4) Default CORS allows only localhost origins (`5173/3000`) - will block LAN Windows clients/dashboard unless overridden via `APP_CORS_ALLOWED_ORIGINS`. (5) Default profile is `dev`; prod deployment should explicitly set `SPRING_PROFILES_ACTIVE=prod`. (6) `DB_PASSWORD` default empty / `.env.example` uses placeholder `change_me` and username `root` - must be replaced with real secure non-root app credentials on server (env only). (7) Systemd assumes user/group `railcore` and directories exist; guide does not show full user/dir creation. (8) SQL migration scripts are outside JAR and must be applied on server DB. (9) JAR filesystem timestamp appears as 1980-02-01 (reproducible-style) though recent package evidence exists; verify checksum before transfer. |
| 9 | Correct commands for transferring and running JAR on Ubuntu confirmed | **PASS (with noted naming alignment)** | Based on templates/docs (not executed): transfer artifact as `railcore-coa-backend.jar` (or copy/rename after transfer) to `/opt/railcore-coa/backend/`; place env file at `/etc/railcore-coa/backend.env` (root-readable). Example transfer: `scp backend/target/railcore-coa-backend-0.1.0-SNAPSHOT.jar [SERVER_USER]@[SERVER_IP]:/tmp/railcore-coa-backend.jar` then `sudo mv /tmp/railcore-coa-backend.jar /opt/railcore-coa/backend/railcore-coa-backend.jar`. Run via systemd: `sudo cp deploy/railcore-backend.service /etc/systemd/system/`, `sudo systemctl daemon-reload`, `sudo systemctl enable --now railcore-backend`, `sudo systemctl status railcore-backend`. Manual run (troubleshooting only): `java -jar /opt/railcore-coa/backend/railcore-coa-backend.jar` with env vars loaded. Verify: `curl http://127.0.0.1:8080/api/v1/health` locally on server, then via Nginx. **Do not deploy without resolving config mismatches/secrets.** |
| 10 | No credentials hardcoded or exposed | **PASS** | Scanned source/resources/deploy templates for password/secret/token/apiKey patterns. Findings: `application.yml` uses `${DB_PASSWORD:}` (empty default, env-driven) - no real secret; `.env.example` contains placeholder `DB_PASSWORD=change_me` and comment "no real secrets" - example only, not a real credential. No `.env`/secret file found in backend. `.gitignore` ignores `.env` and `.env.*` except `.env.example`. No hardcoded DB passwords/secrets found in Java source. **Note:** defaults (`root`, empty password, localhost) are insecure for production and must be overridden via server env file. |

## Identified risks (priority)
1. **High - CORS/origin mismatch for LAN deployment:** defaults allow only localhost origins; Windows clients/server-dashboard on LAN will fail CORS unless `APP_CORS_ALLOWED_ORIGINS` includes actual deployed origins.
2. **High - Env/secrets handling on server:** DB password must be set via `/etc/railcore-coa/backend.env` with strict permissions; no real credentials in repo. `.env.example` uses placeholder and root username.
3. **Medium - JAR naming mismatch:** service expects `railcore-coa-backend.jar` but built artifact is versioned; rename/copy step required.
4. **Medium - Nginx server_name mismatch:** `railcore-backend.local` may not match `[SERVER_IP]` or chosen hostname.
5. **Medium - DB migrations not packaged in JAR:** SQL files under `backend/database/` must be applied manually/safely on Ubuntu MySQL before/for deployment.
6. **Medium - Runtime prerequisites not proven on target:** Java 21/MySQL 8/Nginx/systemd user+dirs on Ubuntu not verified (no connection allowed).
7. **Low - Reproducible timestamp confusion:** JAR file timestamp shows 1980-02-01; checksum is the reliable identifier.

## Missing deployment dependencies / prerequisites (must be present on Ubuntu)
- Java 21 runtime (`java -version`).
- MySQL 8 running and reachable at configured `DB_URL`.
- Database/user created with least privilege; schema/migrations applied.
- Nginx installed/enabled.
- System user/group `railcore` and directories `/opt/railcore-coa/backend`, `/etc/railcore-coa`.
- `/etc/railcore-coa/backend.env` with real env values (not committed).
- Firewall rules for 80/443 (and SSH) as appropriate.

## Final deployment readiness verdict

**VERDICT: NOT READY FOR DEPLOYMENT (read-only audit).**

Reason: the packaged backend/JAR and Phase A-F code are present and configuration is env-driven (PASS), but deployment cannot be approved yet due to unresolved config mismatches (CORS/LAN origins, JAR naming/rename step, nginx server_name), missing server-side env/secrets/prerequisites, and unapplied/undeployed Ubuntu target verification. No code/build changes were made; no deployment performed.

## Recommended pre-deploy actions (no code change required unless chosen)
- Confirm rename/copy convention: `railcore-coa-backend-0.1.0-SNAPSHOT.jar` -> `/opt/railcore-coa/backend/railcore-coa-backend.jar`.
- Prepare server-only `/etc/railcore-coa/backend.env` from `.env.example` with real values (no secrets in repo).
- Set `SPRING_PROFILES_ACTIVE=prod` and production `APP_CORS_ALLOWED_ORIGINS` for actual client/dashboard origins.
- Adjust nginx `server_name` for IP/hostname used by 3 Windows clients.
- Apply SQL migrations safely to Ubuntu MySQL before first start.
- After user approval, deploy and verify health + smoke tests on Ubuntu.

