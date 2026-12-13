# Environment Variables

No secrets are committed. Configure via OS environment / server-only env file.

| Variable | Required | Default (code) | Purpose |
|---|---|---:|---|
| `DB_URL` | yes (prod) | `jdbc:mysql://localhost:3306/railcore_coa?...` | JDBC URL for MySQL 8 (localhost + `railcore_coa` by default) |
| `DB_USERNAME` | yes | `root` | DB username (use a dedicated least-privilege MySQL user on Ubuntu) |
| `DB_PASSWORD` | yes | empty | DB password (**secret**; set only in server env file) |
| `SERVER_PORT` | no | `8080` | HTTP port (Nginx proxies to this) |
| `APP_CORS_ALLOWED_ORIGINS` | yes for LAN clients | `http://localhost:5173,http://localhost:3000` | Comma-separated **exact** CORS origins (no wildcard). Must match actual frontend origin(s). |
| `SPRING_PROFILES_ACTIVE` | recommended | `dev` | Spring profile (`dev`/`prod`). Use `prod` on Ubuntu. |

## CORS (frontend origins)
- Backend CORS is configured in `backend/src/main/java/com/railcore/coa/config/WebConfig.java` and reads `app.cors.allowed-origins` (`APP_CORS_ALLOWED_ORIGINS`).
- Client frontend actual config (repo evidence): `client-frontend/vite.config.ts` has no port override (Vite default dev port is **5173**); `client-frontend/.env.example` uses `VITE_API_BASE_URL=http://localhost:8080`.
- `server-dashboard/` currently contains only `README.md` (no runnable frontend config found) — **NOT VERIFIED** as a deployed frontend origin.
- For Ubuntu/LAN deployment, set `APP_CORS_ALLOWED_ORIGINS` to the exact origin(s) where the frontend is actually served (example format: `http://10.24.215.60:<frontend-port>` or `http://<windows-client-ip>:<port>`). Do not guess; confirm the actual frontend hosting URL/port before deployment.

See `backend/.env.example` for placeholders (no real secrets).
