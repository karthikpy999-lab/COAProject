package com.railcore.coa.dto.metrics;

import com.railcore.coa.entity.ModuleType;
import com.railcore.coa.entity.SimulationStatus;
import java.time.Instant;
import java.util.Map;

public class SimulationRunResponse {
    private Long id;
    private ModuleType moduleType;
    private Long configId;
    private SimulationStatus status;
    private boolean simulated;
    private Long seed;
    private String requestedBy;
    private String errorMessage;
    private Instant startedAt;
    private Instant completedAt;
    private Long durationMs;
    private Map<String, Object> resultSummary;

    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public ModuleType getModuleType() { return moduleType; } public void setModuleType(ModuleType moduleType) { this.moduleType = moduleType; }
    public Long getConfigId() { return configId; } public void setConfigId(Long configId) { this.configId = configId; }
    public SimulationStatus getStatus() { return status; } public void setStatus(SimulationStatus status) { this.status = status; }
    public boolean isSimulated() { return simulated; } public void setSimulated(boolean simulated) { this.simulated = simulated; }
    public Long getSeed() { return seed; } public void setSeed(Long seed) { this.seed = seed; }
    public String getRequestedBy() { return requestedBy; } public void setRequestedBy(String requestedBy) { this.requestedBy = requestedBy; }
    public String getErrorMessage() { return errorMessage; } public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    public Instant getStartedAt() { return startedAt; } public void setStartedAt(Instant startedAt) { this.startedAt = startedAt; }
    public Instant getCompletedAt() { return completedAt; } public void setCompletedAt(Instant completedAt) { this.completedAt = completedAt; }
    public Long getDurationMs() { return durationMs; } public void setDurationMs(Long durationMs) { this.durationMs = durationMs; }
    public Map<String, Object> getResultSummary() { return resultSummary; } public void setResultSummary(Map<String, Object> resultSummary) { this.resultSummary = resultSummary; }
}
