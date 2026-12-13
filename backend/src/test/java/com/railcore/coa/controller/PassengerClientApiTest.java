package com.railcore.coa.controller;

import com.railcore.coa.entity.SimulatedTrainServiceEntity;
import com.railcore.coa.repository.SimulatedBookingRepository;
import com.railcore.coa.repository.SimulatedRefundRepository;
import com.railcore.coa.repository.SimulatedTrainServiceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class PassengerClientApiTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private SimulatedTrainServiceRepository trainRepo;
    @Autowired private SimulatedBookingRepository bookingRepo;
    @Autowired private SimulatedRefundRepository refundRepo;

    @BeforeEach
    void clean() {
        refundRepo.deleteAll();
        bookingRepo.deleteAll();
        trainRepo.deleteAll();
        SimulatedTrainServiceEntity t = new SimulatedTrainServiceEntity();
        t.setTrainNumber("12007");
        t.setTrainName("Shatabdi Express (Demo)");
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
        trainRepo.save(t);
    }

    @Test
    void fullPassengerFlowWorks() throws Exception {
        String journeyDate = LocalDate.now().plusDays(2).toString();
        org.junit.jupiter.api.Assertions.assertEquals(1, trainRepo.count(), "seed train should exist");

        String searchRes = mockMvc.perform(post("/api/v1/client/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fromStation\":\"MAS\",\"toStation\":\"SBC\",\"journeyDate\":\""+journeyDate+"\",\"travelClass\":\"CC\",\"quota\":\"GENERAL\",\"passengers\":1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.simulated").value(true))
                .andReturn().getResponse().getContentAsString();
        System.out.println("SEARCH_RES="+searchRes);
        org.junit.jupiter.api.Assertions.assertTrue(searchRes.contains("12007"), searchRes);

        Long trainId = trainRepo.findAll().get(0).getId();

        mockMvc.perform(post("/api/v1/client/availability")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"trainServiceId\":"+trainId+",\"journeyDate\":\""+journeyDate+"\",\"travelClass\":\"CC\",\"quota\":\"GENERAL\",\"passengers\":1}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.simulated").value(true))
                .andExpect(jsonPath("$.data.status", anyOf(is("AVAILABLE"), is("LIMITED"), is("NOT_AVAILABLE"))));

        String bookingBody = "{\"clientScopeKey\":\"demo-scope-1\",\"trainServiceId\":"+trainId+",\"journeyDate\":\""+journeyDate+"\",\"travelClass\":\"CC\",\"quota\":\"GENERAL\",\"passengerCount\":1,\"passengerName\":\"Test Passenger\"}";
        String bookingResp = mockMvc.perform(post("/api/v1/client/bookings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(bookingBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.simulated").value(true))
                .andExpect(jsonPath("$.data.pnr", not(emptyOrNullString())))
                .andExpect(jsonPath("$.data.bookingStatus").value("CONFIRMED"))
                .andReturn().getResponse().getContentAsString();
        String pnr = bookingResp.split("\"pnr\":\"")[1].split("\"")[0];
        org.junit.jupiter.api.Assertions.assertFalse(pnr.isBlank(), "pnr should be present: " + bookingResp);

        mockMvc.perform(get("/api/v1/client/pnr/" + pnr))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.pnr").value(pnr))
                .andExpect(jsonPath("$.data.bookingStatus").value("CONFIRMED"));

        mockMvc.perform(get("/api/v1/client/history").param("clientScopeKey", "demo-scope-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)))
                .andExpect(jsonPath("$.data[0].pnr").value(pnr));

        mockMvc.perform(post("/api/v1/client/refunds")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"pnr\":\""+pnr+"\",\"reason\":\"Plan changed\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.refundStatus").value("COMPLETED"))
                .andExpect(jsonPath("$.data.bookingStatus").value("REFUNDED"))
                .andExpect(jsonPath("$.data.simulated").value(true));

        mockMvc.perform(get("/api/v1/client/pnr/" + pnr))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.bookingStatus").value("REFUNDED"));
    }

    @Test
    void invalidSearchAndMissingPnrHandled() throws Exception {
        String yesterday = LocalDate.now().minusDays(1).toString();
        mockMvc.perform(post("/api/v1/client/search")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"fromStation\":\"MAS\",\"toStation\":\"MAS\",\"journeyDate\":\""+yesterday+"\",\"travelClass\":\"CC\",\"quota\":\"GENERAL\",\"passengers\":1}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/api/v1/client/pnr/NOPE123"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("NOT_FOUND"));
    }
}
