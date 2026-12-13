package com.railcore.coa.dto.config;

import com.railcore.coa.entity.ModuleType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Map;

public class SimulationConfigRequest {
    @NotBlank
    @Size(max = 120)
    private String name;

    @NotNull
    private ModuleType moduleType;

    @Size(max = 500)
    private String description;

    @NotNull
    private Map<String, Object> config;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public ModuleType getModuleType() { return moduleType; }
    public void setModuleType(ModuleType moduleType) { this.moduleType = moduleType; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Map<String, Object> getConfig() { return config; }
    public void setConfig(Map<String, Object> config) { this.config = config; }
}
