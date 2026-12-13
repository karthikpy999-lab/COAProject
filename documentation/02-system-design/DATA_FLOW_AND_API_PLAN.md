# Data Flow and API Plan (Draft)

## 1. End-to-end data flow (simulated request)
```text
[User on client laptop]
  -> Client Frontend (form/action)
  -> REST API request (JSON)
  -> Backend Controller (validate)
  -> Workload/Request Service (classify: search/book/PNR/refund)
  -> Simulation Engine
       - Cache L1/L2/Main access model
       - VM/TLB/page table model (as configured)
       - IEEE 754 calc (fare/refund) when applicable
       - I/O/DMA model (as configured)
       - Concurrency/queue model
  -> Metrics Collector (per-request + aggregate)
  -> Response DTO (result + metrics summary + labels)
  -> Client Frontend (display simulated result + metrics)
  -> Server Dashboard (can poll/subscribe for monitoring views)
```

## 2. Control flow (dashboard -> simulation)
```text
[Admin on dashboard] -> configure scenario -> POST /api/simulations/run
-> backend validates config -> runs simulation -> stores/returns runId + metrics
-> dashboard polls/gets /api/simulations/{runId} and /api/metrics/*
```

## 3. Draft REST API groups (proposal)
> All endpoints are proposals for implementation phases; none exist yet.

### Health / meta
- `GET /api/health` — service status.
- `GET /api/meta/config-options` — allowed enums/ranges for configs.

### Simulated rail operations (client)
- `POST /api/client/search` — simulated train search.
- `POST /api/client/availability` — simulated seat availability.
- `POST /api/client/bookings` — simulated booking (write path).
- `GET /api/client/pnr/{pnr}` — simulated PNR enquiry.
- `POST /api/client/refunds` — simulated refund (IEEE 754).
- `GET /api/client/history` — request history (scoped).

### Workload / simulation control (dashboard)
- `POST /api/workload/generate` — generate synthetic workload.
- `POST /api/simulations/cache/run` — run cache simulation.
- `POST /api/simulations/vm/run` — run VM/TLB simulation.
- `POST /api/simulations/io/run` — run programmed/interrupt/DMA simulation.
- `POST /api/simulations/full/run` — integrated run.
- `GET /api/simulations/{runId}` — run status/result.

### Monitoring / metrics (dashboard)
- `GET /api/monitor/clients` — connected/active client info (as observed).
- `GET /api/monitor/requests` — recent requests.
- `GET /api/metrics/summary` — aggregate metrics.
- `GET /api/metrics/timeseries` — chart-ready series.

## 4. Common request envelope (proposal)
```json
{
  "clientId": "laptop-1",
  "scenarioId": "optional",
  "config": { "...": "simulation config" },
  "payload": { "...": "operation-specific" }
}
```

## 5. Common response envelope (proposal)
```json
{
  "success": true,
  "simulated": true,
  "data": {},
  "metrics": {},
  "errors": [],
  "timestamp": "ISO-8601"
}
```

## 6. Validation / error handling (planned)
- Reject invalid enums/ranges (cache size not power-of-two where required, invalid mapping/policy combos, negative latencies).
- Structured errors: `code`, `message`, `field`, `details`.
- Never expose stack traces to clients.

## 7. Observability
- Correlation/request ID per call.
- Per-run ID for simulations.
- Metrics labeled as simulated COA metrics vs real server-observed request timing (kept separate).
