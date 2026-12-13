package com.railcore.coa.simulation.memory;

import com.railcore.coa.simulation.common.SimulationValidation;

public record VmConfig(
        int pageSizeBytes,
        int frameCount,
        int tlbEntries,
        PageReplacementPolicy pageReplacementPolicy,
        PageReplacementPolicy tlbReplacementPolicy,
        int tlbHitLatencyNs,
        int memoryAccessLatencyNs,
        int pageFaultPenaltyNs
) {
    public VmConfig {
        SimulationValidation.requirePowerOfTwo(pageSizeBytes, "pageSizeBytes");
        SimulationValidation.requirePositive(frameCount, "frameCount");
        SimulationValidation.requirePositive(tlbEntries, "tlbEntries");
        SimulationValidation.requireNotNull(pageReplacementPolicy, "pageReplacementPolicy");
        SimulationValidation.requireNotNull(tlbReplacementPolicy, "tlbReplacementPolicy");
        if (tlbHitLatencyNs < 0) throw new IllegalArgumentException("tlbHitLatencyNs must be >= 0");
        if (memoryAccessLatencyNs < 0) throw new IllegalArgumentException("memoryAccessLatencyNs must be >= 0");
        if (pageFaultPenaltyNs < 0) throw new IllegalArgumentException("pageFaultPenaltyNs must be >= 0");
    }
}
