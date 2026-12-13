package com.railcore.coa.dto.client;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
public class BookingRequest {
    @NotBlank @Size(max=80) private String clientScopeKey;
    @NotNull private Long trainServiceId;
    @NotNull private LocalDate journeyDate;
    @NotBlank private String travelClass;
    @NotBlank private String quota;
    @Min(1) @Max(6) private int passengerCount = 1;
    @NotBlank @Size(max=120) private String passengerName;
    public String getClientScopeKey(){return clientScopeKey;} public void setClientScopeKey(String v){this.clientScopeKey=v;}
    public Long getTrainServiceId(){return trainServiceId;} public void setTrainServiceId(Long v){this.trainServiceId=v;}
    public LocalDate getJourneyDate(){return journeyDate;} public void setJourneyDate(LocalDate v){this.journeyDate=v;}
    public String getTravelClass(){return travelClass;} public void setTravelClass(String v){this.travelClass=v;}
    public String getQuota(){return quota;} public void setQuota(String v){this.quota=v;}
    public int getPassengerCount(){return passengerCount;} public void setPassengerCount(int v){this.passengerCount=v;}
    public String getPassengerName(){return passengerName;} public void setPassengerName(String v){this.passengerName=v;}
}
