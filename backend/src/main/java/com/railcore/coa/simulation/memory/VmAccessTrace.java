package com.railcore.coa.simulation.memory;

public record VmAccessTrace(
        int index,
        int virtualAddress,
        int pageNumber,
        int offset,
        boolean tlbHit,
        boolean pageFault,
        Integer frameNumber,
        Integer physicalAddress,
        String note
) {}
