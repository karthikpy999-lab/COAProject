# Server Dashboard â€” UI/UX Specification

## 1. Design direction
**Dark engineering control-centre** â€” distinct from the client.

- Minimal black/dark-navy surfaces (`#0B0F14`, `#121821`).
- Amber (`#F0A43A`) for control/attention; teal (`#2EC4B6`) for healthy/metric accents.
- Technical, dense-but-readable data panels.
- Sharp, disciplined layout; monospace for technical values.
- No consumer marketing style; no client pastel/light look.

## 2. Information architecture / navigation
Left sidebar (icon + label), collapsible:
- Server Overview
- Client Connections
- Request Monitoring
- Workload Generator / Control
- Client Statistics
- Cache Simulator
- Virtual Memory Simulator
- IEEE 754 Fee Processor
- I/O and DMA Controller
- Parallel Processing
- Performance Analysis
- Reports
- Settings

Top bar: RAILCORE / SERVER, server connection indicator, selected scenario/run ID, time, global refresh.

## 3. Visual system
- Uses dashboard tokens from `DESIGN_TOKENS.md`.
- Panels: dark surfaces, 1px border `#263241`, 10px radius, no heavy shadows.
- Charts: dark grid, teal/amber series, clear legends.
- Status colors: green/amber/red used semantically and with text labels (not color-only).

## 4. Core components
| Component | Spec |
|---|---|
| Sidebar | Dark, compact, active row highlight with amber left bar |
| Metric tiles | Label, value (mono), delta/unit, sparkline optional |
| Panels | Titled containers with actions (refresh/export/config) |
| Charts | Recharts line/bar/area; hit-miss, latency, throughput, faults |
| Data tables | Dense rows, monospace IDs/addresses, sortable headers |
| Config forms | Grouped parameters, validation hints, "Apply/Run" actions |
| Log/stream panel | Recent requests/events, monospaced, filterable |
| Topology/hierarchy view | Visual L1/L2/Main/TLB/page diagram (SVG/React) |
| Modal/confirm | For destructive/reset actions |
| Notifications | Toasts + inline panel errors |

## 5. Key screens
### Server Overview
- Backend health, uptime (real when available), active clients, request rate, last run status.
- Small tiles + recent activity.

### Client Connections
- Table: clientId, source (laptop), last seen, request count, status.

### Request Monitoring
- Live/recent request feed (when integrated); filters by type/client/status.

### Workload Control
- Select profile, rate, duration, seed, target clients; start/stop (API-driven).

### Cache Simulator
- Config: L1/L2 size, block size, associativity, mapping, replacement, write policy, latencies.
- Results: hits/misses, hit ratio, AMAT, per-level breakdown; comparison chart.

### Virtual Memory Simulator
- Config: page size, frames, TLB size, page replacement.
- Results: page faults, TLB hit/miss, effective access time.

### IEEE 754 Fee Processor
- Input fare/refund values; show IEEE 754 single-precision representation, rounding, result.

### I/O and DMA Controller
- Select programmed I/O / interrupt-driven / DMA burst / DMA cycle-stealing.
- Show modeled bus cycles, CPU utilization, transfer time.

### Parallel Processing
- Concurrent request count, queue/worker model params.
- Show throughput/latency under load.

### Performance Analysis / Reports
- Compare runs; graphs; export-ready tables (when implemented).

### Settings
- API base URL, refresh interval, display preferences (no secrets stored insecurely).

## 6. Accessibility & motion
- AA contrast on dark palette (verify amber/teal on surfaces).
- Focus rings visible (teal/amber).
- Reduced-motion disables chart/page animations.
- Keyboard accessible controls and tables.

## 7. Responsive behavior
- Desktop-first (control room). Tablet: collapsible sidebar. Mobile: stacked panels (limited use case but usable).

