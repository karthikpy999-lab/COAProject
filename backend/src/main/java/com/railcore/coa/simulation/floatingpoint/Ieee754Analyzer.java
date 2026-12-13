package com.railcore.coa.simulation.floatingpoint;

public class Ieee754Analyzer {

    public Ieee754Format analyze(float value) {
        int bits = Float.floatToRawIntBits(value);
        int sign = (bits >>> 31) & 0x1;
        int exponent = (bits >>> 23) & 0xFF;
        int mantissa = bits & 0x7FFFFF;

        String binary = String.format("%32s", Integer.toBinaryString(bits)).replace(' ', '0');
        String hex = String.format("0x%08X", bits);
        String expBits = binary.substring(1, 9);
        String manBits = binary.substring(9);

        boolean zero = (exponent == 0 && mantissa == 0);
        boolean denorm = (exponent == 0 && mantissa != 0);
        boolean inf = (exponent == 0xFF && mantissa == 0);
        boolean nan = (exponent == 0xFF && mantissa != 0);
        boolean normalized = (exponent >= 1 && exponent <= 0xFE);

        int biased = exponent;
        int unbiased;
        double implicitMantissa;
        String classification;
        String interpretation;

        if (zero) {
            unbiased = -126; // convention for denorm/zero exponent in formula
            implicitMantissa = 0.0;
            classification = sign == 0 ? "+ZERO" : "-ZERO";
            interpretation = "Zero: exponent and mantissa are all zero; sign bit controls +0/-0.";
        } else if (denorm) {
            unbiased = 1 - 127; // -126
            implicitMantissa = mantissa / (double) (1 << 23); // no implicit leading 1
            classification = "DENORMALIZED";
            interpretation = "Denormalized: exponent=0, mantissa!=0, value = (-1)^s * 2^-126 * (0 + mantissa/2^23).";
        } else if (inf) {
            unbiased = 128;
            implicitMantissa = 0.0;
            classification = sign == 0 ? "+INFINITY" : "-INFINITY";
            interpretation = "Infinity: exponent=255 and mantissa=0.";
        } else if (nan) {
            unbiased = 128;
            implicitMantissa = mantissa / (double) (1 << 23);
            classification = "NAN";
            interpretation = "NaN: exponent=255 and mantissa!=0 (not a numeric value).";
        } else {
            unbiased = exponent - 127;
            implicitMantissa = 1.0 + (mantissa / (double) (1 << 23));
            classification = "NORMALIZED";
            interpretation = "Normalized: value = (-1)^s * 2^(" + unbiased + ") * (1 + mantissa/2^23).";
        }

        return new Ieee754Format(value, bits, sign, exponent, mantissa, binary, hex, expBits, manBits,
                biased, unbiased, normalized, denorm, zero, inf, nan, classification, implicitMantissa, interpretation);
    }

    public float roundToFloat(double value) {
        return (float) value; // Java uses IEEE 754 round-to-nearest-even for this conversion
    }
}
