package com.railcore.coa.dto.client;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
public class BookingResponse {
    private String pnr;
    private String bookingStatus;
    private String clientScopeKey;
    private Long trainServiceId;
    private String trainNumber;
    private String trainName;
    private String sourceStation;
    private String destinationStation;
    private LocalDate journeyDate;
    private String travelClass;
    private String quota;
    private int passengerCount;
    private String passengerName;
    private BigDecimal fareAmountInr;
    private String currency;
    private boolean simulated;
    private String message;
    private Instant createdAt;
    public String getPnr(){return pnr;} public void setPnr(String v){this.pnr=v;}
    public String getBookingStatus(){return bookingStatus;} public void setBookingStatus(String v){this.bookingStatus=v;}
    public String getClientScopeKey(){return clientScopeKey;} public void setClientScopeKey(String v){this.clientScopeKey=v;}
    public Long getTrainServiceId(){return trainServiceId;} public void setTrainServiceId(Long v){this.trainServiceId=v;}
    public String getTrainNumber(){return trainNumber;} public void setTrainNumber(String v){this.trainNumber=v;}
    public String getTrainName(){return trainName;} public void setTrainName(String v){this.trainName=v;}
    public String getSourceStation(){return sourceStation;} public void setSourceStation(String v){this.sourceStation=v;}
    public String getDestinationStation(){return destinationStation;} public void setDestinationStation(String v){this.destinationStation=v;}
    public LocalDate getJourneyDate(){return journeyDate;} public void setJourneyDate(LocalDate v){this.journeyDate=v;}
    public String getTravelClass(){return travelClass;} public void setTravelClass(String v){this.travelClass=v;}
    public String getQuota(){return quota;} public void setQuota(String v){this.quota=v;}
    public int getPassengerCount(){return passengerCount;} public void setPassengerCount(int v){this.passengerCount=v;}
    public String getPassengerName(){return passengerName;} public void setPassengerName(String v){this.passengerName=v;}
    public BigDecimal getFareAmountInr(){return fareAmountInr;} public void setFareAmountInr(BigDecimal v){this.fareAmountInr=v;}
    public String getCurrency(){return currency;} public void setCurrency(String v){this.currency=v;}
    public boolean isSimulated(){return simulated;} public void setSimulated(boolean v){this.simulated=v;}
    public String getMessage(){return message;} public void setMessage(String v){this.message=v;}
    public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant v){this.createdAt=v;}
}
