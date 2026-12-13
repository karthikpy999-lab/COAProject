package com.railcore.coa.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "ieee754_result")
public class Ieee754ResultEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @OneToOne(fetch = FetchType.LAZY) @JoinColumn(name = "run_id", nullable = false, unique = true) private SimulationRunEntity run;
    @Column(name = "operation_type", nullable = false, length = 30) private String operationType;
    @Column(name = "input_a", nullable = false) private double inputA;
    @Column(name = "input_b") private Double inputB;
    @Column(name = "result_decimal", nullable = false) private double resultDecimal;
    @Column(name = "result_hex", nullable = false, length = 16) private String resultHex;
    @Column(name = "sign_bit", nullable = false, columnDefinition = "TINYINT")
    private Integer signBit;
    @Column(name = "exponent_bits", nullable = false, length = 8) private String exponentBits;
    @Column(name = "mantissa_bits", nullable = false, length = 23) private String mantissaBits;
    @Column(name = "rounding_note", length = 255) private String roundingNote;
    @Column(name = "delta_value") private Double deltaValue;
    public Long getId() { return id; } public SimulationRunEntity getRun() { return run; } public void setRun(SimulationRunEntity run) { this.run = run; }
    public String getOperationType() { return operationType; } public void setOperationType(String operationType) { this.operationType = operationType; }
    public double getInputA() { return inputA; } public void setInputA(double inputA) { this.inputA = inputA; }
    public Double getInputB() { return inputB; } public void setInputB(Double inputB) { this.inputB = inputB; }
    public double getResultDecimal() { return resultDecimal; } public void setResultDecimal(double resultDecimal) { this.resultDecimal = resultDecimal; }
    public String getResultHex() { return resultHex; } public void setResultHex(String resultHex) { this.resultHex = resultHex; }
    public Integer getSignBit() { return signBit; } public void setSignBit(Integer signBit) { this.signBit = signBit; }
    public String getExponentBits() { return exponentBits; } public void setExponentBits(String exponentBits) { this.exponentBits = exponentBits; }
    public String getMantissaBits() { return mantissaBits; } public void setMantissaBits(String mantissaBits) { this.mantissaBits = mantissaBits; }
    public String getRoundingNote() { return roundingNote; } public void setRoundingNote(String roundingNote) { this.roundingNote = roundingNote; }
    public Double getDeltaValue() { return deltaValue; } public void setDeltaValue(Double deltaValue) { this.deltaValue = deltaValue; }
}
