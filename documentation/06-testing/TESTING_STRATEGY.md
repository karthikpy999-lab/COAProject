# Testing Strategy

## 1. Principles
- Test COA logic with deterministic examples.
- Separate unit, integration, and UI/UX checks.
- No fake "pass" claims; record actual results when tests run.

## 2. Backend (planned)
### Unit tests (JUnit)
- Cache mapping: direct/set-associative/fully associative index/tag calculations.
- Replacement: LRU/FIFO/Random (seeded) victim selection.
- Write policies: write-through vs write-back memory-write counts.
- VM: TLB lookup, page fault, FIFO/LRU page replacement.
- IEEE 754: float32 bit decomposition and rounding cases (fare/refund).
- I/O/DMA: cycle/time calculations per mode.
- Validation: invalid configs rejected.

### Integration tests (Spring Boot)
- REST endpoint validation and error envelope.
- End-to-end simulation run returns metrics.
- CORS/config smoke tests.

### Manual/API tests
- Postman collection for all endpoints.
- Concurrency smoke test (multiple client requests).

## 3. Frontend (planned)
- Component/render tests (Vitest + React Testing Library) for critical forms and state displays.
- Route/navigation smoke tests.
- Accessibility checks: keyboard flow, labels, focus visible, contrast (manual + lint/axe where added).
- Responsive checks at mobile/tablet/desktop widths.
- Reduced-motion behaviour check.

## 4. COA correctness verification
- Use small hand-worked examples (known cache/TLB/page traces) as golden tests.
- Compare policy outcomes (LRU vs FIFO vs Random) on same trace.
- Compare mapping outcomes on same trace.
- Document formulas: AMAT, hit ratio, EAT.

## 5. Demo/artefact verification
- CircuitVerse: circuit links/files open and demonstrate intended logic.
- CPUlator: program/demo steps documented and reproducible.
- Tinkercad: optional; include only if created.

## 6. Performance evaluation (planned)
- Run scripted scenarios: low/medium/burst load.
- Capture metrics tables and graphs.
- Ensure labels distinguish simulated metrics from observed request timings.

## 7. Phase 0 checks (this phase)
- Workspace inspected; no existing files overwritten.
- Required structure exists.
- Docs created and internally consistent.
- No backend/frontend implementation started.
