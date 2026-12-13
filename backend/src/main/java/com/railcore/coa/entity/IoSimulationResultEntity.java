package com.railcore.coa.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.math.BigDecimal;

@Entity
@Table(name = "io_simulation_result")
public class IoSimulationResultEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @OneToOne(fetch = FetchType.LAZY) @JoinColumn(name = "run_id", nullable = false, unique = true) private SimulationRunEntity run;
    @Column(name = "io_mode", nullable = false, length = 30) private String ioMode;
    @Column(name = "dma_mode", length = 30) private String dmaMode;
    @Column(name = "data_size_bytes", nullable = false) private int dataSizeBytes;
    @Column(name = "cpu_busy_cycles", nullable = false) private long cpuBusyCycles;
    @Column(name = "cpu_idle_cycles", nullable = false) private long cpuIdleCycles;
    @Column(name = "bus_cycles", nullable = false) private long busCycles;
    @Column(name = "interrupt_count", nullable = false) private int interruptCount;
    @Column(name = "throughput_value", nullable = false, precision = 14, scale = 4) private BigDecimal throughputValue;
    @Column(name = "latency_cycles", nullable = false) private long latencyCycles;
    @JdbcTypeCode(SqlTypes.JSON) @Column(name = "notes_json", columnDefinition = "json") private String notesJson;
    public Long getId() { return id; } public SimulationRunEntity getRun() { return run; } public void setRun(SimulationRunEntity run) { this.run = run; }
    public String getIoMode() { return ioMode; } public void setIoMode(String ioMode) { this.ioMode = ioMode; }
    public String getDmaMode() { return dmaMode; } public void setDmaMode(String dmaMode) { this.dmaMode = dmaMode; }
    public int getDataSizeBytes() { return dataSizeBytes; } public void setDataSizeBytes(int dataSizeBytes) { this.dataSizeBytes = dataSizeBytes; }
    public long getCpuBusyCycles() { return cpuBusyCycles; } public void setCpuBusyCycles(long cpuBusyCycles) { this.cpuBusyCycles = cpuBusyCycles; }
    public long getCpuIdleCycles() { return cpuIdleCycles; } public void setCpuIdleCycles(long cpuIdleCycles) { this.cpuIdleCycles = cpuIdleCycles; }
    public long getBusCycles() { return busCycles; } public void setBusCycles(long busCycles) { this.busCycles = busCycles; }
    public int getInterruptCount() { return interruptCount; } public void setInterruptCount(int interruptCount) { this.interruptCount = interruptCount; }
    public BigDecimal getThroughputValue() { return throughputValue; } public void setThroughputValue(BigDecimal throughputValue) { this.throughputValue = throughputValue; }
    public long getLatencyCycles() { return latencyCycles; } public void setLatencyCycles(long latencyCycles) { this.latencyCycles = latencyCycles; }
    public String getNotesJson() { return notesJson; } public void setNotesJson(String notesJson) { this.notesJson = notesJson; }
}
