package com.railcore.coa.dto.simulation;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
public class IoRunRequest {
    @NotBlank private String name;
    private String description;
    private Long configId;
    @NotBlank private String ioMode = "PROGRAMMED_IO";
    private String dmaMode;
    @Min(1) private int dataSizeBytes = 1024;
    @Min(1) private int bytesPerTransferUnit = 4;
    @Min(0) private int cyclesPerTransferUnit = 5;
    @Min(0) private int interruptServiceCycles = 20;
    @Min(0) private int interruptOverheadCyclesPerTransfer = 2;
    @Min(0) private int dmaSetupCycles = 50;
    @Min(1) private int dmaCyclesPerByte = 1;
    @Min(0) private int busArbitrationCyclesPerBurst = 1;
    @Min(0) private int cpuCyclesPerByteDuringCycleSteal = 0;
    public String getName() { return name; } public void setName(String name) { this.name = name; }
    public String getDescription() { return description; } public void setDescription(String description) { this.description = description; }
    public Long getConfigId() { return configId; } public void setConfigId(Long configId) { this.configId = configId; }
    public String getIoMode() { return ioMode; } public void setIoMode(String ioMode) { this.ioMode = ioMode; }
    public String getDmaMode() { return dmaMode; } public void setDmaMode(String dmaMode) { this.dmaMode = dmaMode; }
    public int getDataSizeBytes() { return dataSizeBytes; } public void setDataSizeBytes(int dataSizeBytes) { this.dataSizeBytes = dataSizeBytes; }
    public int getBytesPerTransferUnit() { return bytesPerTransferUnit; } public void setBytesPerTransferUnit(int bytesPerTransferUnit) { this.bytesPerTransferUnit = bytesPerTransferUnit; }
    public int getCyclesPerTransferUnit() { return cyclesPerTransferUnit; } public void setCyclesPerTransferUnit(int cyclesPerTransferUnit) { this.cyclesPerTransferUnit = cyclesPerTransferUnit; }
    public int getInterruptServiceCycles() { return interruptServiceCycles; } public void setInterruptServiceCycles(int interruptServiceCycles) { this.interruptServiceCycles = interruptServiceCycles; }
    public int getInterruptOverheadCyclesPerTransfer() { return interruptOverheadCyclesPerTransfer; } public void setInterruptOverheadCyclesPerTransfer(int interruptOverheadCyclesPerTransfer) { this.interruptOverheadCyclesPerTransfer = interruptOverheadCyclesPerTransfer; }
    public int getDmaSetupCycles() { return dmaSetupCycles; } public void setDmaSetupCycles(int dmaSetupCycles) { this.dmaSetupCycles = dmaSetupCycles; }
    public int getDmaCyclesPerByte() { return dmaCyclesPerByte; } public void setDmaCyclesPerByte(int dmaCyclesPerByte) { this.dmaCyclesPerByte = dmaCyclesPerByte; }
    public int getBusArbitrationCyclesPerBurst() { return busArbitrationCyclesPerBurst; } public void setBusArbitrationCyclesPerBurst(int busArbitrationCyclesPerBurst) { this.busArbitrationCyclesPerBurst = busArbitrationCyclesPerBurst; }
    public int getCpuCyclesPerByteDuringCycleSteal() { return cpuCyclesPerByteDuringCycleSteal; } public void setCpuCyclesPerByteDuringCycleSteal(int cpuCyclesPerByteDuringCycleSteal) { this.cpuCyclesPerByteDuringCycleSteal = cpuCyclesPerByteDuringCycleSteal; }
}
