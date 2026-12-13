# RAILCORE Backend Phase D Implementation Report

**Date:** 2026-12-08  
**Scope:** Backend Phase D only (COA simulation engines + algorithm-level JUnit tests)  
**Status:** Completed for approved Phase D scope; **stopped before Phase E/F**

## 1. Summary

Phase D simulation engines were implemented under the existing `com.railcore.coa` package structure with JUnit 5 algorithm tests. Existing Phase A-C APIs, schema, and frontend were preserved. No Phase E execution endpoints, no Phase F client endpoints, no Ubuntu actions, and no secrets/credentials changes were made.

## 2. Constraints Followed

- Preserved `client-frontend/` and existing UI/login/passenger portal code (no frontend edits).
- No Phase E implementation (no simulation run/execution REST endpoints, no orchestration/persistence wiring for engine execution).
- No Phase F implementation (no `/api/v1/client/*` endpoints).
- No real railway booking/payment/PNR/ticketing functionality.
- No Ubuntu server connection/modification.
- No hardcoded credentials/secrets.
- Existing Phase A-C APIs and DB schema preserved (no schema/API contract changes required).
- Simulated metrics are modelled only; no fake physical hardware measurements.

## 3. Implemented Modules

### A. Cache Memory Simulation (`simulation/cache`)
**Implemented:**
- Mapping: direct-mapped, set-associative, fully associative (`CacheMappingType`).
- Replacement: LRU, FIFO, Random (seeded) (`ReplacementPolicy`).
- Write policies: write-through, write-back (`WritePolicy`).
- Metrics: total accesses, hits/misses, hit ratio, miss ratio, memory writes, evictions, AMAT.
- Configurable cache size, block size, associativity, hit latency, miss penalty, access sequence.

**How it works:**
- `CacheSimulator` computes block number, set index, and tag from byte address.
- Each set is an insertion-ordered structure with per-line metadata (`lastUsed`, `inserted`, `dirty`).
- On hit: updates recency (LRU). Write-through increments memory writes; write-back marks line dirty.
- On miss: loads block; evicts victim when set is full (LRU/FIFO/Random). Dirty write-back victims increment memory writes.
- AMAT formula: `AMAT = hitLatency + missRatio * missPenalty` (modelled cycles).

### B. Virtual Memory Simulation (`simulation/memory`)
**Implemented:**
- Virtual-to-physical translation (page number + offset).
- Page table simulation and frame allocation.
- TLB lookup/hit-miss tracking with configurable TLB replacement (FIFO/LRU).
- Page replacement: FIFO and LRU.
- Metrics: page faults, page hits, page fault rate, page hit ratio, TLB hit ratio, EAT.

**How it works:**
- `VmSimulator` checks TLB first, then page table.
- TLB hit returns frame directly; miss consults page table.
- Page fault allocates free frame or evicts victim page by FIFO/LRU; stale TLB entry is invalidated on eviction.
- Physical address: `frame * pageSize + offset`.
- EAT (educational model): `EAT = tlbHitLatency + memoryAccessLatency + pageFaultRate * pageFaultPenalty`.

### C. IEEE 754 Floating-Point Simulation (`simulation/floatingpoint`)
**Implemented:**
- IEEE 754 single-precision (binary32) analysis: sign, exponent, mantissa, hex/binary, classification.
- Arithmetic simulation operations: addition, multiplication, subtraction.
- Step-by-step educational explanation (alignment/normalization/rounding flow description).
- Rounding/precision-loss demonstration (e.g., 0.1+0.2 representation effects, large+small loss).
- Edge cases: zero/+0/-0, denormalized, infinity, NaN.

**How it works / distinction:**
- `Ieee754Analyzer` uses `Float.floatToRawIntBits` to expose actual IEEE 754 binary32 fields.
- `Ieee754ArithmeticSimulator` computes result using Java `float` (actual IEEE 754 binary32 runtime behavior) and also reports a Java `double` reference difference as an absolute rounding delta.
- Educational steps are explanatory; numeric result is not a fake hand-calculated engine separate from IEEE 754 semantics.

### D. I/O System Simulation (`simulation/io`)
**Implemented:**
- Programmed I/O
- Interrupt-driven I/O
- DMA (burst mode, cycle stealing)
- Transfer-cycle calculations
- CPU involvement/utilization and simulated transfer metrics (throughput, bus cycles, interrupts)

**How it works (modelled):**
- Programmed I/O: CPU busy for every transfer unit (`units * cyclesPerTransferUnit`).
- Interrupt-driven I/O: device transfer timeline + CPU overhead/ISR cycles per transfer; CPU has modelled idle/available cycles during device transfer.
- DMA burst: setup + burst transfer cycles; CPU modelled blocked during burst; completion interrupt counted.
- DMA cycle stealing: setup + transfer + arbitration/steal overhead; CPU interleaving cost modelled (slowed, not fully blocked).

### E. Parallel Processing and Concurrency Simulation (`simulation/concurrency`)
**Implemented:**
- Configurable concurrent request/task workload (`ConcurrencyWorkload`, fixed or seeded random).
- Sequential vs parallel simulated execution comparison (`ConcurrencySimulator`).
- Simulated processing-cycle calculations (task cycles + scheduling/context-switch overhead).
- Metrics: makespan, throughput (tasks/1000 cycles), speedup, efficiency, cycle savings.
- Thread-safety/concurrency correctness check: actual Java fixed thread pool executes workload tasks and verifies all complete.

**How it works:**
- Sequential model: sum of task cycles + scheduling overhead.
- Parallel model: deterministic shortest-worker-first assignment (list scheduling heuristic) to compute simulated worker loads/makespan.
- Real Java concurrency is used for controlled execution/completion counting (thread-safe atomic counter), not for claiming physical CPU cycle measurement.

## 4. Important Java Classes

- `simulation/common/SimulationValidation.java` - shared input validation
- `simulation/cache/CacheSimulator.java` - cache simulation engine
- `simulation/cache/CacheConfig.java` - cache configuration + validation
- `simulation/memory/VmSimulator.java` - VM/TLB/page replacement engine
- `simulation/memory/VmConfig.java` - VM config validation
- `simulation/floatingpoint/Ieee754Analyzer.java` - IEEE 754 bit-field analyzer
- `simulation/floatingpoint/Ieee754ArithmeticSimulator.java` - IEEE 754 arithmetic/rounding demo engine
- `simulation/io/IoSimulator.java` - programmed/interrupt/DMA simulation engine
- `simulation/io/IoSimulationConfig.java` - I/O config validation/factories
- `simulation/concurrency/ConcurrencySimulator.java` - sequential/parallel simulator
- `simulation/concurrency/ConcurrencyWorkload.java` - deterministic workload model
- `metrics/SimulationMetricsCalculator.java` - shared metric helper formulas

## 5. API / Schema Changes

- **REST API changes:** None. Existing Phase A-C endpoints preserved.
- **DB schema changes:** None. No schema changes required for Phase D.
- **Behavioral note:** Existing `/api/v1/metrics/summary` remains a run-history aggregate endpoint (Phase C behavior); Phase D engines are not yet exposed via Phase E endpoints.

## 6. Test Cases and Actual Results

### Test classes added (Phase D)
- `CacheSimulatorTest` (9 tests)
- `VmSimulatorTest` (9 tests)
- `Ieee754SimulatorTest` (9 tests)
- `IoSimulatorTest` (7 tests)
- `ConcurrencySimulatorTest` (8 tests)

### Existing tests retained (A-C)
- `RailcoreCoaApplicationTests` (1)
- `HealthAndConfigApiTest` (4)
- `SimulationRunApiTest` (1)

### Actual Maven test result (executed)
Command:
```powershell
cd backend
mvn test
```
Result:
- **BUILD SUCCESS**
- **Tests run: 48**
- **Failures: 0**
- **Errors: 0**
- **Skipped: 0**

### Actual package build result (executed)
Command:
```powershell
cd backend
mvn -DskipTests clean package
```
Result:
- **BUILD SUCCESS**

## 7. Known Limitations

- Phase D engines are available as Java classes/tests only; no REST execution endpoints yet (Phase E).
- No persistence wiring from engine outputs to result tables yet (Phase E).
- I/O and concurrency models are educational simulations (cycle/overhead models), not hardware-measured timings.
- IEEE 754 "exact decimal" reference uses Java `double` for comparison and can itself be an approximation for some decimal literals; float32 result/bit pattern is the primary IEEE 754 artifact.
- Random replacement is reproducible only when a seed is provided.

## 8. Remaining Work (Phase E / Phase F)

### Phase E (next, pending approval)
- Add DTOs/controllers/services to execute cache/VM/IEEE754/IO/concurrency simulations via REST.
- Validate requests and map engine results to API responses.
- Persist simulation runs and module result rows in MySQL tables.
- Extend metrics endpoints to expose real simulation-run aggregates/details.
- Add integration tests for new endpoints.

### Phase F (later, pending approval)
- Implement simulated passenger-operation endpoints (`/api/v1/client/*`) with strict simulated labeling.
- Keep all passenger operations synthetic (no real railway schedules/bookings/payments/PNR inventory).

## 9. Approval Gate

Phase D is complete for the approved scope. Development stopped here. No Phase E/F work started.
