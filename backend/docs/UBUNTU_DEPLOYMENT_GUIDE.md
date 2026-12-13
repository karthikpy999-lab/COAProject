# Ubuntu Deployment Guide (Prepared, NOT executed)

> **Status:** Deployment preparation only. Do **NOT** claim deployment succeeded until executed on Ubuntu and verified.
> **Target (user-provided):** `coa-server` / last known IP `10.24.215.60` (DHCP may change), Ubuntu Server, Java 21, MySQL 8.4, Nginx installed/active.
> **Repo root (Windows):** `C:\Users\HP\RAILCORE-COA-PROJECT`

## 1) What is being deployed (verified, no rebuild)
- Existing backend artifact (DO NOT rebuild unless source changes require it):
  - Windows path: `backend\target\railcore-coa-backend-0.1.0-SNAPSHOT.jar`
  - Size (audit): 57,276,204 bytes
  - SHA256 (verified): `6FFFA1795C8F663752ADB215000D5273335DAA164FA7A8E08E6F57F2601DFAAC`
- Spring Boot: 3.4.5, Java 21 (manifest `Build-Jdk-Spec: 21`), JAR is executable.
- DB: MySQL localhost, database `railcore_coa` (default `DB_URL`). **No schema/migration changes in G-04.**

## 2) Naming/consistency rule (JAR mismatch fix)
- The built artifact name is versioned: `railcore-coa-backend-0.1.0-SNAPSHOT.jar`.
- The systemd service and server path use a **stable** name: `railcore-coa-backend.jar`.
- Deployment procedure copies the verified versioned JAR from Windows, verifies SHA256 on Ubuntu, then installs it as the stable name. This preserves checksum traceability (checksum is verified on the versioned file before/after transfer; rename/copy does not change content).

## 3) Linux service account / directories (REQUIRED)
Do **not** assume a `railcore` Linux account exists. Create it (or use an approved equivalent and update the service file consistently).

**Ubuntu Server terminal:**
```bash
# Create dedicated service group/user (no login shell)
sudo groupadd --system railcore 2>/dev/null || true
sudo id -u railcore >/dev/null 2>&1 || sudo useradd --system --no-create-home --shell /usr/sbin/nologin --gid railcore railcore

# Create application and config directories
sudo mkdir -p /opt/railcore-coa/backend
sudo mkdir -p /etc/railcore-coa

# Ownership/permissions (JAR readable/executable by service user; env file restricted)
sudo chown -R root:railcore /opt/railcore-coa/backend
sudo chmod 750 /opt/railcore-coa/backend
```

## 4) Transfer the approved JAR from Windows (no rebuild)
**Windows PowerShell (from repo root):**
```powershell
# Verify local JAR checksum before transfer
Get-FileHash .\backend\target\railcore-coa-backend-0.1.0-SNAPSHOT.jar -Algorithm SHA256 | Format-List

# Copy to Ubuntu (SCP). This does NOT deploy/start the service.
scp .\backend\target\railcore-coa-backend-0.1.0-SNAPSHOT.jar coaadmin@10.24.215.60:/tmp/railcore-coa-backend-0.1.0-SNAPSHOT.jar
```

**Ubuntu Server terminal:**
```bash
# Verify checksum on Ubuntu (must match exactly)
sha256sum /tmp/railcore-coa-backend-0.1.0-SNAPSHOT.jar
# Expected: 6FFFA1795C8F663752ADB215000D5273335DAA164FA7A8E08E6F57F2601DFAAC

# Install as stable name (atomic-ish replace) and keep a backup of previous version if present
if [ -f /opt/railcore-coa/backend/railcore-coa-backend.jar ]; then
  sudo cp -a /opt/railcore-coa/backend/railcore-coa-backend.jar /opt/railcore-coa/backend/railcore-coa-backend.jar.prev
fi
sudo install -o root -g railcore -m 0644 /tmp/railcore-coa-backend-0.1.0-SNAPSHOT.jar /opt/railcore-coa/backend/railcore-coa-backend.jar

# Verify installed file checksum
sha256sum /opt/railcore-coa/backend/railcore-coa-backend.jar
```

## 5) Create protected server environment file (NO real secrets in repo)
**Ubuntu Server terminal:**
```bash
sudo nano /etc/railcore-coa/backend.env
# Paste values based on backend/.env.example (set real DB password and real CORS origins)
sudo chown root:railcore /etc/railcore-coa/backend.env
sudo chmod 640 /etc/railcore-coa/backend.env
```

Required variables (see `backend/docs/ENVIRONMENT_VARIABLES.md`):
- `DB_URL` (default localhost `railcore_coa`)
- `DB_USERNAME` (dedicated least-privilege MySQL user; do NOT use root for app if avoidable)
- `DB_PASSWORD` (real secret, server-only)
- `SERVER_PORT=8080`
- `APP_CORS_ALLOWED_ORIGINS=` **exact** frontend origin(s), comma-separated, no wildcard
- `SPRING_PROFILES_ACTIVE=prod`

### CORS origins (actual config evidence; do not guess)
- Client frontend (`client-frontend/`): Vite config has no port override (Vite default dev port is 5173). `.env.example` uses `VITE_API_BASE_URL=http://localhost:8080`.
- `server-dashboard/` contains only `README.md` (no runnable frontend config found) — not a verified origin.
- Before deployment, confirm where the frontend will actually be served from (Windows client dev server / preview / static host). Set `APP_CORS_ALLOWED_ORIGINS` to those exact origins only.
- Example format only (replace with real origins): `APP_CORS_ALLOWED_ORIGINS=http://192.168.x.x:5173`

## 6) Database / migration safety (NO SQL executed by this guide)
**Do not run destructive SQL. Do not DROP/TRUNCATE/reset/recreate DB. Do not run migrations blindly on Ubuntu.**

Migration files (repo): `backend/database/01_create_database.sql`, `02_schema.sql`, `03_seed_dev.sql`, `04_phase_f_passenger_simulation.sql`.
- `01`: `CREATE DATABASE IF NOT EXISTS railcore_coa` (idempotent).
- `02`: creates 8 simulation tables + indexes (`IF NOT EXISTS`) - core Phase B schema.
- `03`: dev seed config rows (`ON DUPLICATE KEY UPDATE`) - **dev-oriented; not required for prod**; rerun is not destructive but updates seed rows.
- `04`: Phase F additive migration; creates 3 tables (`IF NOT EXISTS`) + `INSERT IGNORE` seed train rows - additive/idempotent.

Ubuntu status (user-reported, NOT VERIFIED by this audit): DB has 11 tables including the 3 Phase F passenger simulation tables. This is consistent with `02` + `04` already applied. `01` may already have been applied; `03` unknown/not required.

**Ubuntu Server terminal (verification only - read-only SQL):**
```bash
# Verify Java/MySQL/Nginx
java -version
mysql --version
nginx -v

# Verify DB/table state BEFORE starting backend (read-only)
mysql -u <admin_user> -p -e "SHOW DATABASES LIKE 'railcore_coa';"
mysql -u <admin_user> -p -e "USE railcore_coa; SHOW TABLES;"
mysql -u <admin_user> -p -e "USE railcore_coa; SELECT COUNT(*) AS simulated_train_service_count FROM simulated_train_service;"
```
Expected tables (11): `api_request_log`, `cache_simulation_result`, `concurrency_simulation_result`, `ieee754_result`, `io_simulation_result`, `simulated_booking`, `simulated_refund`, `simulated_train_service`, `simulation_config`, `simulation_run`, `vm_simulation_result`.

If any required table is missing, STOP and review with project owner. Apply only the required additive migration after review/backup. Never apply destructive SQL.

## 7) Install and start systemd service
**Windows PowerShell (copy service file to Ubuntu):**
```powershell
scp .\backend\deploy\railcore-backend.service coaadmin@10.24.215.60:/tmp/railcore-backend.service
```

**Ubuntu Server terminal:**
```bash
sudo cp /tmp/railcore-backend.service /etc/systemd/system/railcore-backend.service
sudo chmod 0644 /etc/systemd/system/railcore-backend.service
sudo systemctl daemon-reload
sudo systemctl enable --now railcore-backend
sudo systemctl status railcore-backend --no-pager
```

## 8) Configure and test Nginx (LAN-compatible)
The provided config uses `server_name _;` (no DNS assumption) and proxies only to `127.0.0.1:8080`. It does **not** expose MySQL.

**Windows PowerShell:**
```powershell
scp .\backend\deploy\nginx-railcore.conf coaadmin@10.24.215.60:/tmp/railcore-backend.conf
```

**Ubuntu Server terminal:**
```bash
sudo cp /tmp/railcore-backend.conf /etc/nginx/sites-available/railcore-backend.conf
sudo ln -sfn /etc/nginx/sites-available/railcore-backend.conf /etc/nginx/sites-enabled/railcore-backend.conf
# Optional: disable default site if it conflicts on port 80
# sudo rm -f /etc/nginx/sites-enabled/default
sudo nginx -t
sudo systemctl reload nginx
```

Intended URL (LAN): `http://<ubuntu-server-ip>/` (example: `http://10.24.215.60/`, but IP may change via DHCP).
No `railcore-backend.local` DNS/hosts entry is required by this config. If you want a hostname, configure DNS/hosts separately and optionally set `server_name`.

## 9) Health checks and logs
**Ubuntu Server terminal:**
```bash
# Backend direct
curl -i http://127.0.0.1:8080/api/v1/health

# Through Nginx
curl -i http://127.0.0.1/api/v1/health

# Service/logs
sudo systemctl status railcore-backend --no-pager
sudo journalctl -u railcore-backend -n 100 --no-pager
sudo journalctl -u railcore-backend -f
```
Expected health response: JSON success with `status":"UP"` (see backend health contract).

## 10) Rollback
**Ubuntu Server terminal:**
```bash
# Stop current service
sudo systemctl stop railcore-backend

# Restore previous JAR (kept as .prev during install)
sudo cp -a /opt/railcore-coa/backend/railcore-coa-backend.jar.prev /opt/railcore-coa/backend/railcore-coa-backend.jar
sudo chown root:railcore /opt/railcore-coa/backend/railcore-coa-backend.jar
sudo chmod 0644 /opt/railcore-coa/backend/railcore-coa-backend.jar

# Start and verify
sudo systemctl start railcore-backend
sudo systemctl status railcore-backend --no-pager
curl -i http://127.0.0.1:8080/api/v1/health
```
If rollback is needed because of a bad config/env change, restore the previous `/etc/railcore-coa/backend.env` or service/nginx file from your backup copy, then `daemon-reload`/`nginx -t`/reload as appropriate.
**Do not restore DB by destructive reset.** If a DB issue is suspected, stop and take a MySQL backup before any corrective action.
