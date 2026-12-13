package com.railcore.coa.metrics;

public final class SimulationMetricsCalculator {
    private SimulationMetricsCalculator() {}

    public static double ratio(long numerator, long denominator) {
        if (denominator == 0) return 0.0;
        return (double) numerator / (double) denominator;
    }

    public static double amat(double hitLatencyCycles, double missRatio, double missPenaltyCycles) {
        return hitLatencyCycles + (missRatio * missPenaltyCycles);
    }

    public static double round6(double value) {
        return Math.round(value * 1_000_000d) / 1_000_000d;
    }
}
