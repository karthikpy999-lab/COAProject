# Architecture Decisions (Phase 0)

## ADR-001 — Three separate components
- **Decision:** Keep `client-frontend`, `server-dashboard`, and `backend` as separate applications/folders.
- **Why:** Different users/purposes, different UI identities, independent deployment; matches brief.
- **Consequence:** Shared API contract must be documented; no shared frontend codebase assumed.

## ADR-002 — REST JSON API
- **Decision:** Use REST APIs with JSON.
- **Why:** Simple, testable with Postman, fits Spring Boot and React fetch clients.
- **Consequence:** Define stable DTOs and error envelope early.

## ADR-003 — Simulated domain, real metrics separation
- **Decision:** Rail operations are simulated; COA metrics are simulated/model-produced. Real network/host measurements (if any) are labeled separately.
- **Why:** Prevents academic/technical confusion.
- **Consequence:** Every UI metric/result carries a "simulated" label/context.

## ADR-004 — Backend as source of simulation truth
- **Decision:** Simulation engine lives in Java backend, not in frontend.
- **Why:** Consistent results across 3 clients; evaluable logic; aligns with "backend on Ubuntu Server".
- **Consequence:** Frontends render inputs/results; no hidden authoritative simulation in JS.

## ADR-005 — Deterministic/seeded runs (proposal)
- **Decision:** Support random seed for workload/replacement randomness.
- **Why:** Reproducible demos and comparisons.
- **Consequence:** Config includes optional `seed`.

## ADR-006 — MySQL optional
- **Decision:** Use MySQL only if persistence is required by final design/synopsis.
- **Why:** Avoid unnecessary complexity for pure simulation; can add later.
- **Consequence:** Design repositories behind interfaces.

## ADR-007 — Distinct UI identities
- **Decision:** Client = Nothing-inspired minimal/futuristic + Apple refinement (light/premium). Dashboard = dark engineering control centre.
- **Why:** Different mental models (consumer-sim vs operator/engineer).
- **Consequence:** Separate design tokens, components, layouts.

## ADR-008 — No implementation in Phase 0
- **Decision:** Documentation/design foundation only.
- **Why:** User instruction; reduces rework.
- **Consequence:** No runnable app claims; no fake outputs.
