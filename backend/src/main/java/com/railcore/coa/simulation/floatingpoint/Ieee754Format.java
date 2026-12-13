package com.railcore.coa.simulation.floatingpoint;

public record Ieee754Format(
        float value,
        int rawBits,
        int signBit,
        int exponentRaw,
        int mantissaRaw,
        String binary32,
        String hex,
        String exponentBits,
        String mantissaBits,
        int biasedExponent,
        int unbiasedExponent,
        boolean normalized,
        boolean denormalized,
        boolean zero,
        boolean infinite,
        boolean nan,
        String classification,
        double implicitMantissaValue,
        String interpretation
) {}
