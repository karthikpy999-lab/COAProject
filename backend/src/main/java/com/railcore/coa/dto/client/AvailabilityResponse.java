package com.railcore.coa.dto.client;
import java.time.LocalDate;
public class AvailabilityResponse {
    private Long trainServiceId;
    private String trainNumber;
    private String trainName;
    private String route;
    private LocalDate journeyDate;
    private String travelClass;
    private String quota;
    private int passengers;
    private String status;
    private int seatsAvailable;
    private boolean simulated;
    private String message;
    public Long getTrainServiceId(){return trainServiceId;} public void setTrainServiceId(Long v){this.trainServiceId=v;}
    public String getTrainNumber(){return trainNumber;} public void setTrainNumber(String v){this.trainNumber=v;}
    public String getTrainName(){return trainName;} public void setTrainName(String v){this.trainName=v;}
    public String getRoute(){return route;} public void setRoute(String v){this.route=v;}
    public LocalDate getJourneyDate(){return journeyDate;} public void setJourneyDate(LocalDate v){this.journeyDate=v;}
    public String getTravelClass(){return travelClass;} public void setTravelClass(String v){this.travelClass=v;}
    public String getQuota(){return quota;} public void setQuota(String v){this.quota=v;}
    public int getPassengers(){return passengers;} public void setPassengers(int v){this.passengers=v;}
    public String getStatus(){return status;} public void setStatus(String v){this.status=v;}
    public int getSeatsAvailable(){return seatsAvailable;} public void setSeatsAvailable(int v){this.seatsAvailable=v;}
    public boolean isSimulated(){return simulated;} public void setSimulated(boolean v){this.simulated=v;}
    public String getMessage(){return message;} public void setMessage(String v){this.message=v;}
}
