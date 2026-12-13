package com.railcore.coa.simulation.concurrency;

import com.railcore.coa.simulation.common.SimulationValidation;

public record ConcurrencyConfig(
        int workers,
        int schedulingOverheadCyclesPerTask,
        int contextSwitchCycles
) {
    public ConcurrencyConfig {
        SimulationValidation.requirePositive(workers, "workers");
        SimulationValidation.requireNonNegative(schedulingOverheadCyclesPerTask, "schedulingOverheadCyclesPerTask");
        SimulationValidation.requireNonNegative(contextSwitchCycles, "contextSwitchCycles");
    }

    public static ConcurrencyConfig of(int workers) {
        return new ConcurrencyConfig(workers, 0, 0);
    }
}
