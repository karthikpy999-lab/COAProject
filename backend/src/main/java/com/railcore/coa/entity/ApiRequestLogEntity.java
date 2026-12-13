package com.railcore.coa.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.Instant;

@Entity
@Table(name = "api_request_log")
public class ApiRequestLogEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(nullable = false, length = 200) private String endpoint;
    @Column(name = "http_method", nullable = false, length = 10) private String httpMethod;
    @Column(name = "simulated_operation", length = 60) private String simulatedOperation;
    @Column(name = "client_id", length = 80) private String clientId;
    @Column(name = "status_code", nullable = false) private int statusCode;
    @Column(name = "duration_ms", nullable = false) private long durationMs;
    @JdbcTypeCode(SqlTypes.JSON) @Column(name = "summary_json", columnDefinition = "json") private String summaryJson;
    @Column(name = "created_at", nullable = false) private Instant createdAt;
    @PrePersist void onCreate() { if (createdAt == null) createdAt = Instant.now(); }
    public Long getId() { return id; }
    public String getEndpoint() { return endpoint; } public void setEndpoint(String endpoint) { this.endpoint = endpoint; }
    public String getHttpMethod() { return httpMethod; } public void setHttpMethod(String httpMethod) { this.httpMethod = httpMethod; }
    public String getSimulatedOperation() { return simulatedOperation; } public void setSimulatedOperation(String simulatedOperation) { this.simulatedOperation = simulatedOperation; }
    public String getClientId() { return clientId; } public void setClientId(String clientId) { this.clientId = clientId; }
    public int getStatusCode() { return statusCode; } public void setStatusCode(int statusCode) { this.statusCode = statusCode; }
    public long getDurationMs() { return durationMs; } public void setDurationMs(long durationMs) { this.durationMs = durationMs; }
    public String getSummaryJson() { return summaryJson; } public void setSummaryJson(String summaryJson) { this.summaryJson = summaryJson; }
    public Instant getCreatedAt() { return createdAt; }
}
