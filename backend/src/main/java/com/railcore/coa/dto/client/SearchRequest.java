package com.railcore.coa.dto.client;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
public class SearchRequest {
    @NotBlank private String fromStation;
    @NotBlank private String toStation;
    @NotNull private LocalDate journeyDate;
    @NotBlank private String travelClass;
    @NotBlank private String quota;
    @Min(1) @Max(6) private int passengers = 1;
    public String getFromStation(){return fromStation;} public void setFromStation(String v){this.fromStation=v;}
    public String getToStation(){return toStation;} public void setToStation(String v){this.toStation=v;}
    public LocalDate getJourneyDate(){return journeyDate;} public void setJourneyDate(LocalDate v){this.journeyDate=v;}
    public String getTravelClass(){return travelClass;} public void setTravelClass(String v){this.travelClass=v;}
    public String getQuota(){return quota;} public void setQuota(String v){this.quota=v;}
    public int getPassengers(){return passengers;} public void setPassengers(int v){this.passengers=v;}
}
