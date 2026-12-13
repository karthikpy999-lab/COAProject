# Report Outline (Planned)

## 1. Cover / Abstract
- Project title, team, guide, institution.
- Abstract summarizing problem, approach, modules, and expected outcomes.

## 2. Introduction
- Rail ticketing server workload characteristics.
- Need for COA-based performance evaluation.
- Objectives and scope.

## 3. System Architecture
- 3-client + 1 Ubuntu server + dashboard model.
- Component responsibilities and REST data flow.
- Real vs simulated distinction.

## 4. Module Implementation (per module)
For each: theory, design, config parameters, algorithm/model, test case, result.
- Workload generation
- Cache hierarchy (L1/L2/main)
- Mapping techniques
- Replacement policies
- Write policies
- Virtual memory/TLB/page replacement
- IEEE 754 fare/refund
- Programmed I/O & interrupt-driven I/O
- DMA burst & cycle-stealing
- Parallel processing
- Exception handling

## 5. Performance Evaluation
- Scenarios and configs.
- Tables/graphs: hit ratio, AMAT, page faults, latency, throughput, bus/CPU utilization.
- Comparative analysis.

## 6. Demos
- CircuitVerse (required in planning) — link/screenshots.
- CPUlator (required in planning) — steps/screenshots.
- Tinkercad — optional.

## 7. Testing & Validation
- Test cases, results, edge/invalid config handling.

## 8. Limitations & Future Work
- Simulation abstractions vs real hardware.
- Possible extensions (real perf counters, TLS, persistence, richer traces).

## 9. Conclusion
- What was learned about COA trade-offs for ticketing workloads.

## 10. References / Appendix
- Synopsis, textbooks/notes, tool links, API contract, config samples.
