package com.railcore.coa.simulation.concurrency;

public record ConcurrencyComparisonResult(
        ConcurrencyConfig config,
        ConcurrencyWorkload workload,
        ExecutionModeResult sequential,
        ExecutionModeResult parallel,
        double speedup,
        double efficiencyPercent,
        long cycleSavings,
        String note
) {}
