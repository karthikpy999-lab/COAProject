package com.railcore.coa.simulation.floatingpoint;

import java.util.List;

public record Ieee754ArithmeticResult(
        String operation,
        float operandA,
        float operandB,
        Ieee754Format operandAFormat,
        Ieee754Format operandBFormat,
        double exactDecimalResult,
        float javaFloatResult,
        Ieee754Format simulatedResultFormat,
        double roundingErrorAbs,
        RoundingMode roundingMode,
        List<String> steps,
        String educationalNote
) {
    public Ieee754ArithmeticResult {
        steps = steps == null ? List.of() : List.copyOf(steps);
    }
}
