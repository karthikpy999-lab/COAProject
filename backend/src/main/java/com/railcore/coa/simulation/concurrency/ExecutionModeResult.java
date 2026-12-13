package com.railcore.coa.simulation.concurrency;

import java.util.List;

public record ExecutionModeResult(
        String mode,
        int workersUsed,
        int taskCount,
        long totalTaskCycles,
        long overheadCycles,
        long totalSimulatedCycles,
        long makespanCycles,
        double throughputTasksPer1000Cycles,
        double avgTaskCompletionCycles,
        List<Long> workerLoads,
        int completedTasks
) {
    public ExecutionModeResult {
        workerLoads = workerLoads == null ? List.of() : List.copyOf(workerLoads);
    }
}
