package com.railcore.coa.simulation.concurrency;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ConcurrencySimulatorTest {

    private final ConcurrencySimulator simulator = new ConcurrencySimulator();

    @Test
    void sequentialRunsAllTasks() {
        ConcurrencyWorkload workload = new ConcurrencyWorkload(List.of(10, 20, 30));
        ExecutionModeResult r = simulator.runSequential(ConcurrencyConfig.of(1), workload);
        assertEquals("SEQUENTIAL", r.mode());
        assertEquals(1, r.workersUsed());
        assertEquals(3, r.taskCount());
        assertEquals(60, r.totalTaskCycles());
        assertEquals(60, r.makespanCycles());
        assertEquals(3, r.completedTasks());
    }

    @Test
    void parallelIsFasterForIndependentUniformTasks() {
        ConcurrencyWorkload workload = ConcurrencyWorkload.uniform(8, 100);
        ConcurrencyComparisonResult cmp = simulator.compare(new ConcurrencyConfig(4, 0, 0), workload);
        assertEquals(800, cmp.sequential().makespanCycles());
        assertEquals(200, cmp.parallel().makespanCycles());
        assertEquals(4.0, cmp.speedup(), 0.0001);
        assertEquals(100.0, cmp.efficiencyPercent(), 0.0001);
        assertEquals(600, cmp.cycleSavings());
        assertEquals(8, cmp.parallel().completedTasks());
    }

    @Test
    void parallelOverheadReducesBenefit() {
        ConcurrencyWorkload workload = ConcurrencyWorkload.uniform(4, 10);
        ConcurrencyComparisonResult noOverhead = simulator.compare(new ConcurrencyConfig(2, 0, 0), workload);
        ConcurrencyComparisonResult withOverhead = simulator.compare(new ConcurrencyConfig(2, 5, 2), workload);
        assertTrue(withOverhead.parallel().makespanCycles() > noOverhead.parallel().makespanCycles());
        assertTrue(withOverhead.speedup() < noOverhead.speedup());
    }

    @Test
    void singleWorkerParallelMatchesSequentialForWorkload() {
        ConcurrencyWorkload workload = new ConcurrencyWorkload(List.of(5, 10, 15, 20));
        ConcurrencyComparisonResult cmp = simulator.compare(new ConcurrencyConfig(1, 0, 0), workload);
        assertEquals(cmp.sequential().makespanCycles(), cmp.parallel().makespanCycles());
        assertEquals(1.0, cmp.speedup(), 0.0001);
    }

    @Test
    void randomWorkloadIsDeterministicWithSeed() {
        ConcurrencyWorkload w1 = ConcurrencyWorkload.random(100, 5, 50, 99L);
        ConcurrencyWorkload w2 = ConcurrencyWorkload.random(100, 5, 50, 99L);
        assertEquals(w1.taskCycleCosts(), w2.taskCycleCosts());
        ConcurrencyComparisonResult c1 = simulator.compare(new ConcurrencyConfig(4, 1, 1), w1);
        ConcurrencyComparisonResult c2 = simulator.compare(new ConcurrencyConfig(4, 1, 1), w2);
        assertEquals(c1.parallel().makespanCycles(), c2.parallel().makespanCycles());
    }

    @Test
    void invalidInputsRejected() {
        assertThrows(IllegalArgumentException.class, () -> ConcurrencyConfig.of(0));
        assertThrows(IllegalArgumentException.class, () -> new ConcurrencyWorkload(List.of(1, 0, 2)));
        List<Integer> bad = new ArrayList<>();
        bad.add(null);
        assertThrows(IllegalArgumentException.class, () -> new ConcurrencyWorkload(bad));
        assertThrows(IllegalArgumentException.class, () -> ConcurrencyWorkload.random(1, 10, 5, 1));
    }

    @Test
    void emptyWorkloadHandled() {
        ConcurrencyWorkload workload = new ConcurrencyWorkload(List.of());
        ConcurrencyComparisonResult cmp = simulator.compare(ConcurrencyConfig.of(4), workload);
        assertEquals(0, cmp.sequential().taskCount());
        assertEquals(0, cmp.parallel().taskCount());
        assertEquals(0, cmp.parallel().completedTasks());
        assertEquals(0.0, cmp.speedup());
    }

    @Test
    void largeWorkloadCompletesAndIsThreadSafe() {
        ConcurrencyWorkload workload = ConcurrencyWorkload.random(2000, 1, 20, 123L);
        ConcurrencyComparisonResult cmp = simulator.compare(new ConcurrencyConfig(8, 0, 0), workload);
        assertEquals(2000, cmp.parallel().completedTasks());
        assertEquals(2000, cmp.sequential().completedTasks());
        assertTrue(cmp.parallel().makespanCycles() > 0);
        assertTrue(cmp.speedup() > 1.0);
    }
}
