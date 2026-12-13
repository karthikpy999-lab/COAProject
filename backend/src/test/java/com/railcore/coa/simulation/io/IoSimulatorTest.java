package com.railcore.coa.simulation.io;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class IoSimulatorTest {

    private final IoSimulator simulator = new IoSimulator();

    @Test
    void programmedIoUsesCpuForAllTransfers() {
        IoSimulationConfig config = IoSimulationConfig.programmedIo(1024, 4, 10);
        IoSimulationResult r = simulator.simulate(config);
        assertEquals(IoMode.PROGRAMMED_IO, r.config().mode());
        assertEquals(256, r.transferUnits());
        assertEquals(2560, r.cpuBusyCycles());
        assertEquals(0, r.cpuIdleCycles());
        assertEquals(0, r.interruptCount());
        assertEquals(100.0, r.cpuUtilizationPercent(), 0.001);
    }

    @Test
    void interruptDrivenIoHasInterruptOverhead() {
        IoSimulationConfig config = IoSimulationConfig.interruptDriven(512, 4, 20, 5, 2);
        IoSimulationResult r = simulator.simulate(config);
        assertEquals(IoMode.INTERRUPT_DRIVEN, r.config().mode());
        assertEquals(128, r.transferUnits());
        assertEquals(128, r.interruptCount());
        // cpu busy = (128*2) + (128*5) = 256 + 640 = 896
        assertEquals(896, r.cpuBusyCycles());
        assertTrue(r.totalCycles() > r.cpuBusyCycles());
        assertTrue(r.cpuUtilizationPercent() < 100.0);
    }

    @Test
    void dmaBurstBlocksCpuDuringTransfer() {
        IoSimulationConfig config = IoSimulationConfig.dma(1024, DmaMode.BURST, 50, 2, 0, 0);
        IoSimulationResult r = simulator.simulate(config);
        assertEquals(IoMode.DMA, r.config().mode());
        assertEquals(DmaMode.BURST, r.config().dmaMode());
        assertEquals(2048, r.busCycles());
        assertEquals(50 + 0 + 0, r.cpuBusyCycles()); // setup only (no interrupt service in this config)
        assertEquals(2048, r.cpuIdleCycles());
        assertEquals(1, r.interruptCount());
    }

    @Test
    void dmaCycleStealingInterleavesCpu() {
        IoSimulationConfig config = IoSimulationConfig.dma(1024, DmaMode.CYCLE_STEALING, 50, 2, 1, 1);
        IoSimulationResult r = simulator.simulate(config);
        assertEquals(DmaMode.CYCLE_STEALING, r.config().dmaMode());
        assertEquals(2048, r.busCycles());
        // cpu busy = setup + dataBytes*cpuCyclesPerByteDuringCycleSteal + interrupt service(0)
        assertEquals(1074, r.cpuBusyCycles());
        assertEquals(0, r.cpuIdleCycles());
        assertTrue(r.totalCycles() > r.busCycles());
    }

    @Test
    void largerTransferIncreasesCycles() {
        IoSimulationResult small = simulator.simulate(IoSimulationConfig.programmedIo(128, 4, 10));
        IoSimulationResult large = simulator.simulate(IoSimulationConfig.programmedIo(1024, 4, 10));
        assertTrue(large.totalCycles() > small.totalCycles());
        assertTrue(large.throughputBytesPerCycle() > 0);
    }

    @Test
    void invalidConfigRejected() {
        assertThrows(IllegalArgumentException.class, () -> IoSimulationConfig.programmedIo(0, 4, 10));
        assertThrows(IllegalArgumentException.class, () -> new IoSimulationConfig(IoMode.DMA, null, 100, 1, 1, 0, 0, 10, 1, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> IoSimulationConfig.interruptDriven(10, 0, 1, 1, 1));
    }

    @Test
    void deterministicResults() {
        IoSimulationConfig config = IoSimulationConfig.dma(256, DmaMode.CYCLE_STEALING, 10, 2, 1, 1);
        IoSimulationResult r1 = simulator.simulate(config);
        IoSimulationResult r2 = simulator.simulate(config);
        assertEquals(r1.totalCycles(), r2.totalCycles());
        assertEquals(r1.cpuBusyCycles(), r2.cpuBusyCycles());
        assertEquals(r1.busCycles(), r2.busCycles());
    }
}
