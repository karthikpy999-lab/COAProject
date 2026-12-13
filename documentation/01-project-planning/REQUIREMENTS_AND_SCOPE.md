# Requirements and Scope

## Source of truth
- **Primary:** User-supplied COA PBL synopsis PDF: "Simulation and Evaluation of Cache-Memory Hierarchy and Interfacing for Indian Rail Ticketing Servers" (`COA_PBL.pdf`).
- **Status:** PDF located on workstation but could not be programmatically extracted in this session (cloud-sync locked copy). This document captures the full brief given for Phase 0 and must be reconciled line-by-line with the PDF during review. No requirement from the brief/PDF is intentionally removed.

## Mandatory COA modules (from brief)
1. **Synthetic workload generation** — generate simulated rail-ticketing request patterns (search, availability, booking, PNR, refund; burst/steady mixes).
2. **L1/L2 cache and main memory** — two-level cache hierarchy + main memory model with configurable sizes/latencies.
3. **Mapping techniques** — direct-mapped, set-associative, fully associative.
4. **Replacement policies** — LRU, FIFO, Random.
5. **Write policies** — write-through, write-back.
6. **Virtual memory** — virtual memory, page tables, TLB.
7. **Page replacement** — FIFO and LRU.
8. **IEEE 754 single-precision** — fare and refund calculations using IEEE 754 single-precision representation/logic (demonstrate representation/rounding effects as applicable).
9. **I/O techniques** — programmed I/O and interrupt-driven I/O.
10. **DMA** — burst mode and cycle-stealing mode.
11. **Parallel processing / concurrent requests** — handle concurrent client requests; model parallelism effects.
12. **Performance evaluation and graphs** — metrics, comparisons, charts.
13. **Exception handling and invalid configurations** — graceful validation/errors for bad configs and runtime faults.

## Platform requirements
- Three separate components: `client-frontend` (Windows), `server-dashboard` (Windows, monitors/controls Ubuntu server), `backend` (Java, Ubuntu Server).
- Separate apps, different purpose/navigation/layout/visual identity for the two frontends.
- REST API communication for integration (planned).
- All railway operations labeled as **simulated operations**.

## Demonstrations / tools (per brief)
- **CircuitVerse** — include in planning (digital logic demonstrations).
- **CPUlator** — include in planning (CPU/architecture demonstrations).
- **Tinkercad** — optional per synopsis.

## In scope (Phase 0)
- Workspace structure, documentation, architecture, UI/UX specs, module designs, frontend/backend plans, testing strategy, project management.

## Out of scope (Phase 0)
- Backend implementation, real API wiring, DB setup, Ubuntu server changes, software installation, fake working functionality, real booking/payment integration.

## Constraints
- Windows for frontend dev; Ubuntu Server for backend hosting.
- Java 21, Spring Boot, Maven (planned).
- MySQL only if persistence required by final design.
- No deletion/overwrite of existing user files.
- Accessibility and reduced-motion support required. 

## Acceptance (Phase 0)
- Required folder structure exists.
- Required docs exist, are clear, and consistent with the brief.
- Client and dashboard designs are distinct and fully specified.
- Mandatory modules designed (purpose/inputs/params/outputs/metrics).
- No fake outputs; proposals clearly labeled.
