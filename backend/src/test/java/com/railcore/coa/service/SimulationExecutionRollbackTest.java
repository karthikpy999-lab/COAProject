package com.railcore.coa.service;

import com.railcore.coa.repository.CacheSimulationResultRepository;
import com.railcore.coa.repository.ConcurrencySimulationResultRepository;
import com.railcore.coa.repository.Ieee754ResultRepository;
import com.railcore.coa.repository.IoSimulationResultRepository;
import com.railcore.coa.repository.SimulationRunRepository;
import com.railcore.coa.repository.VmSimulationResultRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SimulationExecutionRollbackTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private SimulationRunRepository runRepo;
    @Autowired private VmSimulationResultRepository vmRepo;
    @Autowired private Ieee754ResultRepository ieeeRepo;
    @Autowired private IoSimulationResultRepository ioRepo;
    @Autowired private ConcurrencySimulationResultRepository concRepo;

    @MockBean
    private CacheSimulationResultRepository cacheRepo;

    @BeforeEach
    void clean() {
        concRepo.deleteAll(); ioRepo.deleteAll(); ieeeRepo.deleteAll(); vmRepo.deleteAll();
        runRepo.deleteAll();
    }

    @Test
    void dbFailureDuringResultSaveRollsBackRunRecord() throws Exception {
        when(cacheRepo.save(any())).thenThrow(new RuntimeException("simulated DB failure"));

        String req = "{"
                + "\"name\":\"rollback-cache\","
                + "\"mappingType\":\"DIRECT_MAPPED\","
                + "\"cacheSizeBytes\":64,"
                + "\"blockSizeBytes\":16,"
                + "\"associativity\":1,"
                + "\"replacementPolicy\":\"LRU\","
                + "\"writePolicy\":\"WRITE_THROUGH\","
                + "\"hitLatencyCycles\":1,"
                + "\"missPenaltyCycles\":10,"
                + "\"accesses\":[{\"address\":0,\"type\":\"READ\"},{\"address\":16,\"type\":\"READ\"}]"
                + "}";

        mockMvc.perform(post("/api/v1/simulations/cache/run").contentType(MediaType.APPLICATION_JSON).content(req))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error.code").value("INTERNAL_ERROR"));

        assertThat(runRepo.count()).isZero();
    }
}