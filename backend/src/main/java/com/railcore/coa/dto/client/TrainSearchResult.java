package com.railcore.coa.dto.client;
import java.math.BigDecimal;
import java.util.List;
public class TrainSearchResult {
    private Long trainServiceId;
    private String trainNumber;
    private String trainName;
    private String sourceStationCode;
    private String sourceStationName;
    private String destinationStationCode;
    private String destinationStationName;
    private String departureTime;
    private String arrivalTime;
    private int durationMinutes;
    private int distanceKm;
    private String runningDays;
    private List<String> classes;
    private BigDecimal baseFareInr;
    private boolean simulated;
    private String label;
    public Long getTrainServiceId(){return trainServiceId;} public void setTrainServiceId(Long v){this.trainServiceId=v;}
    public String getTrainNumber(){return trainNumber;} public void setTrainNumber(String v){this.trainNumber=v;}
    public String getTrainName(){return trainName;} public void setTrainName(String v){this.trainName=v;}
    public String getSourceStationCode(){return sourceStationCode;} public void setSourceStationCode(String v){this.sourceStationCode=v;}
    public String getSourceStationName(){return sourceStationName;} public void setSourceStationName(String v){this.sourceStationName=v;}
    public String getDestinationStationCode(){return destinationStationCode;} public void setDestinationStationCode(String v){this.destinationStationCode=v;}
    public String getDestinationStationName(){return destinationStationName;} public void setDestinationStationName(String v){this.destinationStationName=v;}
    public String getDepartureTime(){return departureTime;} public void setDepartureTime(String v){this.departureTime=v;}
    public String getArrivalTime(){return arrivalTime;} public void setArrivalTime(String v){this.arrivalTime=v;}
    public int getDurationMinutes(){return durationMinutes;} public void setDurationMinutes(int v){this.durationMinutes=v;}
    public int getDistanceKm(){return distanceKm;} public void setDistanceKm(int v){this.distanceKm=v;}
    public String getRunningDays(){return runningDays;} public void setRunningDays(String v){this.runningDays=v;}
    public List<String> getClasses(){return classes;} public void setClasses(List<String> v){this.classes=v;}
    public BigDecimal getBaseFareInr(){return baseFareInr;} public void setBaseFareInr(BigDecimal v){this.baseFareInr=v;}
    public boolean isSimulated(){return simulated;} public void setSimulated(boolean v){this.simulated=v;}
    public String getLabel(){return label;} public void setLabel(String v){this.label=v;}
}
