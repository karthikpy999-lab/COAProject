package com.railcore.coa.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "simulated_booking")
public class SimulatedBookingEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name="pnr", nullable=false, unique=true, length=20) private String pnr;
    @Column(name="client_scope_key", nullable=false, length=80) private String clientScopeKey;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name="train_service_id") private SimulatedTrainServiceEntity trainService;
    @Column(name="train_number", nullable=false, length=10) private String trainNumber;
    @Column(name="train_name", nullable=false, length=120) private String trainName;
    @Column(name="source_station", nullable=false, length=120) private String sourceStation;
    @Column(name="destination_station", nullable=false, length=120) private String destinationStation;
    @Column(name="journey_date", nullable=false) private LocalDate journeyDate;
    @Column(name="travel_class", nullable=false, length=40) private String travelClass;
    @Column(name="quota", nullable=false, length=40) private String quota;
    @Column(name="passenger_count", nullable=false) private Integer passengerCount;
    @Column(name="passenger_name", nullable=false, length=120) private String passengerName;
    @Column(name="booking_status", nullable=false, length=30) private String bookingStatus;
    @Column(name="fare_amount_inr", nullable=false, precision=10, scale=2) private BigDecimal fareAmountInr;
    @Column(name="currency", nullable=false, length=10) private String currency = "INR";
    @Column(name="simulated", nullable=false) private boolean simulated = true;
    @Column(name="notes", length=500) private String notes;
    @Column(name="created_at", insertable=false, updatable=false) private Instant createdAt;
    @Column(name="updated_at", insertable=false, updatable=false) private Instant updatedAt;

    public Long getId() { return id; }
    public String getPnr() { return pnr; } public void setPnr(String pnr) { this.pnr = pnr; }
    public String getClientScopeKey() { return clientScopeKey; } public void setClientScopeKey(String clientScopeKey) { this.clientScopeKey = clientScopeKey; }
    public SimulatedTrainServiceEntity getTrainService() { return trainService; } public void setTrainService(SimulatedTrainServiceEntity trainService) { this.trainService = trainService; }
    public String getTrainNumber() { return trainNumber; } public void setTrainNumber(String trainNumber) { this.trainNumber = trainNumber; }
    public String getTrainName() { return trainName; } public void setTrainName(String trainName) { this.trainName = trainName; }
    public String getSourceStation() { return sourceStation; } public void setSourceStation(String sourceStation) { this.sourceStation = sourceStation; }
    public String getDestinationStation() { return destinationStation; } public void setDestinationStation(String destinationStation) { this.destinationStation = destinationStation; }
    public LocalDate getJourneyDate() { return journeyDate; } public void setJourneyDate(LocalDate journeyDate) { this.journeyDate = journeyDate; }
    public String getTravelClass() { return travelClass; } public void setTravelClass(String travelClass) { this.travelClass = travelClass; }
    public String getQuota() { return quota; } public void setQuota(String quota) { this.quota = quota; }
    public Integer getPassengerCount() { return passengerCount; } public void setPassengerCount(Integer passengerCount) { this.passengerCount = passengerCount; }
    public String getPassengerName() { return passengerName; } public void setPassengerName(String passengerName) { this.passengerName = passengerName; }
    public String getBookingStatus() { return bookingStatus; } public void setBookingStatus(String bookingStatus) { this.bookingStatus = bookingStatus; }
    public BigDecimal getFareAmountInr() { return fareAmountInr; } public void setFareAmountInr(BigDecimal fareAmountInr) { this.fareAmountInr = fareAmountInr; }
    public String getCurrency() { return currency; } public void setCurrency(String currency) { this.currency = currency; }
    public boolean isSimulated() { return simulated; } public void setSimulated(boolean simulated) { this.simulated = simulated; }
    public String getNotes() { return notes; } public void setNotes(String notes) { this.notes = notes; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
