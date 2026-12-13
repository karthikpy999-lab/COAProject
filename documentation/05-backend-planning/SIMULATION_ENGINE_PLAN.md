# Simulation Engine Plan

## 1. Design goal
A deterministic, testable Java simulation engine that models COA behaviours and returns structured metrics. It is not a real rail reservation system.

## 2. Execution model
```text
ScenarioConfig + WorkloadSpec
        -> WorkloadGenerator (RequestEvent stream)
        -> RequestProcessor (classifies operation)
        -> COA simulators (cache/VM/IO/DMA/parallel as enabled)
        -> MetricsCollector
        -> SimulationResult (summary + timeseries + trace samples)
```

## 3. Core domain objects (proposed)
- `SimulationScenario` — id, name, config, seed.
- `WorkloadSpec` — profile, counts/rate, operation mix.
- `RequestEvent` — timestamp, type (SEARCH/AVAILABILITY/BOOK/PNR/REFUND), payload key.
- `MemoryReference` — address/region, read/write.
- `CacheConfig` / `VmConfig` / `IoConfig` / `DmaConfig` / `ParallelConfig`.
- `SimulationResult` — runId, status, config echo, metrics, series, events.

## 4. Cache simulation approach
- Address/reference abstraction: map request types/keys to memory regions (instruction/data/queue/seat-map/booking-record) to generate reference patterns (educational abstraction; documented).
- L1 checked first, then L2, then main memory.
- Track tags/index/offset per mapping mode.
- Maintain replacement metadata (LRU stack/timestamps, FIFO queue, RNG).
- Write-through: update memory on write; write-back: mark dirty, write on eviction.

## 5. VM/TLB approach
- Virtual page number + offset.
- TLB lookup then page table.
- On fault: page replacement (FIFO/LRU), frame update, fault counter.
- Effective Access Time computed from configured/modeled latencies.

## 6. I/O & DMA approach
- Modeled timelines (not OS-level device drivers).
- Programmed I/O: CPU busy-wait cost per transfer unit.
- Interrupt-driven: CPU setup + interrupt overhead per chunk.
- DMA burst: CPU blocked during burst window (model).
- DMA cycle-stealing: CPU interleaved; slower transfer, less blocking.

## 7. Parallel/concurrency approach
- Simulated worker pool/queue processing request events.
- Compare single vs multiple workers (simulated cores/workers) under same workload.
- Explicitly label as simulated concurrency model.

## 8. Metrics (minimum)
- Cache: accesses, L1 hits/misses, L2 hits/misses, hit ratios, AMAT.
- VM: accesses, TLB hits/misses, page faults, EAT.
- I/O/DMA: transfer time, CPU busy/wait %, bus utilization (modeled).
- Parallel: throughput, avg/worst latency (modeled), queue length.
- IEEE 754: input, float32 bit pattern, stored value, rounded result, delta.

## 9. Reproducibility & testing
- Seeded RNG for RANDOM replacement and bursty workloads.
- Unit tests for each policy/mapping calculation.
- Golden scenarios for known cache/page replacement examples.

## 10. Safety/validation
- Central config validator.
- No infinite loops; bounded workload sizes.
- Clear exceptions mapped to API error responses.
