package com.railcore.coa.simulation.io;

import java.util.List;

public record IoSimulationResult(
        IoSimulationConfig config,
        long totalDataBytes,
        long transferUnits,
        long cpuBusyCycles,
        long cpuIdleCycles,
        long busCycles,
        long interruptCount,
        long totalCycles,
        double cpuUtilizationPercent,
        double throughputBytesPerCycle,
        List<String> steps,
        String note
) {
    public IoSimulationResult {
        steps = steps == null ? List.of() : List.copyOf(steps);
    }
}
