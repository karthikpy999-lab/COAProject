# RAILCORE Phase G-07 — Server Dashboard Implementation Report

**Date:** 2026-12-10  
**Phase:** G-07 (user request: "Server Dashboard") / G-08 in readiness plan & tracker naming (dashboard & monitoring)  
**Status:** Implemented locally, tests/build passed, real backend API verification passed against deployed backend. **Not deployed to Ubuntu.**  
**Workspace:** `C:\Users\HP\RAILCORE-COA-PROJECT`  
**Dashboard path:** `C:\Users\HP\RAILCORE-COA-PROJECT\server-dashboard`

## 1) Scope / constraints followed
- Did **not** recreate dashboard from scratch; continued from existing implementation.
- Did **not** deploy to Ubuntu.
- Did **not** modify production database schema.
- Did **not** change backend Phases A–F logic.
- Did **not** expose credentials or sensitive env vars.
- Did **not** fabricate test/API results.
- Preserved existing project features.

## 2) Backup
- `server-dashboard/.backups/phase_g07_20261210_135609/README.md.bak`

## 3) Features implemented (real, functional)
- **Overview (real API):** backend health/service status, DB connectivity, health checks (derived when backend shape differs), supported modules, recent simulation activity.
  - APIs: `GET /api/v1/health`, `GET /api/v1/metrics/summary`, `GET /api/v1/simulations/runs?limit=8`, `GET /api/v1/meta/config-options`
- **Runs / Activity:** filterable run history + run detail JSON inspection.
  - APIs: `GET /api/v1/simulations/runs`, `GET /api/v1/simulations/runs/{id}`
- **Metrics & Analysis:** metrics summary + per-module metrics table/raw JSON.
  - APIs: `GET /api/v1/metrics/summary`, `GET /api/v1/metrics/{moduleType}`
- **Simulation Control:** executes real backend simulation modules with editable JSON payloads (pre-filled valid academic examples matching backend DTOs); shows config options.
  - APIs: `POST /api/v1/simulations/cache/run`, `/vm/run`, `/ieee754/run`, `/io/run`, `/concurrency/run`, `GET /api/v1/meta/config-options`
- **Reports:** JSON/CSV export of real loaded dashboard data; saved configs table.
  - APIs: loaded data + `GET /api/v1/configs`
- **Settings:** local API base URL + refresh interval (browser localStorage only). No secrets stored/displayed.
- **UX states:** loading, error, empty, and success states on pages/panels.
- **Labeling:** simulated/modelled COA metrics labeled; backend/DB status labeled as observed API responses.
- **Safety:** no DB credentials/sensitive env vars shown; no MySQL exposed; no physical hardware metrics invented.

## 4) Files created / modified

### Created
- `server-dashboard/package.json`
- `server-dashboard/package-lock.json` (generated during npm install)
- `server-dashboard/vite.config.ts`
- `server-dashboard/tsconfig.json`
- `server-dashboard/tsconfig.node.json`
- `server-dashboard/index.html`
- `server-dashboard/.env.example`
- `server-dashboard/.gitignore`
- `server-dashboard/src/main.tsx`
- `server-dashboard/src/App.tsx`
- `server-dashboard/src/styles.css`
- `server-dashboard/src/types/index.ts`
- `server-dashboard/src/services/api.ts`
- `server-dashboard/src/test/setup.ts`
- `server-dashboard/src/test/App.test.tsx`
- `documentation/07-reports/RAILCORE_PHASE_G07_IMPLEMENTATION_REPORT.md`
- `documentation/07-reports/G07_dashboard_overview.png` (headless capture)
- `documentation/07-reports/G07_dashboard_settings.png` (headless capture)

### Modified
- `server-dashboard/README.md` (replaced Phase 0 placeholder with real setup/run/build/test/deploy instructions)
- `project-management/TASK_TRACKER.md` (G-07/G-08 notes updated)
- `project-management/CHANGELOG.md` (0.6.0 entry)

## 5) Automated tests (PASS)
Command (Windows PowerShell, `server-dashboard/`):
```powershell
npm run test
```
Result:
- Test Files: **1 passed (1)**
- Tests: **2 passed (2)**
- Cases: renders overview and shows backend health; renders settings page
- Notes: React Router v6 future-flag warnings only (non-failing). Initial failure was fixed by adding proper `htmlFor/id` label association (accessibility/markup fix; test not weakened).

## 6) Production build (PASS)
Command:
```powershell
$env:VITE_API_BASE_URL='http://10.24.215.60'  # optional for baked default; runtime Settings can override
npm run build
```
Result:
- TypeScript + Vite build: **PASS**
- Output: `dist/index.html` (0.54 kB), `dist/assets/index-m9ivLMEf.css` (7.22 kB), `dist/assets/index-D4hTn-Lc.js` (198.11 kB)
- Build completed in 4.84s

## 7) Real backend API verification (PASS)
Backend base URL: `http://10.24.215.60` (deployed Ubuntu backend; no deployment changes made)

### GET endpoints
| Endpoint | Result | Evidence |
|---|---|---|
| `GET /api/v1/health` | **PASS** | success=true, status=UP, application=railcore-coa-backend, databaseConnected=true |
| `GET /api/v1/metrics/summary` | **PASS** | success=true, totalRuns/successfulRuns/failedRuns/validationErrors returned (simulated=true) |
| `GET /api/v1/simulations/runs?limit=5` | **PASS** | success=true, count=5 after controlled runs |
| `GET /api/v1/meta/config-options` | **PASS** | success=true, modules/cache/vm/ioDma/concurrency options returned |
| `GET /api/v1/metrics/CACHE` | **PASS** | success=true, count=1 |
| `GET /api/v1/metrics/VM` | **PASS** | success=true, count=1 |
| `GET /api/v1/metrics/IEEE754` | **PASS** | success=true, count=1 |
| `GET /api/v1/metrics/IO_DMA` | **PASS** | success=true, count=1 |
| `GET /api/v1/metrics/CONCURRENCY` | **PASS** | success=true, count=1 |
| `GET /api/v1/simulations/runs/1` | **PASS** | module=CACHE status=SUCCESS |
| `GET /api/v1/simulations/runs/2` | **PASS** | module=VM status=SUCCESS |
| `GET /api/v1/simulations/runs/3` | **PASS** | module=IEEE754 status=SUCCESS |
| `GET /api/v1/simulations/runs/4` | **PASS** | module=IO_DMA status=SUCCESS |
| `GET /api/v1/simulations/runs/5` | **PASS** | module=CONCURRENCY status=SUCCESS |

### POST simulation endpoints (controlled valid academic payloads; no bookings/refunds)
| Endpoint | Result | Evidence |
|---|---|---|
| `POST /api/v1/simulations/cache/run` | **PASS** | id=1 status=SUCCESS simulated=True module=CACHE |
| `POST /api/v1/simulations/vm/run` | **PASS** | id=2 status=SUCCESS simulated=True module=VM |
| `POST /api/v1/simulations/ieee754/run` | **PASS** | id=3 status=SUCCESS simulated=True module=IEEE754 |
| `POST /api/v1/simulations/io/run` | **PASS** | id=4 status=SUCCESS simulated=True module=IO_DMA |
| `POST /api/v1/simulations/concurrency/run` | **PASS** | id=5 status=SUCCESS simulated=True module=CONCURRENCY |

### CORS/connection notes
- Direct API calls from Windows to `http://10.24.215.60` succeeded.
- Dashboard-to-backend browser CORS depends on backend `APP_CORS_ALLOWED_ORIGINS` including the exact dashboard origin (e.g. `http://localhost:5175` for dev, or the deployed dashboard origin). User stated CORS was corrected for frontend localhost:5174; **dashboard origin must be added/confirmed** for browser use.
- No passenger booking/refund endpoints were called.

## 8) Local dashboard demonstration (PASS - local serve)
- Preview server started and served built dashboard:
  - `npm run preview -- --host 127.0.0.1 --port 4175`
  - HTTP 200 at `http://127.0.0.1:4175/` (title: RAILCORE Server Dashboard)
- Headless screenshots captured:
  - `documentation/07-reports/G07_dashboard_overview.png`
  - `documentation/07-reports/G07_dashboard_settings.png`
- Limitation: headless screenshot environment could not be confirmed as CORS-allowed for backend origin; API integration itself was verified directly (Section 7). Browser-side CORS must be confirmed with allowed dashboard origin.

## 9) Known limitations / incomplete items
- **Dashboard naming vs tracker:** user requested "Phase G-07" dashboard; readiness plan/tracker maps dashboard to G-08.
- **CORS origin for dashboard:** backend CORS must explicitly include dashboard origin (5175/dev or deployed origin). Not changed on server (no deploy).
- **No dedicated backend endpoints** for client-connection tracking or request-log feed; Runs/Activity uses simulation run history as real activity view.
- **No physical hardware metrics** (by design; COA metrics are simulated/modelled).
- **No Ubuntu dashboard deployment performed.**
- **G-07 LAN 3-client connectivity evidence** (tracker meaning) still requires formal 3-laptop evidence.
- **Server-dashboard bundle** is functional but not code-split (Vite chunk-size warning not raised as error; single JS bundle ~198 kB gzip ~62 kB).
- **esbuild postinstall script warning** during npm install (npm allow-scripts policy notice) did not block build/tests.

## 10) Exact local run instructions (Windows PowerShell)
```powershell
cd C:UsersHPRAILCORE-COA-PROJECTserver-dashboard
npm install
# optional: set backend URL for Vite dev/build
# $env:VITE_API_BASE_URL='http://10.24.215.60'
npm run dev      # http://localhost:5175
npm run test     # vitest
npm run build    # production dist/
npm run preview  # preview dist
```
Runtime: open Settings page and set API Base URL to `http://10.24.215.60` (or deployed backend URL) if needed.

## 11) Ubuntu deployment readiness (dashboard)
**Ready for deployment preparation, NOT deployed.** 
To deploy dashboard (when approved):
1. Build with correct `VITE_API_BASE_URL` (or rely on Settings).
2. Copy `server-dashboard/dist/` to Ubuntu web directory.
3. Serve via Nginx (static) and/or reverse-proxy `/api` to backend.
4. Add exact dashboard origin to backend `APP_CORS_ALLOWED_ORIGINS` (server env file), restart backend.
5. Verify `/api/v1/health` and dashboard loads over LAN.

## 12) Verification step PASS/FAIL
| Step | Result | Notes |
|---|---:|---|
| 1. Finish dependency installation | **PASS** | `npm install --no-audit --no-fund` completed; packages added; lockfile generated. Initial network ECONNRESET occurred, retry succeeded. |
| 2. Run automated tests (`npm run test`) | **PASS** | 1 file / 2 tests passed. Fixed label association bug (no test weakening). |
| 3. Production build (`npm run build`) | **PASS** | TS + Vite build succeeded. |
| 4. Verify real backend integration (all listed endpoints) | **PASS** | All listed GET + all 5 POST simulation endpoints passed against `http://10.24.215.60`. Controlled payloads only; no bookings/refunds. |
| 5. Local dashboard demonstration | **PASS (local serve/screenshots)** | Preview served HTTP 200; screenshots captured. Browser CORS for dashboard origin must be confirmed on backend env. |
| 6. Documentation updated | **PASS** | This report created; README updated; tracker/changelog updated. |
