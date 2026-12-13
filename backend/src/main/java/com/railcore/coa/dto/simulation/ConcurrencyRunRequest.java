package com.railcore.coa.dto.simulation;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
public class ConcurrencyRunRequest {
    @NotBlank private String name;
    private String description;
    private Long configId;
    @Min(1) private int workers = 4;
    @Min(0) private int schedulingOverheadCyclesPerTask = 2;
    @Min(0) private int contextSwitchCycles = 1;
    @NotNull private List<Integer> taskCycleCosts;
    public String getName() { return name; } public void setName(String name) { this.name = name; }
    public String getDescription() { return description; } public void setDescription(String description) { this.description = description; }
    public Long getConfigId() { return configId; } public void setConfigId(Long configId) { this.configId = configId; }
    public int getWorkers() { return workers; } public void setWorkers(int workers) { this.workers = workers; }
    public int getSchedulingOverheadCyclesPerTask() { return schedulingOverheadCyclesPerTask; } public void setSchedulingOverheadCyclesPerTask(int schedulingOverheadCyclesPerTask) { this.schedulingOverheadCyclesPerTask = schedulingOverheadCyclesPerTask; }
    public int getContextSwitchCycles() { return contextSwitchCycles; } public void setContextSwitchCycles(int contextSwitchCycles) { this.contextSwitchCycles = contextSwitchCycles; }
    public List<Integer> getTaskCycleCosts() { return taskCycleCosts; } public void setTaskCycleCosts(List<Integer> taskCycleCosts) { this.taskCycleCosts = taskCycleCosts; }
}
