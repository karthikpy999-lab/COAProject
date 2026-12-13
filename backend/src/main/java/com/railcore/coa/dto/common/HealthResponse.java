package com.railcore.coa.dto.common;

import java.time.Instant;
import java.util.Map;

public class HealthResponse {
    private String status;
    private String application;
    private String version;
    private boolean databaseConnected;
    private Instant timestamp;
    private Map<String, String> notes;

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getApplication() { return application; }
    public void setApplication(String application) { this.application = application; }
    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }
    public boolean isDatabaseConnected() { return databaseConnected; }
    public void setDatabaseConnected(boolean databaseConnected) { this.databaseConnected = databaseConnected; }
    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }
    public Map<String, String> getNotes() { return notes; }
    public void setNotes(Map<String, String> notes) { this.notes = notes; }
}
