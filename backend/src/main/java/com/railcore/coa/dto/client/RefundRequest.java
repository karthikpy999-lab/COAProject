package com.railcore.coa.dto.client;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
public class RefundRequest {
    @NotBlank @Size(max=20) private String pnr;
    @Size(max=255) private String reason;
    public String getPnr(){return pnr;} public void setPnr(String v){this.pnr=v;}
    public String getReason(){return reason;} public void setReason(String v){this.reason=v;}
}
