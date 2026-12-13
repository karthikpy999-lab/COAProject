# Server Dashboard — Implementation Plan (Proposed)

## 1. Location / stack (planned)
- Path: `server-dashboard/`
- Stack: React + TypeScript + Vite + Tailwind CSS + Lucide React + Recharts + Motion
- Dev on Windows; used to monitor/control Ubuntu server backend.

## 2. Proposed route map
| Route | Page | Purpose |
|---|---|---|
| `/` | Server Overview | Health, clients, request rate, recent runs |
| `/clients` | Client Connections | Connected client laptops/sessions |
| `/monitor` | Request Monitoring | Request feed and filters |
| `/workload` | Workload Generator / Control | Synthetic workload config/start (moved from client; server-admin only) |
| `/client-stats` | Client Statistics | Aggregated client activity and per-client request statistics (moved from client) |
| `/cache` | Cache Simulator | L1/L2/memory config + results |
| `/vm` | Virtual Memory Simulator | VM/TLB/page replacement config + results |
| `/ieee754` | IEEE 754 Fee Processor | Fare/refund representation & rounding |
| `/io-dma` | I/O and DMA Controller | PIO/interrupt/DMA modes + metrics |
| `/parallel` | Parallel Processing | Concurrent request simulation |
| `/analysis` | Performance Analysis | Graphs/comparisons |
| `/reports` | Reports | Export-ready summaries |
| `/settings` | Settings | API base URL, refresh, preferences |

## 3. Component structure (proposed)
```text
src/
  app/ (router, layout)
  components/
    ui/ (Panel, MetricTile, Button, Input, Select, Table, Modal, Toast, Badge, Tabs)
    layout/ (DashboardShell, Sidebar, TopBar)
    charts/ (Line, Bar, Area, Gauge-like stat)
    viz/ (CacheHierarchyDiagram, MemoryMapDiagram)
  features/
    overview/ clients/ monitor/ workload/ cache/ vm/ ieee754/ io-dma/ parallel/ analysis/ reports/ settings/
  services/ (api client)
  types/
  styles/
```

## 4. Data/visualization strategy
- Polling for monitoring endpoints (configurable interval) when integrated; manual refresh fallback.
- Charts via Recharts; diagrams via SVG React components.
- All displayed simulation values labeled as simulated/modelled.
- Real backend health/latency labeled as observed.

## 5. Config forms (critical)
Each simulator page has: configuration panel, run action, validation messages, result panel, comparison table.
Configs map 1:1 to backend DTOs (to be finalized in API contract).

## 6. Phase 2 implementation order (after review)
1. Scaffold project.
2. Dark theme tokens/Tailwind config.
3. DashboardShell + sidebar/topbar.
4. UI primitives and chart wrappers.
5. Pages with placeholder/empty states.
6. API client + polling hooks.
7. Accessibility/responsive pass.
