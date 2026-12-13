package com.railcore.coa.dto.common;

import java.time.Instant;

public class ApiResponse<T> {
    private boolean success;
    private boolean simulated;
    private T data;
    private ApiError error;
    private Instant timestamp;
    private String path;

    public ApiResponse() {}

    private ApiResponse(boolean success, boolean simulated, T data, ApiError error, String path) {
        this.success = success;
        this.simulated = simulated;
        this.data = data;
        this.error = error;
        this.timestamp = Instant.now();
        this.path = path;
    }

    public static <T> ApiResponse<T> ok(T data, boolean simulated, String path) {
        return new ApiResponse<>(true, simulated, data, null, path);
    }

    public static <T> ApiResponse<T> error(ApiError error, String path) {
        return new ApiResponse<>(false, false, null, error, path);
    }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    public boolean isSimulated() { return simulated; }
    public void setSimulated(boolean simulated) { this.simulated = simulated; }
    public T getData() { return data; }
    public void setData(T data) { this.data = data; }
    public ApiError getError() { return error; }
    public void setError(ApiError error) { this.error = error; }
    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }
    public String getPath() { return path; }
    public void setPath(String path) { this.path = path; }
}
