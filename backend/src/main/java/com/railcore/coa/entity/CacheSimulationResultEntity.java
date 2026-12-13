package com.railcore.coa.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.math.BigDecimal;

@Entity
@Table(name = "cache_simulation_result")
public class CacheSimulationResultEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @OneToOne(fetch = FetchType.LAZY) @JoinColumn(name = "run_id", nullable = false, unique = true) private SimulationRunEntity run;
    @Column(name = "mapping_type", nullable = false, length = 30) private String mappingType;
    @Column(name = "replacement_policy", nullable = false, length = 20) private String replacementPolicy;
    @Column(name = "write_policy", nullable = false, length = 20) private String writePolicy;
    @Column(name = "l1_size_bytes", nullable = false) private int l1SizeBytes;
    @Column(name = "l2_size_bytes", nullable = false) private int l2SizeBytes;
    @Column(name = "block_size_bytes", nullable = false) private int blockSizeBytes;
    @Column(name = "total_accesses", nullable = false) private int totalAccesses;
    @Column(name = "l1_hits", nullable = false) private int l1Hits;
    @Column(name = "l1_misses", nullable = false) private int l1Misses;
    @Column(name = "l2_hits", nullable = false) private int l2Hits;
    @Column(name = "l2_misses", nullable = false) private int l2Misses;
    @Column(name = "l1_hit_ratio", nullable = false, precision = 8, scale = 6) private BigDecimal l1HitRatio;
    @Column(name = "l2_hit_ratio", nullable = false, precision = 8, scale = 6) private BigDecimal l2HitRatio;
    @Column(name = "global_hit_ratio", nullable = false, precision = 8, scale = 6) private BigDecimal globalHitRatio;
    @Column(name = "amat_cycles", nullable = false, precision = 12, scale = 4) private BigDecimal amatCycles;
    @Column(name = "memory_writes", nullable = false) private int memoryWrites;
    @JdbcTypeCode(SqlTypes.JSON) @Column(name = "notes_json", columnDefinition = "json") private String notesJson;
    public Long getId() { return id; } public SimulationRunEntity getRun() { return run; } public void setRun(SimulationRunEntity run) { this.run = run; }
    public String getMappingType() { return mappingType; } public void setMappingType(String mappingType) { this.mappingType = mappingType; }
    public String getReplacementPolicy() { return replacementPolicy; } public void setReplacementPolicy(String replacementPolicy) { this.replacementPolicy = replacementPolicy; }
    public String getWritePolicy() { return writePolicy; } public void setWritePolicy(String writePolicy) { this.writePolicy = writePolicy; }
    public int getL1SizeBytes() { return l1SizeBytes; } public void setL1SizeBytes(int l1SizeBytes) { this.l1SizeBytes = l1SizeBytes; }
    public int getL2SizeBytes() { return l2SizeBytes; } public void setL2SizeBytes(int l2SizeBytes) { this.l2SizeBytes = l2SizeBytes; }
    public int getBlockSizeBytes() { return blockSizeBytes; } public void setBlockSizeBytes(int blockSizeBytes) { this.blockSizeBytes = blockSizeBytes; }
    public int getTotalAccesses() { return totalAccesses; } public void setTotalAccesses(int totalAccesses) { this.totalAccesses = totalAccesses; }
    public int getL1Hits() { return l1Hits; } public void setL1Hits(int l1Hits) { this.l1Hits = l1Hits; }
    public int getL1Misses() { return l1Misses; } public void setL1Misses(int l1Misses) { this.l1Misses = l1Misses; }
    public int getL2Hits() { return l2Hits; } public void setL2Hits(int l2Hits) { this.l2Hits = l2Hits; }
    public int getL2Misses() { return l2Misses; } public void setL2Misses(int l2Misses) { this.l2Misses = l2Misses; }
    public BigDecimal getL1HitRatio() { return l1HitRatio; } public void setL1HitRatio(BigDecimal l1HitRatio) { this.l1HitRatio = l1HitRatio; }
    public BigDecimal getL2HitRatio() { return l2HitRatio; } public void setL2HitRatio(BigDecimal l2HitRatio) { this.l2HitRatio = l2HitRatio; }
    public BigDecimal getGlobalHitRatio() { return globalHitRatio; } public void setGlobalHitRatio(BigDecimal globalHitRatio) { this.globalHitRatio = globalHitRatio; }
    public BigDecimal getAmatCycles() { return amatCycles; } public void setAmatCycles(BigDecimal amatCycles) { this.amatCycles = amatCycles; }
    public int getMemoryWrites() { return memoryWrites; } public void setMemoryWrites(int memoryWrites) { this.memoryWrites = memoryWrites; }
    public String getNotesJson() { return notesJson; } public void setNotesJson(String notesJson) { this.notesJson = notesJson; }
}
