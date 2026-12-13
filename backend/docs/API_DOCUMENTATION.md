# API Documentation (Phase A-F)

Base: `/api/v1`
Response envelope: `success`, `simulated`, `data`, `error`, `timestamp`, `path`

## Implemented (Phase C preserved)
- `GET /api/v1/health`, `GET /actuator/health`
- `GET /api/v1/meta/config-options`
- Config CRUD: `POST/GET/PUT/DELETE /api/v1/configs`

## Implemented (Phase E preserved)
- Simulation runs: `POST /api/v1/simulations/{cache|vm|ieee754|io|concurrency}/run`
- `GET /api/v1/simulations/runs` (optional `moduleType,page,size`)
- `GET /api/v1/simulations/runs/{id}`
- `GET /api/v1/metrics/summary`
- `GET /api/v1/metrics/{moduleType}` (`FULL` remains out of scope)

## Implemented (Phase F - simulated passenger operations)
All passenger endpoints return simulated/illustrative data only. No real railway booking/payment/PNR/ticket inventory.

- `POST /api/v1/client/search` - illustrative train search
- `POST /api/v1/client/availability` - simulated seat availability (quota-aware simulated bucket)
- `POST /api/v1/client/bookings` - simulated booking + synthetic PNR generation (201). Uses transactional pessimistic lock on the train-service row, then recalculates availability for the exact train/date/class/quota before persisting.
- `GET /api/v1/client/pnr/{pnr}` - synthetic PNR lookup
- `POST /api/v1/client/refunds` - simulated cancellation/refund. Uses transactional pessimistic lock on booking row by PNR; repeated refund requests return existing refund reference/stable result (idempotent) and do not create duplicate refund rows.
- `GET /api/v1/client/history?clientScopeKey=...` - demo booking history

Concurrency notes (Phase F hardening): quota pools are independent (GENERAL/TATKAL/etc. counted separately). Lock-contention/integrity conflicts return HTTP 409 `CONFLICT` with safe retry message; no unexpected 500 for known duplicate/refund races.

### Request examples
Search:
```json
{"fromStation":"MAS","toStation":"SBC","journeyDate":"2026-12-12","travelClass":"CC","quota":"GENERAL","passengers":1}
```
Availability:
```json
{"trainServiceId":1005,"journeyDate":"2026-12-12","travelClass":"CC","quota":"GENERAL","passengers":1}
```
Booking:
```json
{"clientScopeKey":"demo-abc123","trainServiceId":1005,"journeyDate":"2026-12-12","travelClass":"CC","quota":"GENERAL","passengerCount":1,"passengerName":"Demo Passenger"}
```
Refund:
```json
{"pnr":"RLC...","reason":"Passenger requested simulated cancellation/refund"}
```

## Errors
- 400 `VALIDATION_ERROR`/`BAD_REQUEST` for invalid input
- 404 `NOT_FOUND` for missing PNR/run/config
- 409 `CONFLICT` for invalid state (e.g., unavailable/refund conflict)
