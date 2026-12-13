package com.railcore.coa.simulation.io;

import com.railcore.coa.simulation.common.SimulationValidation;

public record IoSimulationConfig(
        IoMode mode,
        DmaMode dmaMode,
        int dataBytes,
        int bytesPerTransferUnit,
        int cyclesPerTransferUnit,
        int interruptServiceCycles,
        int interruptOverheadCyclesPerTransfer,
        int dmaSetupCycles,
        int dmaCyclesPerByte,
        int busArbitrationCyclesPerBurst,
        int cpuCyclesPerByteDuringCycleSteal
) {
    public IoSimulationConfig {
        SimulationValidation.requireNotNull(mode, "mode");
        SimulationValidation.requirePositive(dataBytes, "dataBytes");
        SimulationValidation.requirePositive(bytesPerTransferUnit, "bytesPerTransferUnit");
        if (mode != IoMode.DMA) {
            SimulationValidation.requirePositive(cyclesPerTransferUnit, "cyclesPerTransferUnit");
        } else if (cyclesPerTransferUnit < 0) {
            throw new IllegalArgumentException("cyclesPerTransferUnit must be >= 0");
        }
        SimulationValidation.requireNonNegative(interruptServiceCycles, "interruptServiceCycles");
        SimulationValidation.requireNonNegative(interruptOverheadCyclesPerTransfer, "interruptOverheadCyclesPerTransfer");
        SimulationValidation.requireNonNegative(dmaSetupCycles, "dmaSetupCycles");
        SimulationValidation.requirePositive(dmaCyclesPerByte, "dmaCyclesPerByte");
        SimulationValidation.requireNonNegative(busArbitrationCyclesPerBurst, "busArbitrationCyclesPerBurst");
        SimulationValidation.requireNonNegative(cpuCyclesPerByteDuringCycleSteal, "cpuCyclesPerByteDuringCycleSteal");
        if (mode == IoMode.DMA && dmaMode == null) {
            throw new IllegalArgumentException("dmaMode is required when mode is DMA");
        }
    }

    public static IoSimulationConfig programmedIo(int dataBytes, int bytesPerUnit, int cyclesPerUnit) {
        return new IoSimulationConfig(IoMode.PROGRAMMED_IO, null, dataBytes, bytesPerUnit, cyclesPerUnit, 0, 0, 0, 1, 0, 0);
    }

    public static IoSimulationConfig interruptDriven(int dataBytes, int bytesPerUnit, int cyclesPerUnit, int interruptServiceCycles, int overheadPerTransfer) {
        return new IoSimulationConfig(IoMode.INTERRUPT_DRIVEN, null, dataBytes, bytesPerUnit, cyclesPerUnit, interruptServiceCycles, overheadPerTransfer, 0, 1, 0, 0);
    }

    public static IoSimulationConfig dma(int dataBytes, DmaMode dmaMode, int dmaSetupCycles, int dmaCyclesPerByte, int busArbitrationCyclesPerBurst, int cpuCyclesPerByteDuringCycleSteal) {
        return new IoSimulationConfig(IoMode.DMA, dmaMode, dataBytes, 1, 0, 0, 0, dmaSetupCycles, dmaCyclesPerByte, busArbitrationCyclesPerBurst, cpuCyclesPerByteDuringCycleSteal);
    }
}
