# Project Overview — RAILCORE

## 1. Project identity
- **Name:** RAILCORE — COA Simulation Platform
- **Domain:** Computer Organization and Architecture (COA) PBL
- **Theme:** Simulation and evaluation of cache-memory hierarchy and interfacing for Indian rail ticketing servers
- **Nature:** Academic simulation platform (not a real booking system)

## 2. Problem statement (summary)
Indian rail ticketing workloads are bursty, read-heavy (search/availability/PNR) with critical writes (booking/refund). Server performance depends on memory hierarchy, cache behaviour, virtual memory, numeric representation, I/O strategy, and concurrency. RAILCORE simulates these COA mechanisms and exposes measurable metrics so students can evaluate design trade-offs.

## 3. Goals
- Provide a realistic-but-simulated rail ticketing workload to drive COA simulations.
- Simulate and compare cache mapping, replacement, write policies, VM/TLB, IEEE 754 arithmetic, programmed I/O, interrupt-driven I/O, DMA, and parallel request handling.
- Visualize metrics (hit/miss, AMAT, page faults, latency, throughput, bus/utilization) in a clear UI.
- Keep client, server-dashboard, and backend cleanly separated and API-driven.

## 4. Non-goals (Phase 0 / overall)
- No real IRCTC integration, no real payments, no real ticket issuance.
- No fake "live" simulation results in the UI before backend exists.
- No deployment or Ubuntu server changes in Phase 0.
- No claim of installed/configured tools unless verified.

## 5. Stakeholders / users
- **Student developer/operator:** configures and runs simulations, observes metrics.
- **Evaluator/instructor:** reviews COA correctness, design, and results.
- **Client user (simulated):** performs simulated rail operations from a client laptop.

## 6. Physical deployment model (planned)
- 3 physical Windows client laptops run the **client frontend**.
- 1 Ubuntu Server runs the **Java backend** (simulation engine + APIs).
- A Windows machine runs the **server dashboard** to monitor/control the Ubuntu server via APIs.
- All communication over REST APIs on the network (details in system design).

## 7. Deliverables (project-level, planned)
- Client frontend application (separate).
- Server dashboard application (separate).
- Java Spring Boot backend on Ubuntu.
- COA simulation modules (all mandatory items in brief).
- Documentation, test evidence, reports, and demo artifacts (CircuitVerse/CPUlator; Tinkercad optional).

## 8. Phase 0 outcome
A clean, reviewable foundation: folder structure, architecture, UI/UX design systems, module designs, frontend/backend plans, testing strategy, and project management artifacts. Existing files preserved; no existing project overwritten.
