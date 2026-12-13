package com.railcore.coa.dto.client;
import java.math.BigDecimal;
import java.time.Instant;
public class RefundResponse {
    private String pnr;
    private String refundReference;
    private String refundStatus;
    private String bookingStatus;
    private BigDecimal refundAmountInr;
    private String currency;
    private String reason;
    private boolean simulated;
    private String message;
    private Instant completedAt;
    public String getPnr(){return pnr;} public void setPnr(String v){this.pnr=v;}
    public String getRefundReference(){return refundReference;} public void setRefundReference(String v){this.refundReference=v;}
    public String getRefundStatus(){return refundStatus;} public void setRefundStatus(String v){this.refundStatus=v;}
    public String getBookingStatus(){return bookingStatus;} public void setBookingStatus(String v){this.bookingStatus=v;}
    public BigDecimal getRefundAmountInr(){return refundAmountInr;} public void setRefundAmountInr(BigDecimal v){this.refundAmountInr=v;}
    public String getCurrency(){return currency;} public void setCurrency(String v){this.currency=v;}
    public String getReason(){return reason;} public void setReason(String v){this.reason=v;}
    public boolean isSimulated(){return simulated;} public void setSimulated(boolean v){this.simulated=v;}
    public String getMessage(){return message;} public void setMessage(String v){this.message=v;}
    public Instant getCompletedAt(){return completedAt;} public void setCompletedAt(Instant v){this.completedAt=v;}
}
