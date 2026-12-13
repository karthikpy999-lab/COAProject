# Backend Module Plan (Java / Spring Boot) — Proposed

## 1. Runtime (planned)
- Java 21, Spring Boot, Maven.
- Hosted on Ubuntu Server.
- MySQL only if persistence required.

## 2. Package/module structure (proposed)
```text
com.railcore
  api/            (controllers, request/response DTOs)
  config/         (CORS, app config, validation)
  domain/         (core models/enums)
  simulation/
    workload/
    cache/
    memory/
    vm/
    ieee754/
    io/
    dma/
    parallel/
    metrics/
  service/        (orchestration)
  repository/     (optional persistence)
  exception/      (error model/handlers)
```

## 3. Mandatory module designs

### 3.1 Synthetic Workload Generation
- **Purpose:** Generate realistic ticketing request mixes to drive simulations.
- **Inputs:** profile (read-heavy/write-heavy/mixed/burst), request count/rate, duration, seed, operation weights.
- **Params:** `seed`, `arrivalDistribution` (uniform/burst/poisson-like [proposal]), `readWriteRatio`.
- **Outputs:** ordered request stream/events with timestamps and operation type.
- **Metrics:** requests/sec, read/write mix, burst factor.

### 3.2 L1/L2 Cache and Main Memory
- **Purpose:** Model two-level cache hierarchy and main memory access.
- **Inputs:** memory references (from workload), cache config.
- **Params:** L1/L2 size, block/line size, associativity, hit/miss latencies, main memory latency.
- **Outputs:** per-access hit/miss level, total cycles/time.
- **Metrics:** L1/L2 hits/misses, hit ratios, miss penalty, AMAT.

### 3.3 Mapping Techniques
- **Purpose:** Support address mapping strategies.
- **Inputs:** address, cache config.
- **Params:** `DIRECT_MAPPED | SET_ASSOCIATIVE | FULLY_ASSOCIATIVE`, sets/ways.
- **Outputs:** index/tag/set selection, hit/miss decision.
- **Metrics:** conflict misses vs capacity (by comparison runs).

### 3.4 Replacement Policies
- **Purpose:** Choose victim line on miss.
- **Inputs:** set state, access trace.
- **Params:** `LRU | FIFO | RANDOM`, seed (for random).
- **Outputs:** evicted line (if any), updated metadata.
- **Metrics:** miss rate by policy.

### 3.5 Write Policies
- **Purpose:** Model write behaviour.
- **Inputs:** write reference, line state.
- **Params:** `WRITE_THROUGH | WRITE_BACK`, write-allocate/no-write-allocate (proposal, default write-allocate).
- **Outputs:** memory write count, dirty evictions.
- **Metrics:** write traffic, memory writes, stall cycles (modeled).

### 3.6 Virtual Memory, Page Tables, TLB
- **Purpose:** Model address translation and paging.
- **Inputs:** virtual address stream.
- **Params:** page size, virtual/physical memory size, frame count, TLB entries, TLB associativity (proposal).
- **Outputs:** translated physical address, TLB hit/miss, page fault.
- **Metrics:** TLB hit/miss rate, page faults, fault rate, effective access time.

### 3.7 Page Replacement
- **Purpose:** Evict pages on fault.
- **Inputs:** page reference stream, frame state.
- **Params:** `FIFO | LRU`.
- **Outputs:** victim page, fault count.
- **Metrics:** page faults, fault rate, Belady anomaly observation (educational note).

### 3.8 IEEE 754 Single-Precision Fare/Refund
- **Purpose:** Demonstrate IEEE 754 float32 representation and arithmetic effects.
- **Inputs:** base fare, taxes/fees, discount/refund percentage.
- **Params:** rounding mode (default IEEE 754 round-to-nearest-even as per Java float; documented).
- **Outputs:** binary32 fields (sign/exponent/mantissa), decimal value, computed fare/refund, rounding delta.
- **Metrics:** representation error/rounding difference (educational).

### 3.9 Programmed I/O and Interrupt-Driven I/O
- **Purpose:** Compare CPU involvement in I/O.
- **Inputs:** I/O request size/count.
- **Params:** CPU cycles per poll, interrupt overhead, service time.
- **Outputs:** completion timeline (modeled).
- **Metrics:** CPU busy/wait cycles, response time, throughput.

### 3.10 DMA (Burst and Cycle-Stealing)
- **Purpose:** Model DMA transfer modes.
- **Inputs:** transfer size, bus speed.
- **Params:** `BURST | CYCLE_STEALING`, burst length, steal interval.
- **Outputs:** transfer schedule (modeled).
- **Metrics:** bus occupancy, CPU stall/availability, transfer time.

### 3.11 Parallel Processing / Concurrent Requests
- **Purpose:** Model concurrent ticketing requests.
- **Inputs:** workload stream, worker/config.
- **Params:** worker count (simulated), queue size, scheduling (FIFO proposal).
- **Outputs:** per-request completion, queue stats.
- **Metrics:** throughput, avg/p95 latency (modeled), queue length, utilization.

### 3.12 Performance Evaluation and Graphs
- **Purpose:** Aggregate and compare runs.
- **Inputs:** run metrics.
- **Outputs:** comparison tables, chart-ready series.
- **Metrics:** all above; normalized comparisons.

### 3.13 Exception Handling and Invalid Configurations
- **Purpose:** Safe failure and clear feedback.
- **Inputs:** configs/requests.
- **Outputs:** structured errors.
- **Cases:** invalid sizes (non-positive/non-power-of-two where required), unknown enum, impossible mapping, empty workload, divide-by-zero/overflow guards, missing fields.

## 4. Validation rules (proposal)
- Cache size/block size > 0; block size power-of-two (configurable rule).
- Associativity compatible with mapping.
- TLB entries/page frames > 0.
- Latencies >= 0.
- Probabilities/weights sum rules documented.
- Seed integer optional.

## 5. Persistence (optional)
- If used: store scenarios, runs, metrics snapshots in MySQL.
- If not used: in-memory run store with exportable JSON.
