package com.railcore.coa.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "simulated_refund")
public class SimulatedRefundEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToOne(fetch = FetchType.LAZY) @JoinColumn(name="booking_id", nullable=false, unique=true) private SimulatedBookingEntity booking;
    @Column(name="refund_reference", nullable=false, unique=true, length=30) private String refundReference;
    @Column(name="refund_status", nullable=false, length=30) private String refundStatus;
    @Column(name="refund_amount_inr", nullable=false, precision=10, scale=2) private BigDecimal refundAmountInr;
    @Column(name="reason", length=255) private String reason;
    @Column(name="simulated", nullable=false) private boolean simulated = true;
    @Column(name="requested_at", insertable=false, updatable=false) private Instant requestedAt;
    @Column(name="completed_at") private Instant completedAt;

    public Long getId() { return id; }
    public SimulatedBookingEntity getBooking() { return booking; } public void setBooking(SimulatedBookingEntity booking) { this.booking = booking; }
    public String getRefundReference() { return refundReference; } public void setRefundReference(String refundReference) { this.refundReference = refundReference; }
    public String getRefundStatus() { return refundStatus; } public void setRefundStatus(String refundStatus) { this.refundStatus = refundStatus; }
    public BigDecimal getRefundAmountInr() { return refundAmountInr; } public void setRefundAmountInr(BigDecimal refundAmountInr) { this.refundAmountInr = refundAmountInr; }
    public String getReason() { return reason; } public void setReason(String reason) { this.reason = reason; }
    public boolean isSimulated() { return simulated; } public void setSimulated(boolean simulated) { this.simulated = simulated; }
    public Instant getRequestedAt() { return requestedAt; }
    public Instant getCompletedAt() { return completedAt; } public void setCompletedAt(Instant completedAt) { this.completedAt = completedAt; }
}
