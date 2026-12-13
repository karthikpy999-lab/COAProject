package com.railcore.coa.dto.common;

import java.util.List;

public class ApiError {
    private String code;
    private String message;
    private List<FieldValidationError> details;

    public ApiError() {}

    public ApiError(String code, String message, List<FieldValidationError> details) {
        this.code = code;
        this.message = message;
        this.details = details;
    }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    public List<FieldValidationError> getDetails() { return details; }
    public void setDetails(List<FieldValidationError> details) { this.details = details; }
}
