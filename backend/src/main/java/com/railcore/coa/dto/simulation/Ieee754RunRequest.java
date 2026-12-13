package com.railcore.coa.dto.simulation;
import jakarta.validation.constraints.NotBlank;
public class Ieee754RunRequest {
    @NotBlank private String name;
    private String description;
    private Long configId;
    @NotBlank private String operation = "ADD"; // ADD|SUBTRACT|MULTIPLY|ANALYZE
    private Double operandA;
    private Double operandB;
    public String getName() { return name; } public void setName(String name) { this.name = name; }
    public String getDescription() { return description; } public void setDescription(String description) { this.description = description; }
    public Long getConfigId() { return configId; } public void setConfigId(Long configId) { this.configId = configId; }
    public String getOperation() { return operation; } public void setOperation(String operation) { this.operation = operation; }
    public Double getOperandA() { return operandA; } public void setOperandA(Double operandA) { this.operandA = operandA; }
    public Double getOperandB() { return operandB; } public void setOperandB(Double operandB) { this.operandB = operandB; }
}
