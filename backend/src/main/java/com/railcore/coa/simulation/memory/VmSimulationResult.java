package com.railcore.coa.simulation.memory;

import java.util.List;

public record VmSimulationResult(
        VmConfig config,
        int totalReferences,
        int tlbHits,
        int tlbMisses,
        int pageFaults,
        int pageHits,
        double tlbHitRatio,
        double pageFaultRate,
        double pageHitRatio,
        double effectiveAccessTimeNs,
        List<VmAccessTrace> trace
) {
    public VmSimulationResult {
        trace = trace == null ? List.of() : List.copyOf(trace);
    }
}
