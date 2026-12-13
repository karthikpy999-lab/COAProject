package com.railcore.coa.dto.simulation;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
public class CacheAccessRequest {
    @Min(0) private int address;
    @NotBlank private String type = "READ";
    public int getAddress() { return address; } public void setAddress(int address) { this.address = address; }
    public String getType() { return type; } public void setType(String type) { this.type = type; }
}
