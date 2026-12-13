package com.railcore.coa.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.math.BigDecimal;

@Entity
@Table(name = "concurrency_simulation_result")
public class ConcurrencySimulationResultEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @OneToOne(fetch = FetchType.LAZY) @JoinColumn(name = "run_id", nullable = false, unique = true) private SimulationRunEntity run;
    @Column(name = "worker_count", nullable = false) private int workerCount;
    @Column(name = "request_count", nullable = false) private int requestCount;
    @Column(name = "workload_profile", nullable = false, length = 30) private String workloadProfile;
    @Column(name = "avg_latency_ms_model", nullable = false, precision = 14, scale = 4) private BigDecimal avgLatencyMsModel;
    @Column(name = "p95_latency_ms_model", precision = 14, scale = 4) private BigDecimal p95LatencyMsModel;
    @Column(name = "throughput_rps_model", nullable = false, precision = 14, scale = 4) private BigDecimal throughputRpsModel;
    @Column(name = "queue_max", nullable = false) private int queueMax;
    @Column(name = "contention_events", nullable = false) private int contentionEvents;
    @JdbcTypeCode(SqlTypes.JSON) @Column(name = "notes_json", columnDefinition = "json") private String notesJson;
    public Long getId() { return id; } public SimulationRunEntity getRun() { return run; } public void setRun(SimulationRunEntity run) { this.run = run; }
    public int getWorkerCount() { return workerCount; } public void setWorkerCount(int workerCount) { this.workerCount = workerCount; }
    public int getRequestCount() { return requestCount; } public void setRequestCount(int requestCount) { this.requestCount = requestCount; }
    public String getWorkloadProfile() { return workloadProfile; } public void setWorkloadProfile(String workloadProfile) { this.workloadProfile = workloadProfile; }
    public BigDecimal getAvgLatencyMsModel() { return avgLatencyMsModel; } public void setAvgLatencyMsModel(BigDecimal avgLatencyMsModel) { this.avgLatencyMsModel = avgLatencyMsModel; }
    public BigDecimal getP95LatencyMsModel() { return p95LatencyMsModel; } public void setP95LatencyMsModel(BigDecimal p95LatencyMsModel) { this.p95LatencyMsModel = p95LatencyMsModel; }
    public BigDecimal getThroughputRpsModel() { return throughputRpsModel; } public void setThroughputRpsModel(BigDecimal throughputRpsModel) { this.throughputRpsModel = throughputRpsModel; }
    public int getQueueMax() { return queueMax; } public void setQueueMax(int queueMax) { this.queueMax = queueMax; }
    public int getContentionEvents() { return contentionEvents; } public void setContentionEvents(int contentionEvents) { this.contentionEvents = contentionEvents; }
    public String getNotesJson() { return notesJson; } public void setNotesJson(String notesJson) { this.notesJson = notesJson; }
}
