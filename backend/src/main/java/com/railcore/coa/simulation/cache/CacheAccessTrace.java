package com.railcore.coa.simulation.cache;

public record CacheAccessTrace(
        int index,
        int address,
        AccessType accessType,
        int setIndex,
        int tag,
        boolean hit,
        boolean eviction,
        boolean memoryWrite,
        String note
) {}
