# RAILCORE Server Dashboard (Phase G-07)

Engineering control-centre dashboard for the RAILCORE COA backend (Spring Boot + MySQL). This is a real, API-connected dashboard (not a mock).

## What it shows (real backend APIs)
- **Overview:** backend health/service status, DB connectivity (from `/api/v1/health`), supported modules, recent simulation activity.
- **Runs / Activity:** simulation run history and detail (`/api/v1/simulations/runs`, `/api/v1/simulations/runs/{id}`).
- **Metrics & Analysis:** metrics summary and module metrics (`/api/v1/metrics/summary`, `/api/v1/metrics/{moduleType}`).
- **Simulation Control:** run real simulation modules (`/api/v1/simulations/{cache|vm|ieee754|io|concurrency}/run`) using editable JSON payloads; shows config options (`/api/v1/meta/config-options`).
- **Reports:** export JSON/CSV snapshot from real loaded backend data; view saved configs (`/api/v1/configs`).
- **Settings:** local API base URL + refresh interval (stored in browser localStorage; no secrets).

## Important labeling / safety
- COA simulation metrics are **modelled/simulated** by backend (academic simulation). No physical hardware measurements are invented.
- Backend/DB status shown is **observed** from backend API responses.
- No DB credentials or sensitive environment variables are displayed or stored.
- Dashboard uses backend HTTP APIs only; it does **not** expose MySQL.

## Prerequisites
- Node.js (LTS) + npm
- RAILCORE backend running and reachable (default `http://localhost:8080`)

## Local run (Windows PowerShell)
```powershell
cd C:\Users\HP\RAILCORE-COA-PROJECT\server-dashboard
npm install
# optional: copy .env.example to .env and adjust VITE_API_BASE_URL
npm run dev
```
Default dev URL: `http://localhost:5175` (configured in `vite.config.ts`, served at root `/` in dev).

## Build / preview
```powershell
cd C:\Users\HP\RAILCORE-COA-PROJECT\server-dashboard
npm run build
npm run preview
```

## Tests
```powershell
cd C:\Users\HP\RAILCORE-COA-PROJECT\server-dashboard
npm run test
```

## Backend CORS / deployment note
- Backend CORS is controlled by `APP_CORS_ALLOWED_ORIGINS` on the backend server.
- Production build defaults API base URL to **same origin** (`window.location.origin`) when `VITE_API_BASE_URL` is not set. For Ubuntu deployment at `http://10.24.215.60/dashboard/`, this resolves to `http://10.24.215.60` (correct for Nginx-proxied `/api/`).
- Local dev defaults to `http://localhost:8080`.
- If dashboard is served from a different origin than backend, set `APP_CORS_ALLOWED_ORIGINS` to the exact dashboard origin(s) (no wildcard) and set `VITE_API_BASE_URL` accordingly.
- Same-origin deployment (recommended): dashboard at `http://10.24.215.60/dashboard/` + API at `http://10.24.215.60/api/` = no CORS issue.

## Ubuntu deployment prep (static build, Nginx)
- Production base path: `/dashboard/` (configured in `vite.config.ts` for build only; dev remains at root).
- Target URL: `http://10.24.215.60/dashboard/`
- Static files target on Ubuntu: `/var/www/railcore-dashboard/`
- Nginx template: `deploy/nginx-dashboard.conf` (additive; does not replace backend proxy without backup).

### Build (Windows PowerShell)
```powershell
cd C:\Users\HP\RAILCORE-COA-PROJECT\server-dashboard
npm run test
npm run build
```

See `documentation/07-reports/RAILCORE_G07_UBUNTU_DEPLOYMENT_PREPARATION.md` for exact transfer, Nginx, verification, and rollback commands.

*This README replaces the Phase 0 placeholder.*
