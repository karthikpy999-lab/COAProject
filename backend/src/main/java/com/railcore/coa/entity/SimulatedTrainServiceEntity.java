package com.railcore.coa.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalTime;

@Entity
@Table(name = "simulated_train_service")
public class SimulatedTrainServiceEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name="train_number", nullable=false, length=10) private String trainNumber;
    @Column(name="train_name", nullable=false, length=120) private String trainName;
    @Column(name="source_station_code", nullable=false, length=10) private String sourceStationCode;
    @Column(name="source_station_name", nullable=false, length=120) private String sourceStationName;
    @Column(name="destination_station_code", nullable=false, length=10) private String destinationStationCode;
    @Column(name="destination_station_name", nullable=false, length=120) private String destinationStationName;
    @Column(name="departure_time", nullable=false) private LocalTime departureTime;
    @Column(name="arrival_time", nullable=false) private LocalTime arrivalTime;
    @Column(name="duration_minutes", nullable=false) private Integer durationMinutes;
    @Column(name="distance_km", nullable=false) private Integer distanceKm;
    @Column(name="running_days", nullable=false, length=60) private String runningDays;
    @Column(name="classes_json", nullable=false, columnDefinition="json") private String classesJson;
    @Column(name="base_fare_inr", nullable=false, precision=10, scale=2) private BigDecimal baseFareInr;
    @Column(name="simulated", nullable=false) private boolean simulated = true;
    @Column(name="active", nullable=false) private boolean active = true;
    @Column(name="created_at", insertable=false, updatable=false) private Instant createdAt;
    @Column(name="updated_at", insertable=false, updatable=false) private Instant updatedAt;

    public Long getId() { return id; }
    public String getTrainNumber() { return trainNumber; }
    public void setTrainNumber(String trainNumber) { this.trainNumber = trainNumber; }
    public String getTrainName() { return trainName; }
    public void setTrainName(String trainName) { this.trainName = trainName; }
    public String getSourceStationCode() { return sourceStationCode; }
    public void setSourceStationCode(String sourceStationCode) { this.sourceStationCode = sourceStationCode; }
    public String getSourceStationName() { return sourceStationName; }
    public void setSourceStationName(String sourceStationName) { this.sourceStationName = sourceStationName; }
    public String getDestinationStationCode() { return destinationStationCode; }
    public void setDestinationStationCode(String destinationStationCode) { this.destinationStationCode = destinationStationCode; }
    public String getDestinationStationName() { return destinationStationName; }
    public void setDestinationStationName(String destinationStationName) { this.destinationStationName = destinationStationName; }
    public LocalTime getDepartureTime() { return departureTime; }
    public void setDepartureTime(LocalTime departureTime) { this.departureTime = departureTime; }
    public LocalTime getArrivalTime() { return arrivalTime; }
    public void setArrivalTime(LocalTime arrivalTime) { this.arrivalTime = arrivalTime; }
    public Integer getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; }
    public Integer getDistanceKm() { return distanceKm; }
    public void setDistanceKm(Integer distanceKm) { this.distanceKm = distanceKm; }
    public String getRunningDays() { return runningDays; }
    public void setRunningDays(String runningDays) { this.runningDays = runningDays; }
    public String getClassesJson() { return classesJson; }
    public void setClassesJson(String classesJson) { this.classesJson = classesJson; }
    public BigDecimal getBaseFareInr() { return baseFareInr; }
    public void setBaseFareInr(BigDecimal baseFareInr) { this.baseFareInr = baseFareInr; }
    public boolean isSimulated() { return simulated; }
    public void setSimulated(boolean simulated) { this.simulated = simulated; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
