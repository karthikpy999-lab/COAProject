package com.railcore.coa.simulation.cache;

import com.railcore.coa.simulation.common.SimulationValidation;

public record CacheConfig(
        int cacheSizeBytes,
        int blockSizeBytes,
        int associativity,
        CacheMappingType mappingType,
        ReplacementPolicy replacementPolicy,
        WritePolicy writePolicy,
        int hitLatencyCycles,
        int missPenaltyCycles,
        Long randomSeed
) {
    public CacheConfig {
        SimulationValidation.requirePositive(cacheSizeBytes, "cacheSizeBytes");
        SimulationValidation.requirePositive(blockSizeBytes, "blockSizeBytes");
        SimulationValidation.requirePositive(associativity, "associativity");
        SimulationValidation.requireNotNull(mappingType, "mappingType");
        SimulationValidation.requireNotNull(replacementPolicy, "replacementPolicy");
        SimulationValidation.requireNotNull(writePolicy, "writePolicy");
        if (hitLatencyCycles < 0) throw new IllegalArgumentException("hitLatencyCycles must be >= 0");
        if (missPenaltyCycles < 0) throw new IllegalArgumentException("missPenaltyCycles must be >= 0");
        if (cacheSizeBytes % blockSizeBytes != 0) {
            throw new IllegalArgumentException("cacheSizeBytes must be a multiple of blockSizeBytes");
        }
        int lines = cacheSizeBytes / blockSizeBytes;
        if (mappingType == CacheMappingType.DIRECT_MAPPED) {
            if (associativity != 1) throw new IllegalArgumentException("direct-mapped cache requires associativity=1");
        } else if (mappingType == CacheMappingType.FULLY_ASSOCIATIVE) {
            if (associativity != lines) throw new IllegalArgumentException("fully associative cache requires associativity equal to number of lines");
        } else {
            if (lines % associativity != 0) throw new IllegalArgumentException("number of lines must be divisible by associativity");
        }
    }

    public int numLines() { return cacheSizeBytes / blockSizeBytes; }
    public int numSets() { return numLines() / associativity; }
}
