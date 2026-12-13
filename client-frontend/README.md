# RAILCORE Client Frontend

Client-facing simulation interface for RAILCORE (COA Simulation Platform).

## Scope
- Simulated rail ticketing operations (search, availability, booking, PNR, refund).
- Workload/request history/stats UI (backend integration in a later phase).
- Signature entrance animation: train travels right-to-left, then dashboard reveals.

## Dev
```bash
npm install
npm run dev
npm run build
```

## Notes
- No real ticket booking.
- No backend connection/status is fabricated; UI shows "Not connected" until integration.
- Intro plays on app entry/refresh only (not on internal route changes).
- Respects `prefers-reduced-motion`.
