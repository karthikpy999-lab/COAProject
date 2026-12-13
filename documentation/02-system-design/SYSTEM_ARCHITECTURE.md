# System Architecture

## 1. High-level architecture
RAILCORE uses a **client-server architecture** with three separately developed components:

```text
+---------------------+      REST/JSON       +---------------------------+
| Client Frontend     |  <---------------->  |                           |
| (Windows Laptop 1)  |                      |   Java Backend            |
+---------------------+                      |   (Ubuntu Server)         |
                                             |   - REST API layer        |
+---------------------+      REST/JSON       |   - Simulation engine     |
| Client Frontend     |  <---------------->  |   - Metrics/monitoring    |
| (Windows Laptop 2)  |                      |   - (Optional) MySQL      |
+---------------------+                      |                           |
                                             +-------------^-------------+
+---------------------+      REST/JSON                     |
| Client Frontend     |  <---------------------------------+
| (Windows Laptop 3)  |
+---------------------+

+---------------------+      REST/JSON
| Server Dashboard    |  <---------------->  (same Backend)
| (Windows, admin)    |
+---------------------+
```

## 2. Component responsibilities

### Client Frontend (separate app)
- Simulated rail operations UI: search, seat availability, booking simulation, PNR enquiry, refund simulation.
- Workload generator controls (to trigger simulated requests).
- Request history and client-side statistics view (from API responses).
- No direct DB access; no simulation logic beyond display/input validation.

### Server Dashboard (separate app)
- Monitor connected clients and incoming requests.
- Configure and trigger simulations (cache/VM/IO/DMA/parallelism).
- Visualize cache hierarchy, memory/CPU-activity panels (simulated/reported), metrics and graphs.
- Admin/control views; distinct visual identity (dark engineering control centre).
- No real ticketing-user flows.

### Backend (Java, Ubuntu Server)
- REST API endpoints for client operations and dashboard control/monitoring.
- Simulation engine: workload, cache/memory, VM/TLB, IEEE 754, I/O/DMA, concurrency.
- Configuration validation and exception handling.
- Metrics aggregation and report-ready results.
- Optional persistence (MySQL) for configs/runs/results if required.

## 3. Physical vs simulated (critical distinction)
| Thing | Real / Simulated | Notes |
|---|---|---|
| 3 client laptops | Real physical machines | Run client frontend; generate real network requests |
| Ubuntu server | Real physical/host machine | Hosts backend |
| Server dashboard machine | Real (Windows) | Admin monitoring |
| CPU cores / parallelism model | Simulated (and/or measured) | Simulator may model cores; must be labeled. Not the same as 3 laptops |
| Cache/VM/IO/DMA behaviour | Simulated COA metrics | Produced by simulation engine |
| Railway bookings/PNR/refunds | Simulated operations | No real tickets/payments |

## 4. Communication
- **Protocol:** REST over HTTP (JSON). HTTPS considered for deployment hardening.
- **Direction:** Frontends initiate requests to backend.
- **Auth (proposal):** simple role/token for dashboard endpoints; client endpoints scoped to simulation operations. Final decision pending.
- **CORS:** backend will allow configured frontend origins.

## 5. Backend internal layers (planned)
```text
Controller (REST) -> Service (orchestration/validation) -> Simulation Engine (COA models)
                                                      -> Metrics Collector
                                                      -> (Optional) Repository -> MySQL
```

## 6. Simulation engine responsibilities
- Accept configuration (mapping, replacement, write policy, cache sizes, latencies, VM params, IO mode, DMA mode, workload profile).
- Execute deterministic/seeded runs where possible for reproducibility.
- Emit structured metrics: hits/misses, hit ratio, AMAT, page faults, TLB hits/misses, service time, throughput, bus cycles/utilization (as modeled), IEEE 754 rounding observations.
- Reject invalid configurations with clear errors.

## 7. Non-functional considerations (planned)
- Reproducibility (seeded workloads).
- Clear separation of concerns.
- Observability (request logs/metrics).
- Input validation and safe error handling.
- Responsive, accessible frontends; reduced-motion support.
