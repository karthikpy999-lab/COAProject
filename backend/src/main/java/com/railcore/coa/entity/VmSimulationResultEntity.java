package com.railcore.coa.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.math.BigDecimal;

@Entity
@Table(name = "vm_simulation_result")
public class VmSimulationResultEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @OneToOne(fetch = FetchType.LAZY) @JoinColumn(name = "run_id", nullable = false, unique = true) private SimulationRunEntity run;
    @Column(name = "page_size_bytes", nullable = false) private int pageSizeBytes;
    @Column(name = "tlb_entries", nullable = false) private int tlbEntries;
    @Column(name = "frame_count", nullable = false) private int frameCount;
    @Column(name = "page_replacement_policy", nullable = false, length = 20) private String pageReplacementPolicy;
    @Column(name = "total_references", nullable = false) private int totalReferences;
    @Column(name = "tlb_hits", nullable = false) private int tlbHits;
    @Column(name = "tlb_misses", nullable = false) private int tlbMisses;
    @Column(name = "page_faults", nullable = false) private int pageFaults;
    @Column(name = "tlb_hit_ratio", nullable = false, precision = 8, scale = 6) private BigDecimal tlbHitRatio;
    @Column(name = "page_fault_rate", nullable = false, precision = 8, scale = 6) private BigDecimal pageFaultRate;
    @Column(name = "eat_ns", nullable = false, precision = 12, scale = 4) private BigDecimal eatNs;
    @JdbcTypeCode(SqlTypes.JSON) @Column(name = "notes_json", columnDefinition = "json") private String notesJson;
    public Long getId() { return id; } public SimulationRunEntity getRun() { return run; } public void setRun(SimulationRunEntity run) { this.run = run; }
    public int getPageSizeBytes() { return pageSizeBytes; } public void setPageSizeBytes(int pageSizeBytes) { this.pageSizeBytes = pageSizeBytes; }
    public int getTlbEntries() { return tlbEntries; } public void setTlbEntries(int tlbEntries) { this.tlbEntries = tlbEntries; }
    public int getFrameCount() { return frameCount; } public void setFrameCount(int frameCount) { this.frameCount = frameCount; }
    public String getPageReplacementPolicy() { return pageReplacementPolicy; } public void setPageReplacementPolicy(String pageReplacementPolicy) { this.pageReplacementPolicy = pageReplacementPolicy; }
    public int getTotalReferences() { return totalReferences; } public void setTotalReferences(int totalReferences) { this.totalReferences = totalReferences; }
    public int getTlbHits() { return tlbHits; } public void setTlbHits(int tlbHits) { this.tlbHits = tlbHits; }
    public int getTlbMisses() { return tlbMisses; } public void setTlbMisses(int tlbMisses) { this.tlbMisses = tlbMisses; }
    public int getPageFaults() { return pageFaults; } public void setPageFaults(int pageFaults) { this.pageFaults = pageFaults; }
    public BigDecimal getTlbHitRatio() { return tlbHitRatio; } public void setTlbHitRatio(BigDecimal tlbHitRatio) { this.tlbHitRatio = tlbHitRatio; }
    public BigDecimal getPageFaultRate() { return pageFaultRate; } public void setPageFaultRate(BigDecimal pageFaultRate) { this.pageFaultRate = pageFaultRate; }
    public BigDecimal getEatNs() { return eatNs; } public void setEatNs(BigDecimal eatNs) { this.eatNs = eatNs; }
    public String getNotesJson() { return notesJson; } public void setNotesJson(String notesJson) { this.notesJson = notesJson; }
}
