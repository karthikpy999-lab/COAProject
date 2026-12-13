# RAILCORE COA Backend (Academic Simulation)

Spring Boot backend for the RAILCORE Computer Organization & Architecture simulation platform.

## Implemented (Phases A-F)
- Java 21 + Spring Boot 3.4.5 + Maven
- MySQL 8 schema/JPA entities for simulation configs, runs, module results
- Phase D COA simulation engines + Phase E execution/persistence APIs
- Phase F simulated passenger operations (illustrative search, simulated availability/booking, synthetic PNR lookup, simulated refund/cancellation, demo booking history)
- Global validation/error handling and env-var configuration

## Phase F (2026-12-09)
- Additive migration: `backend/database/04_phase_f_passenger_simulation.sql` (no DROP/TRUNCATE/reset)
- New endpoints: `/api/v1/client/search|availability|bookings|pnr/{pnr}|refunds|history`
- All passenger data/PNRs/refunds are simulated/illustrative only (no real IRCTC/live schedules/inventory/payments/ticket issuance)

## Not implemented (approval required)
- Phase G: hardening/deployment finalization
- No Ubuntu deployment

## Run locally (Windows)
Prereqs: Java 21, Maven, MySQL 8 (`MySQL80`).
```powershell
cd backend
# set env vars DB_URL/DB_USERNAME/DB_PASSWORD (or .env locally, do not commit)
mvn spring-boot:run
```

## Tests / build
```powershell
mvn test
mvn -DskipTests clean package
```

See `backend/docs/` and `documentation/07-reports/`.
