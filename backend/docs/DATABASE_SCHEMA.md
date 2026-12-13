# Database Schema (Phases B/E/F)

## Simulation tables (existing)
- `simulation_config`, `simulation_run`, `cache_simulation_result`, `vm_simulation_result`, `ieee754_result`, `io_simulation_result`, `concurrency_simulation_result`, `api_request_log`

## Phase F additive tables (simulated passenger operations only)
Added by `backend/database/04_phase_f_passenger_simulation.sql` (additive only, no DROP/TRUNCATE/reset).

- `simulated_train_service` - illustrative demo train catalogue (synthetic seed rows)
- `simulated_booking` - simulated booking record with synthetic PNR, demo scope key, status/fare snapshot
- `simulated_refund` - simulated refund/cancellation record linked to booking

### Integrity
- PKs/FKs: `simulated_booking.train_service_id -> simulated_train_service.id` (SET NULL), `simulated_refund.booking_id -> simulated_booking.id` (CASCADE)
- Unique: train service natural key, booking PNR, refund reference, one refund per booking
- Indexes: booking scope+created_at, PNR, status
- Checks: passenger count 1..6, positive duration/distance, allowed booking/refund statuses

### Concurrency hardening note (no schema change)
- `simulated_booking.quota` already exists and is used for independent simulated inventory buckets (GENERAL/TATKAL/etc. counted separately).
- Booking path uses transactional pessimistic lock on `simulated_train_service` row (`SELECT ... FOR UPDATE`) then recalculates availability for exact train/date/class/quota before insert.
- Refund path uses transactional pessimistic lock on `simulated_booking` row by PNR and returns existing refund reference for duplicate requests; DB unique `booking_id` remains defense-in-depth.

## Scope note
All passenger data is simulated/illustrative for academic demo. No real train schedules, seat inventory, real PNRs, payments, or ticket issuance.
