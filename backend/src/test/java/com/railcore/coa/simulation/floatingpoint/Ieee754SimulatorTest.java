package com.railcore.coa.simulation.floatingpoint;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class Ieee754SimulatorTest {

    private final Ieee754Analyzer analyzer = new Ieee754Analyzer();
    private final Ieee754ArithmeticSimulator sim = new Ieee754ArithmeticSimulator();

    @Test
    void analyzesNormalizedPositiveNumber() {
        Ieee754Format f = analyzer.analyze(9.625f);
        assertEquals(0, f.signBit());
        assertEquals("10000010", f.exponentBits()); // 130 biased
        assertEquals(3, f.unbiasedExponent());
        assertTrue(f.normalized());
        assertEquals("0x411A0000", f.hex());
    }

    @Test
    void analyzesNegativeNumber() {
        Ieee754Format f = analyzer.analyze(-2.0f);
        assertEquals(1, f.signBit());
        assertEquals(128, f.biasedExponent());
        assertTrue(f.normalized());
    }

    @Test
    void analyzesZeroAndNegativeZero() {
        Ieee754Format z = analyzer.analyze(0.0f);
        Ieee754Format nz = analyzer.analyze(-0.0f);
        assertTrue(z.zero());
        assertTrue(nz.zero());
        assertEquals(0, z.signBit());
        assertEquals(1, nz.signBit());
        assertEquals("+ZERO", z.classification());
        assertEquals("-ZERO", nz.classification());
    }

    @Test
    void analyzesDenormalizedInfinityAndNaN() {
        float denorm = Float.intBitsToFloat(0x00000001); // smallest positive subnormal
        Ieee754Format d = analyzer.analyze(denorm);
        assertTrue(d.denormalized());
        assertEquals(0, d.biasedExponent());
        assertEquals(-126, d.unbiasedExponent());

        Ieee754Format inf = analyzer.analyze(Float.POSITIVE_INFINITY);
        assertTrue(inf.infinite());
        assertEquals("+INFINITY", inf.classification());

        Ieee754Format nan = analyzer.analyze(Float.NaN);
        assertTrue(nan.nan());
        assertEquals("NAN", nan.classification());
    }

    @Test
    void additionShowsRoundingForDecimalFractions() {
        Ieee754ArithmeticResult r = sim.add(0.1f, 0.2f);
        assertEquals(0.3f, r.javaFloatResult());
        assertEquals("ADD", r.operation());
        assertTrue(r.roundingErrorAbs() >= 0.0);
        assertFalse(r.steps().isEmpty());
        // float32 cannot represent 0.1 exactly; simulated/Java result demonstrates precision behavior
        Ieee754Format a = analyzer.analyze(0.1f);
        assertNotEquals(0.1d, (double) a.value());
    }

    @Test
    void multiplicationAndSubtractionWork() {
        Ieee754ArithmeticResult m = sim.multiply(1.5f, 2.25f);
        assertEquals(3.375f, m.javaFloatResult(), 0.00001f);
        assertEquals(RoundingMode.ROUND_TO_NEAREST_EVEN, m.roundingMode());

        Ieee754ArithmeticResult s = sim.subtract(5.5f, 2.25f);
        assertEquals(3.25f, s.javaFloatResult(), 0.00001f);
    }

    @Test
    void precisionLossDemonstrationLargePlusSmall() {
        float large = 16_777_216f; // 2^24, integer precision boundary for float
        Ieee754ArithmeticResult r = sim.add(large, 1.0f);
        assertEquals(16_777_216f, r.javaFloatResult(), "1.0 should be lost at this magnitude for float32");
        assertTrue(r.roundingErrorAbs() > 0.0);
    }

    @Test
    void edgeCasesHandled() {
        Ieee754ArithmeticResult nan = sim.add(Float.NaN, 1.0f);
        assertTrue(Float.isNaN(nan.javaFloatResult()));

        Ieee754ArithmeticResult inf = sim.multiply(Float.POSITIVE_INFINITY, 2.0f);
        assertTrue(Float.isInfinite(inf.javaFloatResult()));

        Ieee754ArithmeticResult under = sim.multiply(Float.MIN_VALUE, 0.5f);
        assertEquals(0.0f, under.javaFloatResult());
        assertTrue(under.roundingErrorAbs() > 0.0 || under.simulatedResultFormat().zero() || under.simulatedResultFormat().denormalized());
    }

    @Test
    void deterministicForSameInputs() {
        Ieee754ArithmeticResult r1 = sim.multiply(123.456f, 0.789f);
        Ieee754ArithmeticResult r2 = sim.multiply(123.456f, 0.789f);
        assertEquals(r1.javaFloatResult(), r2.javaFloatResult());
        assertEquals(r1.simulatedResultFormat().hex(), r2.simulatedResultFormat().hex());
        assertEquals(r1.roundingErrorAbs(), r2.roundingErrorAbs());
    }
}
