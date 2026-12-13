package com.railcore.coa.simulation.concurrency;

import com.railcore.coa.simulation.common.SimulationValidation;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class ConcurrencySimulator {

    public ConcurrencyComparisonResult compare(ConcurrencyConfig config, ConcurrencyWorkload workload) {
        SimulationValidation.requireNotNull(config, "config");
        SimulationValidation.requireNotNull(workload, "workload");

        ExecutionModeResult sequential = runSequential(config, workload);
        ExecutionModeResult parallel = runParallel(config, workload);

        double speedup = parallel.makespanCycles() == 0 ? 0.0 : (double) sequential.makespanCycles() / parallel.makespanCycles();
        double efficiency = (config.workers() == 0) ? 0.0 : (speedup / config.workers()) * 100.0;
        long savings = sequential.makespanCycles() - parallel.makespanCycles();
        String note = "Simulated parallelism for academic COA study. Cycles/time are modelled metrics, not measured physical CPU cycles.";
        return new ConcurrencyComparisonResult(config, workload, sequential, parallel, round(speedup), round(efficiency), savings, note);
    }

    public ExecutionModeResult runSequential(ConcurrencyConfig config, ConcurrencyWorkload workload) {
        SimulationValidation.requireNotNull(config, "config");
        SimulationValidation.requireNotNull(workload, "workload");
        long taskCycles = workload.totalCycles();
        long overhead = (long) workload.taskCount() * config.schedulingOverheadCyclesPerTask();
        long total = taskCycles + overhead;
        long makespan = total;
        double throughput = makespan == 0 ? 0.0 : (workload.taskCount() * 1000.0) / makespan;
        double avgCompletion = workload.taskCount() == 0 ? 0.0 : (double) makespan / workload.taskCount();
        return new ExecutionModeResult("SEQUENTIAL", 1, workload.taskCount(), taskCycles, overhead, total, makespan,
                round(throughput), round(avgCompletion), List.of(makespan), workload.taskCount());
    }

    public ExecutionModeResult runParallel(ConcurrencyConfig config, ConcurrencyWorkload workload) {
        SimulationValidation.requireNotNull(config, "config");
        SimulationValidation.requireNotNull(workload, "workload");

        int workers = Math.max(1, config.workers());
        PriorityQueue<Long> heap = new PriorityQueue<>();
        for (int i = 0; i < workers; i++) heap.add(0L);
        long[] loads = new long[workers];
        long overhead = 0;

        // Deterministic assignment: shortest-worker-first (list scheduling heuristic) in task order.
        for (int i = 0; i < workload.taskCycleCosts().size(); i++) {
            int task = workload.taskCycleCosts().get(i);
            long current = heap.poll();
            // Find which worker had this load (first match). Keep stable by scanning.
            int workerIndex = findWorkerWithLoad(loads, current);
            long extra = config.schedulingOverheadCyclesPerTask();
            if (loads[workerIndex] > 0) extra += config.contextSwitchCycles();
            overhead += extra;
            loads[workerIndex] = current + task + extra;
            heap.add(loads[workerIndex]);
        }

        long makespan = 0;
        for (long l : loads) makespan = Math.max(makespan, l);
        long taskCycles = workload.totalCycles();
        long total = taskCycles + overhead;
        double throughput = makespan == 0 ? 0.0 : (workload.taskCount() * 1000.0) / makespan;
        double avgCompletion = workload.taskCount() == 0 ? 0.0 : (double) makespan / workload.taskCount(); // simplified model

        // Real Java concurrency execution to validate thread-safe processing of the same workload.
        int completed = executeConcurrently(workers, workload);

        List<Long> workerLoads = new ArrayList<>(loads.length);
        for (long l : loads) workerLoads.add(l);
        return new ExecutionModeResult("PARALLEL", workers, workload.taskCount(), taskCycles, overhead, total, makespan,
                round(throughput), round(avgCompletion), workerLoads, completed);
    }

    private int executeConcurrently(int workers, ConcurrencyWorkload workload) {
        ExecutorService pool = Executors.newFixedThreadPool(workers);
        AtomicInteger counter = new AtomicInteger(0);
        List<Callable<Integer>> tasks = new ArrayList<>();
        for (int cost : workload.taskCycleCosts()) {
            tasks.add(() -> {
                // deterministic tiny computation to represent work; no shared mutable state besides atomic counter
                int x = cost;
                x = (x * 31) ^ 7;
                if (x != Integer.MIN_VALUE) {
                    counter.incrementAndGet();
                }
                return x;
            });
        }
        try {
            List<Future<Integer>> futures = pool.invokeAll(tasks);
            for (Future<Integer> f : futures) {
                f.get();
            }
        } catch (Exception e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Parallel execution failed", e);
        } finally {
            pool.shutdown();
            try {
                pool.awaitTermination(5, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        return counter.get();
    }

    private int findWorkerWithLoad(long[] loads, long target) {
        for (int i = 0; i < loads.length; i++) {
            if (loads[i] == target) return i;
        }
        return 0;
    }

    private static double round(double v) { return Math.round(v * 1_000_000d) / 1_000_000d; }
}
