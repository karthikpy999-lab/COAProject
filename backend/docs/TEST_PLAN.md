# Test Plan (Phases A-F)

## Automated backend tests (JUnit 5 / Spring, H2 test profile)
- `RailcoreCoaApplicationTests` (context)
- `HealthAndConfigApiTest` (health/meta/config CRUD/validation; meta includes Phase F client endpoints)
- `SimulationRunApiTest` (run history pagination/filtering, metrics summary/module metrics)
- `SimulationExecutionApiTest` (all 5 execution endpoints, invalid request, missing run, persistence)
- `SimulationExecutionConcurrencyTest` (concurrent execution persistence)
- `PassengerClientApiTest` (Phase F): search, availability, simulated booking + synthetic PNR, PNR lookup, refund/cancellation, history, invalid search, missing PNR
- `PassengerConcurrencyServiceTest` (Phase F hardening, H2 test profile): concurrent booking contention (1 seat remaining -> 1 success/1 conflict), quota isolation (GENERAL vs TATKAL independent buckets), concurrent refund idempotency (same refund reference, 1 refund row)
- Phase D engine tests: cache(9), VM(9), IEEE754(9), IO(7), concurrency(8)

## Frontend verification
- `npm run build` (TypeScript + Vite production build) — PASS

## Actual execution (Phase F)
- Backend: `mvn test` => **BUILD SUCCESS** (Tests run: 63, Failures: 0, Errors: 0, Skipped: 0)
- Backend: `mvn -DskipTests clean package` => **BUILD SUCCESS**
- Frontend: `npm run build` => **PASS**

## MySQL smoke / end-to-end (actual, local MySQL 8.4, env vars)
- Applied additive migration `04_phase_f_passenger_simulation.sql` (no DROP/TRUNCATE/reset). Verified 8 illustrative train rows; booking/refund empty before smoke.
- Started packaged backend (port 18083), health `databaseConnected:true`.
- E2E API workflow (real MySQL): search (MAS->SBC, CC) returned illustrative train 12007; availability returned AVAILABLE (38 seats); booking created synthetic PNR `RLC1AD0XKRDLW7G7S` (CONFIRMED); PNR lookup returned record; refund completed (`RFR1AD12DRPQWFUY`, REFUNDED, simulated amount 765.00 INR); history returned refunded booking for demo scope. No real payment/ticket/PNR.

## Not executed / pending (Phase G / deployment)
- Automated browser E2E (Playwright/Cypress) not added.
- Ubuntu deployment smoke.
