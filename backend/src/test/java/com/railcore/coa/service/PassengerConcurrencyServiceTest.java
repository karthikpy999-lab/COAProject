package com.railcore.coa.service;

import com.railcore.coa.dto.client.BookingRequest;
import com.railcore.coa.dto.client.RefundRequest;
import com.railcore.coa.entity.SimulatedBookingEntity;
import com.railcore.coa.entity.SimulatedTrainServiceEntity;
import com.railcore.coa.exception.ConflictException;
import com.railcore.coa.repository.SimulatedBookingRepository;
import com.railcore.coa.repository.SimulatedRefundRepository;
import com.railcore.coa.repository.SimulatedTrainServiceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class PassengerConcurrencyServiceTest {

    @Autowired private PassengerSimulationService service;
    @Autowired private SimulatedTrainServiceRepository trainRepo;
    @Autowired private SimulatedBookingRepository bookingRepo;
    @Autowired private SimulatedRefundRepository refundRepo;

    private Long trainId;

    @BeforeEach
    void clean() {
        refundRepo.deleteAll();
        bookingRepo.deleteAll();
        trainRepo.deleteAll();
        SimulatedTrainServiceEntity t = new SimulatedTrainServiceEntity();
        t.setTrainNumber("12007");
        t.setTrainName("Concurrency Test Express (Demo)");
        t.setSourceStationCode("MAS");
        t.setSourceStationName("MGR Chennai Central");
        t.setDestinationStationCode("SBC");
        t.setDestinationStationName("KSR Bengaluru");
        t.setDepartureTime(LocalTime.of(6,0));
        t.setArrivalTime(LocalTime.of(11,0));
        t.setDurationMinutes(300);
        t.setDistanceKm(362);
        t.setRunningDays("Daily");
        t.setClassesJson("[\"CC\",\"2S\"]");
        t.setBaseFareInr(new BigDecimal("850.00"));
        t.setSimulated(true);
        t.setActive(true);
        trainId = trainRepo.save(t).getId();
    }

    @Test
    void concurrentBookingsDoNotExceedSimulatedInventoryForBucket() throws Exception {
        LocalDate date = LocalDate.now().plusDays(5);
        // Fill to leave 1 seat remaining for this deterministic bucket.
        // We compute by probing availability via service: make bookings until only 1 left.
        // Easier: pre-insert CONFIRMED bookings directly for same bucket to consume seats.
        // deterministic for (trainId,date,CC,GENERAL) gives some value; probe with actual service.
        int available = service.availability(reqAvail(date, "CC", "GENERAL", 1)).getSeatsAvailable();
        assertTrue(available > 0, "test requires available seats");
        // consume all but 1
        for (int i = 0; i < available - 1; i++) {
            SimulatedBookingEntity b = baseBooking(date, "CC", "GENERAL");
            b.setPnr("RLCSEED" + i + "A" + trainId);
            bookingRepo.save(b);
        }
        int remaining = service.availability(reqAvail(date, "CC", "GENERAL", 1)).getSeatsAvailable();
        assertEquals(1, remaining, "setup should leave exactly 1 seat");

        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        AtomicInteger success = new AtomicInteger();
        AtomicInteger conflicts = new AtomicInteger();
        List<Future<?>> futures = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            final int idx = i;
            futures.add(pool.submit(() -> {
                ready.countDown();
                start.await(5, TimeUnit.SECONDS);
                try {
                    BookingRequest br = reqBook(date, "CC", "GENERAL", "Concurrent " + idx, "scope-c-" + idx);
                    service.book(br);
                    success.incrementAndGet();
                } catch (ConflictException e) {
                    conflicts.incrementAndGet();
                } catch (Exception e) {
                    // surface unexpected
                    throw new RuntimeException(e);
                }
                return null;
            }));
        }
        assertTrue(ready.await(5, TimeUnit.SECONDS));
        start.countDown();
        for (Future<?> f : futures) f.get(20, TimeUnit.SECONDS);
        pool.shutdown();

        assertEquals(1, success.get(), "exactly one booking should succeed");
        assertEquals(1, conflicts.get(), "exactly one booking should conflict");
        long confirmed = bookingRepo.countByTrainServiceIdAndJourneyDateAndTravelClassAndQuotaAndBookingStatus(trainId, date, "CC", "GENERAL", "CONFIRMED");
        // seeded (available-1) + 1 successful = available
        assertEquals(available, confirmed, "confirmed bookings must not exceed simulated inventory");
    }

    @Test
    void quotaPoolsAreIndependent() throws Exception {
        LocalDate date = LocalDate.now().plusDays(6);
        int generalAvail = service.availability(reqAvail(date, "CC", "GENERAL", 1)).getSeatsAvailable();
        int tatkalAvailBefore = service.availability(reqAvail(date, "CC", "TATKAL", 1)).getSeatsAvailable();
        assertTrue(generalAvail > 0);
        assertTrue(tatkalAvailBefore > 0);

        // book one GENERAL seat
        service.book(reqBook(date, "CC", "GENERAL", "General Pax", "scope-g"));

        int generalAfter = service.availability(reqAvail(date, "CC", "GENERAL", 1)).getSeatsAvailable();
        int tatkalAfter = service.availability(reqAvail(date, "CC", "TATKAL", 1)).getSeatsAvailable();
        assertEquals(generalAvail - 1, generalAfter, "GENERAL should decrease by 1");
        assertEquals(tatkalAvailBefore, tatkalAfter, "TATKAL must remain independent");

        // book one TATKAL seat
        service.book(reqBook(date, "CC", "TATKAL", "Tatkal Pax", "scope-t"));
        int generalAfterTatkal = service.availability(reqAvail(date, "CC", "GENERAL", 1)).getSeatsAvailable();
        int tatkalAfter2 = service.availability(reqAvail(date, "CC", "TATKAL", 1)).getSeatsAvailable();
        assertEquals(generalAfter, generalAfterTatkal, "GENERAL must not be affected by TATKAL booking");
        assertEquals(tatkalAvailBefore - 1, tatkalAfter2);
    }

    @Test
    void concurrentRefundRequestsAreIdempotentAndSingleRefundRow() throws Exception {
        LocalDate date = LocalDate.now().plusDays(7);
        var booking = service.book(reqBook(date, "CC", "GENERAL", "Refund Pax", "scope-r"));
        String pnr = booking.getPnr();

        ExecutorService pool = Executors.newFixedThreadPool(4);
        CountDownLatch ready = new CountDownLatch(4);
        CountDownLatch start = new CountDownLatch(1);
        List<Future<String>> futures = new ArrayList<>();
        AtomicInteger unexpected = new AtomicInteger();
        for (int i = 0; i < 4; i++) {
            futures.add(pool.submit(() -> {
                ready.countDown();
                start.await(5, TimeUnit.SECONDS);
                try {
                    RefundRequest rr = new RefundRequest();
                    rr.setPnr(pnr);
                    rr.setReason("concurrent refund");
                    return service.refund(rr).getRefundReference();
                } catch (Exception e) {
                    unexpected.incrementAndGet();
                    throw e;
                }
            }));
        }
        assertTrue(ready.await(5, TimeUnit.SECONDS));
        start.countDown();
        List<String> refs = new ArrayList<>();
        for (Future<String> f : futures) refs.add(f.get(20, TimeUnit.SECONDS));
        pool.shutdown();

        assertEquals(0, unexpected.get(), "no unexpected exceptions");
        assertEquals(1, refs.stream().distinct().count(), "all responses must share same refund reference");
        assertEquals(1, refundRepo.count(), "exactly one refund row");
        SimulatedBookingEntity stored = bookingRepo.findByPnrIgnoreCase(pnr).orElseThrow();
        assertEquals("REFUNDED", stored.getBookingStatus());
    }

    private com.railcore.coa.dto.client.AvailabilityRequest reqAvail(LocalDate date, String cls, String quota, int passengers) {
        com.railcore.coa.dto.client.AvailabilityRequest a = new com.railcore.coa.dto.client.AvailabilityRequest();
        a.setTrainServiceId(trainId); a.setJourneyDate(date); a.setTravelClass(cls); a.setQuota(quota); a.setPassengers(passengers); return a;
    }
    private BookingRequest reqBook(LocalDate date, String cls, String quota, String name, String scope) {
        BookingRequest b = new BookingRequest();
        b.setClientScopeKey(scope); b.setTrainServiceId(trainId); b.setJourneyDate(date); b.setTravelClass(cls); b.setQuota(quota); b.setPassengerCount(1); b.setPassengerName(name); return b;
    }
    private SimulatedBookingEntity baseBooking(LocalDate date, String cls, String quota) {
        SimulatedBookingEntity b = new SimulatedBookingEntity();
        b.setClientScopeKey("seed-scope");
        b.setTrainService(trainRepo.findById(trainId).orElseThrow());
        b.setTrainNumber("12007"); b.setTrainName("Concurrency Test Express (Demo)");
        b.setSourceStation("MAS - MGR Chennai Central"); b.setDestinationStation("SBC - KSR Bengaluru");
        b.setJourneyDate(date); b.setTravelClass(cls); b.setQuota(quota);
        b.setPassengerCount(1); b.setPassengerName("Seed Pax"); b.setBookingStatus("CONFIRMED");
        b.setFareAmountInr(new BigDecimal("100.00")); b.setCurrency("INR"); b.setSimulated(true);
        return b;
    }
}
