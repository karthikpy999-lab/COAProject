# RAILCORE G-07 — Ubuntu Deployment Preparation (Server Dashboard)

**Date:** 2026-12-10  
**Status:** PREPARED ONLY — **NOT DEPLOYED** (no Ubuntu changes made)  
**Project:** `C:\Users\HP\RAILCORE-COA-PROJECT`  
**Dashboard:** `C:\Users\HP\RAILCORE-COA-PROJECT\server-dashboard`  
**Backend (existing):** `http://10.24.215.60` (Nginx -> Spring Boot on 127.0.0.1:8080)  
**Target dashboard URL:** `http://10.24.215.60/dashboard/`

## 1) Files inspected
- `server-dashboard/vite.config.ts`
- `server-dashboard/src/services/api.ts`
- `server-dashboard/src/main.tsx`
- `server-dashboard/src/App.tsx` (settings/localStorage/default behavior)
- `server-dashboard/.env.example`
- `server-dashboard/README.md`
- `backend/deploy/nginx-railcore.conf` (existing Nginx config)
- `backend/docs/UBUNTU_DEPLOYMENT_GUIDE.md`

## 2) Backup (before modifications)
- `server-dashboard/.backups/phase_g07_deployprep_20261210_143352/`
  - `vite.config.ts.bak`
  - `src__services__api.ts.bak`
  - `src__main.tsx.bak`
  - `src__App.tsx.bak`
  - `.env.example.bak`
  - `README.md.bak`

## 3) Changes made (minimal, no backend/DB changes)

### 3.1 Vite production base path
- **File:** `server-dashboard/vite.config.ts`
- **Change:** `base: command === 'build' ? '/dashboard/' : '/'`
- **Effect:** Production build assets resolve under `/dashboard/`. Local dev remains at root (`http://localhost:5175/`).

### 3.2 Same-origin production API default
- **File:** `server-dashboard/src/services/api.ts`
- **Change:** `DEFAULT_BASE_URL` now resolves as:
  - `VITE_API_BASE_URL` if set (trimmed)
  - else `window.location.origin` in production build (same origin as deployed dashboard; e.g. `http://10.24.215.60`)
  - else `http://localhost:8080` in dev
- **Effect:** Deployed dashboard calls backend on same origin (`http://10.24.215.60/api/v1/...`) through Nginx proxy. Local dev still defaults to localhost backend. localStorage Settings override remains available.

### 3.3 Router basename for /dashboard/
- **File:** `server-dashboard/src/main.tsx`
- **Change:** `BrowserRouter basename={import.meta.env.BASE_URL}`
- **Effect:** SPA routes work under `/dashboard/` in production and `/` in dev.

### 3.4 Settings defaults
- **File:** `server-dashboard/src/App.tsx`
- **Change:** Reset/default uses `DEFAULT_BASE_URL` (not hardcoded localhost). Help text updated for same-origin deployment.

### 3.5 Docs/config
- `server-dashboard/.env.example` updated (documents prod same-origin default).
- `server-dashboard/README.md` updated (deployment prep notes).
- `server-dashboard/deploy/nginx-dashboard.conf` added (additive Nginx config).

## 4) Nginx integration design (additive, safe)
**Existing config:** `backend/deploy/nginx-railcore.conf` proxies `/` to `http://127.0.0.1:8080` (backend). It keeps API working but has no dashboard static route.

**Prepared config:** `server-dashboard/deploy/nginx-dashboard.conf`
- Serves dashboard static files from `/var/www/railcore-dashboard/` under `/dashboard/`.
- Redirects `/dashboard` -> `/dashboard/`.
- SPA fallback: `try_files $uri $uri/ /dashboard/index.html;`
- Proxies `/api/` to backend (explicit).
- Keeps `/` proxy to backend as fallback (preserves existing behavior).
- Does **not** expose MySQL.
- Includes backup/install instructions; does **not** replace existing config automatically.

## 5) Verification (local)

### Tests
Command (Windows PowerShell):
```powershell
cd C:UsersHPRAILCORE-COA-PROJECTserver-dashboard
npm run test
```
Result: **PASS** — 1 file, 2 tests passed.

### Production build
Command:
```powershell
cd C:UsersHPRAILCORE-COA-PROJECTserver-dashboard
npm run build
```
Result: **PASS** — Vite build succeeded.

### Built asset/base-path verification
`dist/index.html` contains:
- `<script type="module" crossorigin src="/dashboard/assets/index-DbRS7Zo6.js"></script>`
- `<link rel="stylesheet" crossorigin href="/dashboard/assets/index-m9ivLMEf.css">`

This confirms generated JS/CSS/assets are prefixed with `/dashboard/`.

## 6) Exact deployment commands (DO NOT RUN without approval)

### A. Windows PowerShell (build + transfer)
```powershell
# 1) Build dashboard for /dashboard/
cd C:UsersHPRAILCORE-COA-PROJECTserver-dashboard
npm run test
npm run build

# 2) Verify built base path contains /dashboard/assets/
Select-String -Path .distindex.html -Pattern '/dashboard/assets/'

# 3) Copy build to Ubuntu (temporary location)
scp -r .dist* coaadmin@10.24.215.60:/tmp/railcore-dashboard-dist/

# 4) Copy Nginx config candidate
scp .deploy
ginx-dashboard.conf coaadmin@10.24.215.60:/tmp/railcore-dashboard.conf
```

### B. Ubuntu Server terminal (install static files + Nginx config)
```bash
# 1) Backup existing Nginx config
sudo cp /etc/nginx/sites-available/railcore-backend.conf /etc/nginx/sites-available/railcore-backend.conf.bak.$(date +%Y%m%d_%H%M%S)

# 2) Install static dashboard files
sudo mkdir -p /var/www/railcore-dashboard
sudo rm -rf /var/www/railcore-dashboard/*
sudo cp -r /tmp/railcore-dashboard-dist/* /var/www/railcore-dashboard/
sudo chown -R root:www-data /var/www/railcore-dashboard
sudo find /var/www/railcore-dashboard -type d -exec chmod 755 {} ;
sudo find /var/www/railcore-dashboard -type f -exec chmod 644 {} ;

# 3) Install updated Nginx config (includes /dashboard/ + existing /api/ proxy)
sudo cp /tmp/railcore-dashboard.conf /etc/nginx/sites-available/railcore-backend.conf
sudo ln -sfn /etc/nginx/sites-available/railcore-backend.conf /etc/nginx/sites-enabled/railcore-backend.conf

# 4) Test and reload Nginx
sudo nginx -t
sudo systemctl reload nginx
```

## 7) Verification criteria (after approved deployment)
```bash
# Backend API still works through Nginx
curl -i http://127.0.0.1/api/v1/health

# Dashboard route serves index.html
curl -i http://127.0.0.1/dashboard/
curl -i http://127.0.0.1/dashboard

# SPA fallback (should return index.html, not 404)
curl -i http://127.0.0.1/dashboard/runs

# Static asset served
curl -I http://127.0.0.1/dashboard/assets/<actual-built-asset>.js
```
Browser checks (LAN):
- Open `http://10.24.215.60/dashboard/`
- Overview loads and shows backend/DB health (same-origin API calls to `/api/v1/health`)
- Runs/Metrics/Simulation Control/Reports/Settings pages load and refresh
- No CORS error expected in same-origin setup

## 8) Rollback steps
```bash
# Restore previous Nginx config
sudo cp /etc/nginx/sites-available/railcore-backend.conf.bak.<timestamp> /etc/nginx/sites-available/railcore-backend.conf
sudo nginx -t && sudo systemctl reload nginx

# Optional: remove dashboard static files
sudo rm -rf /var/www/railcore-dashboard
```
Dashboard source changes can be reverted from backup:
- `server-dashboard/.backups/phase_g07_deployprep_20261210_143352/`

## 9) Risks / notes
- **Same-origin deployment avoids CORS.** If dashboard is served from a different origin, backend `APP_CORS_ALLOWED_ORIGINS` must include the exact dashboard origin (no wildcard) and dashboard API base URL must be set accordingly.
- Current Nginx fallback keeps `/` proxied to backend to preserve existing behavior. This does not break `/dashboard/` because the dashboard location is more specific.
- Do not expose MySQL (no MySQL port/location added).
- No backend logic/schema changes made. No secrets added.

## 10) PASS/FAIL
| Check | Result |
|---|---:|
| Vite production base path `/dashboard/` configured | PASS |
| Generated JS/CSS/assets use `/dashboard/` prefix | PASS |
| Production API default uses same origin (http://10.24.215.60 when deployed there) | PASS |
| Local dev preserved (localhost:5175, root base in dev) | PASS |
| Existing client-frontend/backend behavior preserved by Nginx design | PASS (config prepared; not deployed) |
| No backend logic/schema/secrets changes | PASS |
| Tests pass | PASS (2/2) |
| Build passes | PASS |
| Ubuntu deployment performed | NOT PERFORMED |
