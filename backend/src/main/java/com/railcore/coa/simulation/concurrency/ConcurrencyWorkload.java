package com.railcore.coa.simulation.concurrency;

import com.railcore.coa.simulation.common.SimulationValidation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

public record ConcurrencyWorkload(List<Integer> taskCycleCosts) {
    public ConcurrencyWorkload {
        SimulationValidation.requireNotNull(taskCycleCosts, "taskCycleCosts");
        List<Integer> copy = new ArrayList<>(taskCycleCosts.size());
        for (int i = 0; i < taskCycleCosts.size(); i++) {
            Integer v = taskCycleCosts.get(i);
            if (v == null) throw new IllegalArgumentException("taskCycleCosts[" + i + "] must not be null");
            if (v <= 0) throw new IllegalArgumentException("taskCycleCosts[" + i + "] must be > 0");
            copy.add(v);
        }
        taskCycleCosts = Collections.unmodifiableList(copy);
    }

    public int taskCount() { return taskCycleCosts.size(); }

    public long totalCycles() {
        long sum = 0;
        for (int c : taskCycleCosts) sum += c;
        return sum;
    }

    public static ConcurrencyWorkload uniform(int tasks, int cyclesPerTask) {
        SimulationValidation.requirePositive(tasks, "tasks");
        SimulationValidation.requirePositive(cyclesPerTask, "cyclesPerTask");
        List<Integer> list = new ArrayList<>(tasks);
        for (int i = 0; i < tasks; i++) list.add(cyclesPerTask);
        return new ConcurrencyWorkload(list);
    }

    public static ConcurrencyWorkload random(int tasks, int minCycles, int maxCycles, long seed) {
        SimulationValidation.requirePositive(tasks, "tasks");
        SimulationValidation.requirePositive(minCycles, "minCycles");
        if (maxCycles < minCycles) throw new IllegalArgumentException("maxCycles must be >= minCycles");
        Random r = new Random(seed);
        List<Integer> list = new ArrayList<>(tasks);
        for (int i = 0; i < tasks; i++) {
            list.add(minCycles + r.nextInt((maxCycles - minCycles) + 1));
        }
        return new ConcurrencyWorkload(list);
    }
}
