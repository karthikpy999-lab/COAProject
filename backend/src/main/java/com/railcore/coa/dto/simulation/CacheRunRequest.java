package com.railcore.coa.dto.simulation;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public class CacheRunRequest {
    @NotBlank private String name;
    private String description;
    private Long configId;
    @Min(1) private int cacheSizeBytes = 64;
    @Min(1) private int blockSizeBytes = 16;
    @Min(1) private int associativity = 1;
    @NotBlank private String mappingType = "DIRECT_MAPPED";
    @NotBlank private String replacementPolicy = "LRU";
    @NotBlank private String writePolicy = "WRITE_THROUGH";
    @Min(0) private int hitLatencyCycles = 1;
    @Min(0) private int missPenaltyCycles = 10;
    private Long randomSeed;
    @NotNull private List<CacheAccessRequest> accesses;

    public String getName() { return name; } public void setName(String name) { this.name = name; }
    public String getDescription() { return description; } public void setDescription(String description) { this.description = description; }
    public Long getConfigId() { return configId; } public void setConfigId(Long configId) { this.configId = configId; }
    public int getCacheSizeBytes() { return cacheSizeBytes; } public void setCacheSizeBytes(int cacheSizeBytes) { this.cacheSizeBytes = cacheSizeBytes; }
    public int getBlockSizeBytes() { return blockSizeBytes; } public void setBlockSizeBytes(int blockSizeBytes) { this.blockSizeBytes = blockSizeBytes; }
    public int getAssociativity() { return associativity; } public void setAssociativity(int associativity) { this.associativity = associativity; }
    public String getMappingType() { return mappingType; } public void setMappingType(String mappingType) { this.mappingType = mappingType; }
    public String getReplacementPolicy() { return replacementPolicy; } public void setReplacementPolicy(String replacementPolicy) { this.replacementPolicy = replacementPolicy; }
    public String getWritePolicy() { return writePolicy; } public void setWritePolicy(String writePolicy) { this.writePolicy = writePolicy; }
    public int getHitLatencyCycles() { return hitLatencyCycles; } public void setHitLatencyCycles(int hitLatencyCycles) { this.hitLatencyCycles = hitLatencyCycles; }
    public int getMissPenaltyCycles() { return missPenaltyCycles; } public void setMissPenaltyCycles(int missPenaltyCycles) { this.missPenaltyCycles = missPenaltyCycles; }
    public Long getRandomSeed() { return randomSeed; } public void setRandomSeed(Long randomSeed) { this.randomSeed = randomSeed; }
    public List<CacheAccessRequest> getAccesses() { return accesses; } public void setAccesses(List<CacheAccessRequest> accesses) { this.accesses = accesses; }
}
