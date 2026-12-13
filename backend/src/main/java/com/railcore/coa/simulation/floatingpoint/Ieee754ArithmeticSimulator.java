package com.railcore.coa.simulation.floatingpoint;

import com.railcore.coa.simulation.common.SimulationValidation;

import java.util.ArrayList;
import java.util.List;

public class Ieee754ArithmeticSimulator {

    private final Ieee754Analyzer analyzer = new Ieee754Analyzer();

    public Ieee754ArithmeticResult add(float a, float b) {
        return compute("ADD", a, b, (double) a + (double) b);
    }

    public Ieee754ArithmeticResult multiply(float a, float b) {
        return compute("MULTIPLY", a, b, (double) a * (double) b);
    }

    public Ieee754ArithmeticResult subtract(float a, float b) {
        return compute("SUBTRACT", a, b, (double) a - (double) b);
    }

    private Ieee754ArithmeticResult compute(String op, float a, float b, double exact) {
        SimulationValidation.requireNotNull(op, "operation");
        Ieee754Format fa = analyzer.analyze(a);
        Ieee754Format fb = analyzer.analyze(b);
        float javaResult = (float) exact; // IEEE 754 binary32 rounding by Java runtime
        Ieee754Format fr = analyzer.analyze(javaResult);
        double roundingError = Math.abs(exact - (double) javaResult);

        List<String> steps = new ArrayList<>();
        steps.add("Operation: " + op + " (IEEE 754 single-precision educational simulation)");
        steps.add("Operand A: " + a + " -> sign=" + fa.signBit() + ", exponent=" + fa.exponentBits() + " (biased=" + fa.biasedExponent() + ", unbiased=" + fa.unbiasedExponent() + "), mantissa=" + fa.mantissaBits());
        steps.add("Operand B: " + b + " -> sign=" + fb.signBit() + ", exponent=" + fb.exponentBits() + " (biased=" + fb.biasedExponent() + ", unbiased=" + fb.unbiasedExponent() + "), mantissa=" + fb.mantissaBits());
        steps.add("Classification: A=" + fa.classification() + ", B=" + fb.classification());

        if (fa.nan() || fb.nan()) {
            steps.add("At least one operand is NaN; result is NaN per IEEE 754.");
        } else if (fa.infinite() || fb.infinite()) {
            steps.add("At least one operand is Infinity; IEEE 754 infinity rules apply.");
        } else if ("ADD".equals(op) || "SUBTRACT".equals(op)) {
            steps.add("Step 1: Compare exponents (" + fa.unbiasedExponent() + " vs " + fb.unbiasedExponent() + ") and align mantissas by shifting the smaller-exponent operand right.");
            steps.add("Step 2: Add/subtract significands (including implicit leading bit for normalized numbers).");
            steps.add("Step 3: Normalize result (shift significand and adjust exponent) if needed.");
            steps.add("Step 4: Round to 23 fraction bits using round-to-nearest-even; handle exponent overflow/underflow.");
        } else {
            steps.add("Step 1: Multiply/divide significands (including implicit leading bit) and add/subtract exponents (unbiased).");
            steps.add("Step 2: Re-bias exponent (bias=127) and determine sign (XOR for multiply).");
            steps.add("Step 3: Normalize product significand into [1.0,2.0) range when applicable.");
            steps.add("Step 4: Round to 23 fraction bits using round-to-nearest-even; handle overflow/underflow.");
        }
        steps.add("Exact decimal (Java double reference): " + exact);
        steps.add("IEEE 754 single-precision result (Java float): " + javaResult);
        steps.add("Result bits: sign=" + fr.signBit() + ", exponent=" + fr.exponentBits() + ", mantissa=" + fr.mantissaBits() + ", hex=" + fr.hex());
        steps.add("Absolute rounding error (|exact - float32|): " + roundingError);

        String note = "Educational simulation shows IEEE 754 field breakdown and algorithm steps. " +
                "The numeric result is computed using Java float (IEEE 754 binary32) for correctness; " +
                "exact decimal reference uses Java double and may itself be an approximation for some decimal literals.";

        return new Ieee754ArithmeticResult(op, a, b, fa, fb, exact, javaResult, fr, roundingError,
                RoundingMode.ROUND_TO_NEAREST_EVEN, steps, note);
    }
}
