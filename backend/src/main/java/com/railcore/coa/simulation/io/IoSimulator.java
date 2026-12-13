package com.railcore.coa.simulation.io;

import com.railcore.coa.simulation.common.SimulationValidation;

import java.util.ArrayList;
import java.util.List;

public class IoSimulator {

    public IoSimulationResult simulate(IoSimulationConfig config) {
        SimulationValidation.requireNotNull(config, "config");
        long units = (long) Math.ceil((double) config.dataBytes() / config.bytesPerTransferUnit());
        long cpuBusy;
        long cpuIdle;
        long busCycles;
        long interrupts;
        long total;
        List<String> steps = new ArrayList<>();
        steps.add("Simulating I/O mode=" + config.mode() + (config.dmaMode() == null ? "" : ", dmaMode=" + config.dmaMode()));
        steps.add("Data size=" + config.dataBytes() + " bytes, transfer units=" + units + " (bytesPerUnit=" + config.bytesPerTransferUnit() + ")");

        switch (config.mode()) {
            case PROGRAMMED_IO -> {
                cpuBusy = units * config.cyclesPerTransferUnit();
                busCycles = cpuBusy;
                cpuIdle = 0;
                interrupts = 0;
                total = cpuBusy;
                steps.add("Programmed I/O: CPU polls/controls each transfer unit; CPU remains busy for transfer.");
                steps.add("CPU busy cycles = units * cyclesPerTransferUnit = " + units + " * " + config.cyclesPerTransferUnit() + " = " + cpuBusy);
            }
            case INTERRUPT_DRIVEN -> {
                long deviceTransferCycles = units * config.cyclesPerTransferUnit();
                interrupts = units;
                cpuBusy = (units * config.interruptOverheadCyclesPerTransfer()) + (interrupts * config.interruptServiceCycles());
                busCycles = deviceTransferCycles;
                cpuIdle = deviceTransferCycles; // CPU can do other work while device transfers; modelled simplification
                total = deviceTransferCycles + cpuBusy;
                steps.add("Interrupt-driven I/O: device transfers data; CPU handles setup/interrupt service per transfer.");
                steps.add("Device transfer cycles (I/O bus/device timeline) = " + deviceTransferCycles);
                steps.add("CPU busy cycles = (units * overheadPerTransfer) + (interrupts * interruptServiceCycles) = (" + units + " * " + config.interruptOverheadCyclesPerTransfer() + ") + (" + interrupts + " * " + config.interruptServiceCycles() + ") = " + cpuBusy);
                steps.add("CPU idle/available cycles during device transfer (modelled) = " + cpuIdle);
            }
            case DMA -> {
                if (config.dmaMode() == DmaMode.BURST) {
                    busCycles = (long) config.dataBytes() * config.dmaCyclesPerByte();
                    cpuBusy = config.dmaSetupCycles();
                    cpuIdle = busCycles; // CPU blocked/stalled while burst owns bus (modelled)
                    interrupts = 1; // completion interrupt
                    cpuBusy += config.interruptServiceCycles();
                    total = config.dmaSetupCycles() + busCycles + config.interruptServiceCycles();
                    steps.add("DMA burst mode: CPU sets up DMA, DMA transfers whole block in burst, CPU is blocked from bus during burst (modelled).");
                    steps.add("DMA setup cycles = " + config.dmaSetupCycles());
                    steps.add("Burst bus/transfer cycles = dataBytes * dmaCyclesPerByte = " + config.dataBytes() + " * " + config.dmaCyclesPerByte() + " = " + busCycles);
                    steps.add("Completion interrupt cycles = " + config.interruptServiceCycles());
                } else {
                    busCycles = (long) config.dataBytes() * config.dmaCyclesPerByte();
                    long arbitration = (long) config.dataBytes() * config.busArbitrationCyclesPerBurst();
                    cpuBusy = config.dmaSetupCycles() + ((long) config.dataBytes() * config.cpuCyclesPerByteDuringCycleSteal()) + config.interruptServiceCycles();
                    interrupts = 1;
                    cpuIdle = 0; // CPU is not fully blocked; it is interleaved/slowed (modelled by extra busy cycles)
                    total = config.dmaSetupCycles() + busCycles + arbitration + config.interruptServiceCycles();
                    steps.add("DMA cycle-stealing mode: DMA steals bus cycles/bytes; CPU is interleaved (slowed) rather than fully blocked.");
                    steps.add("DMA setup cycles = " + config.dmaSetupCycles());
                    steps.add("Transfer cycles = dataBytes * dmaCyclesPerByte = " + busCycles);
                    steps.add("Bus arbitration/steal overhead cycles (modelled) = " + arbitration);
                    steps.add("CPU interleaving cost (modelled) = dataBytes * cpuCyclesPerByteDuringCycleSteal = " + ((long) config.dataBytes() * config.cpuCyclesPerByteDuringCycleSteal()));
                }
            }
            default -> throw new IllegalArgumentException("Unsupported I/O mode: " + config.mode());
        }

        double cpuUtil = total == 0 ? 0.0 : ((double) cpuBusy / total) * 100.0;
        double throughput = total == 0 ? 0.0 : (double) config.dataBytes() / total;
        steps.add("Total simulated cycles = " + total);
        steps.add("CPU utilization (modelled) = " + round(cpuUtil) + "%");

        return new IoSimulationResult(config, config.dataBytes(), units, cpuBusy, cpuIdle, busCycles, interrupts, total,
                round(cpuUtil), round(throughput), steps,
                "Simulated I/O timing model for academic COA comparison. Not physical hardware measurement.");
    }

    private long interruptsCount(long units) { return units; }

    private static double round(double v) { return Math.round(v * 1_000_000d) / 1_000_000d; }
}
