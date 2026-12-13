package com.railcore.coa.simulation.common;

public final class SimulationValidation {
    private SimulationValidation() {}

    public static void requirePositive(int value, String name) {
        if (value <= 0) throw new IllegalArgumentException(name + " must be > 0");
    }

    public static void requirePositive(long value, String name) {
        if (value <= 0) throw new IllegalArgumentException(name + " must be > 0");
    }

    public static void requireNonNegative(long value, String name) {
        if (value < 0) throw new IllegalArgumentException(name + " must be >= 0");
    }

    public static void requirePowerOfTwo(int value, String name) {
        if (value <= 0 || (value & (value - 1)) != 0) {
            throw new IllegalArgumentException(name + " must be a power of two");
        }
    }

    public static void requireNotNull(Object value, String name) {
        if (value == null) throw new IllegalArgumentException(name + " must not be null");
    }
}
