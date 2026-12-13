package com.railcore.coa.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.railcore.coa.dto.client.*;
import com.railcore.coa.entity.SimulatedBookingEntity;
import com.railcore.coa.entity.SimulatedRefundEntity;
import com.railcore.coa.entity.SimulatedTrainServiceEntity;
import com.railcore.coa.exception.BadRequestException;
import com.railcore.coa.exception.ConflictException;
import com.railcore.coa.exception.NotFoundException;
import com.railcore.coa.repository.SimulatedBookingRepository;
import com.railcore.coa.repository.SimulatedRefundRepository;
import com.railcore.coa.repository.SimulatedTrainServiceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PassengerSimulationService {

    private final SimulatedTrainServiceRepository trainRepo;
    private final SimulatedBookingRepository bookingRepo;
    private final SimulatedRefundRepository refundRepo;
    private final ObjectMapper objectMapper;
    private final SecureRandom random = new SecureRandom();

    public PassengerSimulationService(SimulatedTrainServiceRepository trainRepo,
                                      SimulatedBookingRepository bookingRepo,
                                      SimulatedRefundRepository refundRepo,
                                      ObjectMapper objectMapper) {
        this.trainRepo = trainRepo;
        this.bookingRepo = bookingRepo;
        this.refundRepo = refundRepo;
        this.objectMapper = objectMapper;
    }

    @Transactional(readOnly = true)
    public List<TrainSearchResult> search(SearchRequest req) {
        validateSearch(req);
        String from = norm(req.getFromStation());
        String to = norm(req.getToStation());
        return trainRepo.findByActiveTrueOrderByDepartureTimeAsc().stream()
                .filter(t -> matchesStation(from, t.getSourceStationCode(), t.getSourceStationName()))
                .filter(t -> matchesStation(to, t.getDestinationStationCode(), t.getDestinationStationName()))
                .filter(t -> hasClass(t, req.getTravelClass()))
                .map(this::toSearchResult)
                .collect(Collectors.toList());
    }

    @Transactional
    public AvailabilityResponse availability(AvailabilityRequest req) {
        validateAvailability(req);
        // Pessimistic lock serializes availability/read with booking mutations for the same train row.
        SimulatedTrainServiceEntity train = trainRepo.findActiveByIdForUpdate(req.getTrainServiceId())
                .orElseThrow(() -> new NotFoundException("Train service not found: " + req.getTrainServiceId()));
        ensureClassSupported(train, req.getTravelClass());
        return computeAvailabilityLocked(train, req.getJourneyDate(), normalizeClass(req.getTravelClass()), normalizeQuota(req.getQuota()), req.getPassengers());
    }

    @Transactional
    public BookingResponse book(BookingRequest req) {
        validateBooking(req);
        // 1) lock train-service row first. 2) recalculate availability under lock. 3) persist only if still available.
        SimulatedTrainServiceEntity train = trainRepo.findActiveByIdForUpdate(req.getTrainServiceId())
                .orElseThrow(() -> new NotFoundException("Train service not found: " + req.getTrainServiceId()));
        ensureClassSupported(train, req.getTravelClass());
        String travelClass = normalizeClass(req.getTravelClass());
        String quota = normalizeQuota(req.getQuota());
        AvailabilityResponse avail = computeAvailabilityLocked(train, req.getJourneyDate(), travelClass, quota, req.getPassengerCount());
        if ("NOT_AVAILABLE".equals(avail.getStatus()) || avail.getSeatsAvailable() < req.getPassengerCount()) {
            throw new ConflictException("Simulated seats are not available for the selected train/class/date/quota. Please try another option.");
        }

        SimulatedBookingEntity b = new SimulatedBookingEntity();
        b.setPnr(generateUniquePnr());
        b.setClientScopeKey(req.getClientScopeKey().trim());
        b.setTrainService(train);
        b.setTrainNumber(train.getTrainNumber());
        b.setTrainName(train.getTrainName());
        b.setSourceStation(train.getSourceStationCode() + " - " + train.getSourceStationName());
        b.setDestinationStation(train.getDestinationStationCode() + " - " + train.getDestinationStationName());
        b.setJourneyDate(req.getJourneyDate());
        b.setTravelClass(travelClass);
        b.setQuota(quota);
        b.setPassengerCount(req.getPassengerCount());
        b.setPassengerName(req.getPassengerName().trim());
        b.setBookingStatus("CONFIRMED");
        b.setFareAmountInr(calculateFare(train, travelClass, quota, req.getPassengerCount()));
        b.setCurrency("INR");
        b.setSimulated(true);
        b.setNotes("Simulated booking only. No real ticket issued, no payment collected, no real PNR.");
        bookingRepo.save(b);
        return toBookingResponse(b, "Simulated booking confirmed. No real ticket was issued.");
    }

    @Transactional(readOnly = true)
    public BookingResponse getByPnr(String pnr) {
        SimulatedBookingEntity b = bookingRepo.findByPnrIgnoreCase(normalizePnr(pnr))
                .orElseThrow(() -> new NotFoundException("Simulated PNR not found: " + normalizePnr(pnr)));
        BookingResponse resp = toBookingResponse(b, "Simulated PNR lookup result.");
        SimulatedRefundEntity refund = refundRepo.findByBookingId(b.getId()).orElse(null);
        if (refund != null) {
            resp.setMessage("Simulated PNR lookup result. Refund status: " + refund.getRefundStatus() + ".");
        }
        return resp;
    }

    @Transactional
    public RefundResponse refund(RefundRequest req) {
        String pnr = normalizePnr(req.getPnr());
        // Lock booking row so concurrent refunds serialize for same PNR.
        SimulatedBookingEntity booking = bookingRepo.findByPnrForUpdate(pnr)
                .orElseThrow(() -> new NotFoundException("Simulated PNR not found: " + pnr));
        Optional<SimulatedRefundEntity> existing = refundRepo.findByBookingId(booking.getId());
        if (existing.isPresent()) {
            return toRefundResponse(booking, existing.get(), "Simulated refund already processed for this PNR.");
        }
        if ("REFUNDED".equals(booking.getBookingStatus()) || "CANCELLED".equals(booking.getBookingStatus())) {
            throw new ConflictException("Booking is already " + booking.getBookingStatus().toLowerCase(Locale.ROOT) + ".");
        }

        BigDecimal refundAmount = booking.getFareAmountInr().multiply(new BigDecimal("0.75")).setScale(2, RoundingMode.HALF_UP);
        SimulatedRefundEntity refund = new SimulatedRefundEntity();
        refund.setBooking(booking);
        refund.setRefundReference(generateUniqueRefundReference());
        refund.setRefundStatus("COMPLETED");
        refund.setRefundAmountInr(refundAmount);
        refund.setReason(req.getReason() == null || req.getReason().isBlank() ? "Passenger requested simulated cancellation/refund" : req.getReason().trim());
        refund.setSimulated(true);
        refund.setCompletedAt(Instant.now());
        refundRepo.saveAndFlush(refund);

        booking.setBookingStatus("REFUNDED");
        bookingRepo.save(booking);
        return toRefundResponse(booking, refund, "Simulated cancellation/refund completed. No real money was transferred.");
    }

    @Transactional(readOnly = true)
    public List<BookingResponse> history(String clientScopeKey) {
        if (clientScopeKey == null || clientScopeKey.isBlank()) {
            throw new BadRequestException("clientScopeKey is required");
        }
        return bookingRepo.findTop20ByClientScopeKeyOrderByCreatedAtDesc(clientScopeKey.trim()).stream()
                .map(b -> toBookingResponse(b, "Simulated booking history record."))
                .collect(Collectors.toList());
    }

    private void validateSearch(SearchRequest req) {
        if (req.getJourneyDate() == null) throw new BadRequestException("journeyDate is required");
        if (req.getJourneyDate().isBefore(LocalDate.now())) throw new BadRequestException("journeyDate cannot be in the past");
        if (norm(req.getFromStation()).equals(norm(req.getToStation()))) throw new BadRequestException("fromStation and toStation must be different");
        if (req.getPassengers() < 1 || req.getPassengers() > 6) throw new BadRequestException("passengers must be between 1 and 6");
    }
    private void validateAvailability(AvailabilityRequest req) {
        if (req.getJourneyDate() == null) throw new BadRequestException("journeyDate is required");
        if (req.getJourneyDate().isBefore(LocalDate.now())) throw new BadRequestException("journeyDate cannot be in the past");
        if (req.getPassengers() < 1 || req.getPassengers() > 6) throw new BadRequestException("passengers must be between 1 and 6");
    }
    private void validateBooking(BookingRequest req) {
        if (req.getJourneyDate() == null) throw new BadRequestException("journeyDate is required");
        if (req.getJourneyDate().isBefore(LocalDate.now())) throw new BadRequestException("journeyDate cannot be in the past");
        if (req.getPassengerCount() < 1 || req.getPassengerCount() > 6) throw new BadRequestException("passengerCount must be between 1 and 6");
        if (req.getClientScopeKey() == null || req.getClientScopeKey().isBlank()) throw new BadRequestException("clientScopeKey is required");
        if (req.getPassengerName() == null || req.getPassengerName().isBlank()) throw new BadRequestException("passengerName is required");
    }

    /*
     * Must be called only after acquiring the train-service pessimistic lock.
     * Quota is part of the simulated inventory bucket: counts confirmed bookings for the same
     * train + journey date + class + quota.
     */
    private AvailabilityResponse computeAvailabilityLocked(SimulatedTrainServiceEntity train, LocalDate date, String travelClass, String quota, int passengers) {
        int base = 60;
        String cls = normalizeClass(travelClass);
        String q = normalizeQuota(quota);
        long booked = bookingRepo.countByTrainServiceIdAndJourneyDateAndTravelClassAndQuotaAndBookingStatus(
                train.getId(), date, cls, q, "CONFIRMED");
        int deterministic = Math.floorMod(Objects.hash(train.getId(), date, cls, q), 45);
        int seats = Math.max(0, base - deterministic - (int) (booked * passengers));
        String status;
        if (seats >= passengers) status = "AVAILABLE";
        else if (seats > 0) status = "LIMITED";
        else status = "NOT_AVAILABLE";
        AvailabilityResponse r = new AvailabilityResponse();
        r.setTrainServiceId(train.getId()); r.setTrainNumber(train.getTrainNumber()); r.setTrainName(train.getTrainName());
        r.setRoute(train.getSourceStationCode() + " ? " + train.getDestinationStationCode());
        r.setJourneyDate(date); r.setTravelClass(cls); r.setQuota(q);
        r.setPassengers(passengers); r.setStatus(status); r.setSeatsAvailable(seats); r.setSimulated(true);
        r.setMessage("Simulated availability result (illustrative only, not real seat inventory).");
        return r;
    }

    private BigDecimal calculateFare(SimulatedTrainServiceEntity train, String travelClass, String quota, int passengers) {
        double classFactor = switch (normalizeClass(travelClass)) {
            case "1A" -> 2.2;
            case "2A" -> 1.7;
            case "3A" -> 1.35;
            case "CC" -> 1.2;
            case "2S" -> 0.7;
            default -> 1.0; // SL/default
        };
        double quotaFactor = switch (normalizeQuota(quota)) {
            case "TATKAL" -> 1.3;
            case "PREMIUM_TATKAL" -> 1.5;
            default -> 1.0;
        };
        BigDecimal base = train.getBaseFareInr() == null ? new BigDecimal("500") : train.getBaseFareInr();
        return base.multiply(BigDecimal.valueOf(classFactor * quotaFactor * passengers)).setScale(2, RoundingMode.HALF_UP);
    }

    private TrainSearchResult toSearchResult(SimulatedTrainServiceEntity t) {
        TrainSearchResult r = new TrainSearchResult();
        r.setTrainServiceId(t.getId()); r.setTrainNumber(t.getTrainNumber()); r.setTrainName(t.getTrainName());
        r.setSourceStationCode(t.getSourceStationCode()); r.setSourceStationName(t.getSourceStationName());
        r.setDestinationStationCode(t.getDestinationStationCode()); r.setDestinationStationName(t.getDestinationStationName());
        r.setDepartureTime(String.valueOf(t.getDepartureTime())); r.setArrivalTime(String.valueOf(t.getArrivalTime()));
        r.setDurationMinutes(t.getDurationMinutes()); r.setDistanceKm(t.getDistanceKm()); r.setRunningDays(t.getRunningDays());
        r.setClasses(parseClasses(t.getClassesJson())); r.setBaseFareInr(t.getBaseFareInr()); r.setSimulated(true);
        r.setLabel("Illustrative demo train (not live schedule)");
        return r;
    }

    private BookingResponse toBookingResponse(SimulatedBookingEntity b, String message) {
        BookingResponse r = new BookingResponse();
        r.setPnr(b.getPnr()); r.setBookingStatus(b.getBookingStatus()); r.setClientScopeKey(b.getClientScopeKey());
        r.setTrainServiceId(b.getTrainService() != null ? b.getTrainService().getId() : null);
        r.setTrainNumber(b.getTrainNumber()); r.setTrainName(b.getTrainName()); r.setSourceStation(b.getSourceStation());
        r.setDestinationStation(b.getDestinationStation()); r.setJourneyDate(b.getJourneyDate()); r.setTravelClass(b.getTravelClass());
        r.setQuota(b.getQuota()); r.setPassengerCount(b.getPassengerCount()); r.setPassengerName(b.getPassengerName());
        r.setFareAmountInr(b.getFareAmountInr()); r.setCurrency(b.getCurrency()); r.setSimulated(true); r.setMessage(message);
        r.setCreatedAt(b.getCreatedAt());
        return r;
    }

    private RefundResponse toRefundResponse(SimulatedBookingEntity booking, SimulatedRefundEntity refund, String message) {
        RefundResponse r = new RefundResponse();
        r.setPnr(booking.getPnr()); r.setRefundReference(refund.getRefundReference()); r.setRefundStatus(refund.getRefundStatus());
        r.setBookingStatus(booking.getBookingStatus()); r.setRefundAmountInr(refund.getRefundAmountInr()); r.setCurrency(booking.getCurrency());
        r.setReason(refund.getReason()); r.setSimulated(true); r.setMessage(message); r.setCompletedAt(refund.getCompletedAt());
        return r;
    }

    private boolean matchesStation(String input, String code, String name) {
        String in = input.toUpperCase(Locale.ROOT);
        return code.toUpperCase(Locale.ROOT).contains(in) || name.toUpperCase(Locale.ROOT).contains(in) || in.contains(code.toUpperCase(Locale.ROOT));
    }
    private boolean hasClass(SimulatedTrainServiceEntity t, String travelClass) {
        String want = normalizeClass(travelClass);
        return parseClasses(t.getClassesJson()).stream().anyMatch(c -> {
            String have = normalizeClass(c);
            return have.equalsIgnoreCase(want) || want.contains(have) || have.contains(want);
        });
    }
    private void ensureClassSupported(SimulatedTrainServiceEntity t, String travelClass) {
        if (!hasClass(t, travelClass)) throw new BadRequestException("Selected travel class is not available for this train");
    }
    private List<String> parseClasses(String json) {
        if (json == null || json.isBlank()) return List.of("SL");
        try { return objectMapper.readValue(json, new TypeReference<List<String>>() {}); }
        catch (Exception e) {
            try {
                String unquoted = objectMapper.readValue(json, String.class);
                return objectMapper.readValue(unquoted, new TypeReference<List<String>>() {});
            } catch (Exception ignored) { }
            java.util.regex.Matcher m = java.util.regex.Pattern.compile("[A-Za-z0-9]+").matcher(json);
            List<String> out = new ArrayList<>();
            while (m.find()) out.add(m.group());
            out.removeIf(x -> x.isBlank());
            return out.isEmpty() ? List.of("SL") : out;
        }
    }
    private String norm(String s) { return s == null ? "" : s.trim(); }
    private String normalizePnr(String pnr) {
        if (pnr == null || pnr.isBlank()) throw new BadRequestException("pnr is required");
        return pnr.trim().toUpperCase(Locale.ROOT);
    }
    private String normalizeClass(String v) {
        if (v == null) return "";
        String t = v.trim().toUpperCase(Locale.ROOT);
        if (t.contains("1A") || t.contains("FIRST")) return "1A";
        if (t.contains("2A")) return "2A";
        if (t.contains("3A")) return "3A";
        if (t.contains("SL") || t.contains("SLEEPER")) return "SL";
        if (t.contains("CC") || t.contains("CHAIR")) return "CC";
        if (t.contains("2S") || t.contains("SECOND")) return "2S";
        return t;
    }
    private String normalizeQuota(String v) {
        if (v == null) return "";
        String t = v.trim().toUpperCase(Locale.ROOT).replace('_',' ');
        if (t.contains("PREMIUM")) return "PREMIUM_TATKAL";
        if (t.contains("TATKAL")) return "TATKAL";
        if (t.contains("LADIES")) return "LADIES";
        if (t.contains("SENIOR")) return "SENIOR_CITIZEN";
        if (t.contains("DIVYANG") || t.contains("PWD")) return "DIVYANGJAN";
        return "GENERAL";
    }
    private String generateUniquePnr() {
        for (int i = 0; i < 20; i++) {
            String pnr = "RLC" + Long.toString(System.nanoTime(), 36).toUpperCase(Locale.ROOT) + randomSuffix(4);
            if (pnr.length() > 20) pnr = pnr.substring(0, 20);
            if (!bookingRepo.existsByPnr(pnr)) return pnr;
        }
        throw new ConflictException("Unable to generate unique synthetic PNR; please retry");
    }
    private String generateUniqueRefundReference() {
        for (int i = 0; i < 20; i++) {
            String ref = "RFR" + Long.toString(System.nanoTime(), 36).toUpperCase(Locale.ROOT) + randomSuffix(3);
            if (!refundRepo.existsByRefundReference(ref)) return ref;
        }
        throw new ConflictException("Unable to generate unique refund reference; please retry");
    }
    private String randomSuffix(int n) {
        final String chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) sb.append(chars.charAt(random.nextInt(chars.length())));
        return sb.toString();
    }
}
