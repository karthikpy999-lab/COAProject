package com.railcore.coa.simulation.cache;

import java.util.List;

public record CacheSimulationResult(
        CacheConfig config,
        int totalAccesses,
        int reads,
        int writes,
        int hits,
        int misses,
        int memoryWrites,
        int evictions,
        double hitRatio,
        double missRatio,
        double amatCycles,
        List<CacheAccessTrace> trace
) {
    public CacheSimulationResult {
        trace = trace == null ? List.of() : List.copyOf(trace);
    }
}
