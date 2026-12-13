package com.railcore.coa.dto.simulation;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
public class VmRunRequest {
    @NotBlank private String name;
    private String description;
    private Long configId;
    @Min(2) private int pageSizeBytes = 16;
    @Min(1) private int frameCount = 4;
    @Min(1) private int tlbEntries = 2;
    @NotBlank private String pageReplacementPolicy = "LRU";
    @NotBlank private String tlbReplacementPolicy = "LRU";
    @Min(0) private int tlbHitLatencyNs = 1;
    @Min(0) private int memoryAccessLatencyNs = 100;
    @Min(0) private int pageFaultPenaltyNs = 100000;
    @NotNull private List<Integer> virtualAddresses;
    public String getName() { return name; } public void setName(String name) { this.name = name; }
    public String getDescription() { return description; } public void setDescription(String description) { this.description = description; }
    public Long getConfigId() { return configId; } public void setConfigId(Long configId) { this.configId = configId; }
    public int getPageSizeBytes() { return pageSizeBytes; } public void setPageSizeBytes(int pageSizeBytes) { this.pageSizeBytes = pageSizeBytes; }
    public int getFrameCount() { return frameCount; } public void setFrameCount(int frameCount) { this.frameCount = frameCount; }
    public int getTlbEntries() { return tlbEntries; } public void setTlbEntries(int tlbEntries) { this.tlbEntries = tlbEntries; }
    public String getPageReplacementPolicy() { return pageReplacementPolicy; } public void setPageReplacementPolicy(String pageReplacementPolicy) { this.pageReplacementPolicy = pageReplacementPolicy; }
    public String getTlbReplacementPolicy() { return tlbReplacementPolicy; } public void setTlbReplacementPolicy(String tlbReplacementPolicy) { this.tlbReplacementPolicy = tlbReplacementPolicy; }
    public int getTlbHitLatencyNs() { return tlbHitLatencyNs; } public void setTlbHitLatencyNs(int tlbHitLatencyNs) { this.tlbHitLatencyNs = tlbHitLatencyNs; }
    public int getMemoryAccessLatencyNs() { return memoryAccessLatencyNs; } public void setMemoryAccessLatencyNs(int memoryAccessLatencyNs) { this.memoryAccessLatencyNs = memoryAccessLatencyNs; }
    public int getPageFaultPenaltyNs() { return pageFaultPenaltyNs; } public void setPageFaultPenaltyNs(int pageFaultPenaltyNs) { this.pageFaultPenaltyNs = pageFaultPenaltyNs; }
    public List<Integer> getVirtualAddresses() { return virtualAddresses; } public void setVirtualAddresses(List<Integer> virtualAddresses) { this.virtualAddresses = virtualAddresses; }
}
