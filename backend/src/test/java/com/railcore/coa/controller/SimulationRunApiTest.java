package com.railcore.coa.controller;

import com.railcore.coa.entity.ModuleType;
import com.railcore.coa.entity.SimulationRunEntity;
import com.railcore.coa.entity.SimulationStatus;
import com.railcore.coa.repository.SimulationRunRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SimulationRunApiTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private SimulationRunRepository runRepository;
    @Autowired private com.railcore.coa.repository.CacheSimulationResultRepository cacheRepo;
    @Autowired private com.railcore.coa.repository.VmSimulationResultRepository vmRepo;
    @Autowired private com.railcore.coa.repository.Ieee754ResultRepository ieeeRepo;
    @Autowired private com.railcore.coa.repository.IoSimulationResultRepository ioRepo;
    @Autowired private com.railcore.coa.repository.ConcurrencySimulationResultRepository concRepo;

    @BeforeEach
    void clean() {
        cacheRepo.deleteAll(); vmRepo.deleteAll(); ieeeRepo.deleteAll(); ioRepo.deleteAll(); concRepo.deleteAll();
        runRepository.deleteAll();
    }

    @Test
    void listAndSummaryWorkWithPersistedRuns() throws Exception {
        SimulationRunEntity run = new SimulationRunEntity();
        run.setModuleType(ModuleType.CACHE);
        run.setStatus(SimulationStatus.SUCCESS);
        run.setSimulated(true);
        run.setStartedAt(Instant.now());
        run.setCompletedAt(Instant.now());
        run.setDurationMs(5L);
        runRepository.save(run);

        mockMvc.perform(get("/api/v1/simulations/runs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data", hasSize(1)));

        mockMvc.perform(get("/api/v1/simulations/runs?page=0&size=10&moduleType=CACHE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.items", hasSize(1)))
                .andExpect(jsonPath("$.data.totalElements").value(1));

        mockMvc.perform(get("/api/v1/metrics/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalRuns").value(1))
                .andExpect(jsonPath("$.data.successfulRuns").value(1))
                .andExpect(jsonPath("$.data.simulated").value(true));

        mockMvc.perform(get("/api/v1/metrics/CACHE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.moduleType").value("CACHE"))
                .andExpect(jsonPath("$.data.totalRuns").value(1));
    }
}
