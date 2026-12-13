# RAILCORE — COA Simulation Platform

**Project title (from brief):** Simulation and Evaluation of Cache-Memory Hierarchy and Interfacing for Indian Rail Ticketing Servers.

RAILCORE is a planned, integrated Computer Organization and Architecture (COA) simulation platform. It models how cache-memory hierarchy, virtual memory, IEEE 754 arithmetic, I/O strategies, and parallel request handling affect a simulated Indian rail ticketing server.

## Status
- **Phase 0 (current):** Workspace, documentation, and design foundation only.
- No backend implementation, no server configuration, no fake working simulation outputs.

## Components (separate applications)
| Component | Purpose | Planned stack | Runs on |
|---|---|---|---|
| `client-frontend/` | User-facing rail ticketing simulation client (search, booking, PNR, refund, workload generation) | React + TypeScript + Vite + Tailwind CSS + Lucide React + Recharts + Motion | Windows laptops (dev/use) |
| `server-dashboard/` | Engineering control centre for monitoring/controlling the Ubuntu server and simulations | React + TypeScript + Vite + Tailwind CSS + Lucide React + Recharts + Motion | Windows (dev), used to monitor Ubuntu server |
| `backend/` | Simulation engine + REST API + monitoring endpoints | Java 21 + Spring Boot + Maven (+ MySQL only if persistence required) | Ubuntu Server |

## Workspace layout
See `PROJECT_OVERVIEW.md` and `documentation/` for architecture, UI/UX specs, module designs, and planning.

## Key rules
- Client frontend and server dashboard are independent (different UX, navigation, visual identity).
- All railway operations are **simulated operations**, not real ticket bookings.
- Physical hardware measurements (real laptops/server) are distinct from **simulated COA metrics**.
- The 3 client laptops are physical clients; they are **not** simulated processor cores.

## Documentation index
- `documentation/01-project-planning/` — requirements, scope, roadmap inputs
- `documentation/02-system-design/` — architecture, data flow, API plan
- `documentation/03-ui-ux-design/` — client & dashboard design systems
- `documentation/04-frontend-planning/` — page plans, components, state
- `documentation/05-backend-planning/` — modules, API, simulation engine plan
- `documentation/06-testing/` — testing strategy
- `documentation/07-reports/` — report templates/placeholders
- `project-management/` — task tracker, changelog, notes

## Synopsis reference
Primary requirements source (user-supplied): `COA_PBL.pdf` ("Simulation and Evaluation of Cache-Memory Hierarchy and Interfacing for Indian Rail Ticketing Servers"). The PDF was located on the workstation but could not be programmatically extracted in this environment (cloud-sync/locked copy). This foundation follows the detailed brief provided and must be reconciled against the PDF contents during review.
