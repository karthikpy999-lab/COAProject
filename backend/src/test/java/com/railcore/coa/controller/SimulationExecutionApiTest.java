package com.railcore.coa.controller;

import com.railcore.coa.entity.ModuleType;
import com.railcore.coa.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SimulationExecutionApiTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private SimulationRunRepository runRepository;
    @Autowired private CacheSimulationResultRepository cacheRepo;
    @Autowired private VmSimulationResultRepository vmRepo;
    @Autowired private Ieee754ResultRepository ieeeRepo;
    @Autowired private IoSimulationResultRepository ioRepo;
    @Autowired private ConcurrencySimulationResultRepository concRepo;

    @BeforeEach
    void clean() {
        cacheRepo.deleteAll(); vmRepo.deleteAll(); ieeeRepo.deleteAll(); ioRepo.deleteAll(); concRepo.deleteAll();
        runRepository.deleteAll();
    }

    @Test
    void runCachePersistsAndReturnsMetrics() throws Exception {
        String body = """
            {"name":"cache-run","mappingType":"DIRECT_MAPPED","cacheSizeBytes":64,"blockSizeBytes":16,"associativity":1,
             "replacementPolicy":"LRU","writePolicy":"WRITE_THROUGH","hitLatencyCycles":1,"missPenaltyCycles":10,
             "accesses":[{"address":0,"type":"READ"},{"address":16,"type":"READ"},{"address":0,"type":"READ"},{"address":32,"type":"READ"}]}
            """;
        MvcResult r = mockMvc.perform(post("/api/v1/simulations/cache/run").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.moduleType").value("CACHE"))
                .andExpect(jsonPath("$.data.status").value("SUCCESS"))
                .andExpect(jsonPath("$.data.result.hits").value(1))
                .andExpect(jsonPath("$.data.result.misses").value(3))
                .andExpect(jsonPath("$.data.result.hitRatio").value(0.25))
                .andExpect(jsonPath("$.data.result.amatCycles").exists())
                .andReturn();
        String json = r.getResponse().getContentAsString();
        String id = json.replaceAll(".*\"id\":(\\d+).*", "$1");

        mockMvc.perform(get("/api/v1/simulations/runs/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.moduleType").value("CACHE"))
                .andExpect(jsonPath("$.data.result.persistedCacheResultId", notNullValue()));

        mockMvc.perform(get("/api/v1/metrics/CACHE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.metrics.persistedResultRows").value(1))
                .andExpect(jsonPath("$.data.metrics.totalHits").value(1));

        org.junit.jupiter.api.Assertions.assertEquals(1, cacheRepo.count());
        org.junit.jupiter.api.Assertions.assertEquals(1, runRepository.count());
    }

    @Test
    void runVmPersistsAndReturnsMetrics() throws Exception {
        String body = """
            {"name":"vm-run","pageSizeBytes":16,"frameCount":2,"tlbEntries":2,"pageReplacementPolicy":"FIFO","tlbReplacementPolicy":"FIFO",
             "tlbHitLatencyNs":1,"memoryAccessLatencyNs":100,"pageFaultPenaltyNs":100000,
             "virtualAddresses":[0,16,32,0,16,48]}
            """;
        mockMvc.perform(post("/api/v1/simulations/vm/run").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.moduleType").value("VM"))
                .andExpect(jsonPath("$.data.result.totalReferences").value(6))
                .andExpect(jsonPath("$.data.result.tlbHits", greaterThanOrEqualTo(0)))
                .andExpect(jsonPath("$.data.result.pageFaults", greaterThan(0)))
                .andExpect(jsonPath("$.data.result.effectiveAccessTimeNs", greaterThan(0.0)));
        org.junit.jupiter.api.Assertions.assertEquals(1, vmRepo.count());
    }

    @Test
    void runIeee754PersistsAndReturnsBits() throws Exception {
        String body = """
            {"name":"ieee-add","operation":"ADD","operandA":0.1,"operandB":0.2}
            """;
        mockMvc.perform(post("/api/v1/simulations/ieee754/run").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.moduleType").value("IEEE754"))
                .andExpect(jsonPath("$.data.result.operation").value("ADD"))
                .andExpect(jsonPath("$.data.result.ieee754.hex", not(emptyOrNullString())))
                .andExpect(jsonPath("$.data.result.ieee754.mantissaBits", hasLength(23)))
                .andExpect(jsonPath("$.data.result.roundingErrorAbs").isNumber());
        org.junit.jupiter.api.Assertions.assertEquals(1, ieeeRepo.count());
    }

    @Test
    void runIoPersistsAndReturnsMetrics() throws Exception {
        String body = """
            {"name":"io-dma","ioMode":"DMA","dmaMode":"BURST","dataSizeBytes":1024,"dmaSetupCycles":50,"dmaCyclesPerByte":1,"interruptServiceCycles":20}
            """;
        mockMvc.perform(post("/api/v1/simulations/io/run").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.moduleType").value("IO_DMA"))
                .andExpect(jsonPath("$.data.result.totalCycles").value(1094))
                .andExpect(jsonPath("$.data.result.cpuBusyCycles").value(70))
                .andExpect(jsonPath("$.data.result.interruptCount").value(1));
        org.junit.jupiter.api.Assertions.assertEquals(1, ioRepo.count());
    }

    @Test
    void runConcurrencyPersistsAndReturnsComparison() throws Exception {
        String body = """
            {"name":"conc-run","workers":4,"schedulingOverheadCyclesPerTask":2,"contextSwitchCycles":1,"taskCycleCosts":[100,100,100,100,100,100,100,100]}
            """;
        mockMvc.perform(post("/api/v1/simulations/concurrency/run").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.moduleType").value("CONCURRENCY"))
                .andExpect(jsonPath("$.data.result.sequential.makespanCycles").value(816))
                .andExpect(jsonPath("$.data.result.speedup", greaterThan(1.0)))
                .andExpect(jsonPath("$.data.result.completedTaskCount").value(8));
        org.junit.jupiter.api.Assertions.assertEquals(1, concRepo.count());
    }

    @Test
    void invalidCacheRequestReturnsBadRequest() throws Exception {
        String body = """
            {"name":"bad","mappingType":"DIRECT_MAPPED","cacheSizeBytes":64,"blockSizeBytes":16,"associativity":1,
             "replacementPolicy":"LRU","writePolicy":"WRITE_THROUGH","accesses":[]}
            """;
        mockMvc.perform(post("/api/v1/simulations/cache/run").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("BAD_REQUEST"));
        org.junit.jupiter.api.Assertions.assertEquals(0, runRepository.count());
        org.junit.jupiter.api.Assertions.assertEquals(0, cacheRepo.count());
    }

    @Test
    void invalidVmRequestReturnsBadRequestAndPersistsNothing() throws Exception {
        String req = """
                {"name":"bad-vm","pageSizeBytes":16,"frameCount":4,"tlbEntries":2,"pageReplacementPolicy":"LRU","tlbReplacementPolicy":"LRU","tlbHitLatencyNs":1,"memoryAccessLatencyNs":100,"pageFaultPenaltyNs":100000,"virtualAddresses":[]}
                """;
        mockMvc.perform(post("/api/v1/simulations/vm/run").contentType(MediaType.APPLICATION_JSON).content(req))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("BAD_REQUEST"));
        org.junit.jupiter.api.Assertions.assertEquals(0, runRepository.count());
        org.junit.jupiter.api.Assertions.assertEquals(0, vmRepo.count());
    }

    @Test
    void invalidIeee754RequestReturnsBadRequestAndPersistsNothing() throws Exception {
        String req = """
                {"name":"bad-ieee","operation":"ADD","operandA":1.0}
                """;
        mockMvc.perform(post("/api/v1/simulations/ieee754/run").contentType(MediaType.APPLICATION_JSON).content(req))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("BAD_REQUEST"));
        org.junit.jupiter.api.Assertions.assertEquals(0, runRepository.count());
        org.junit.jupiter.api.Assertions.assertEquals(0, ieeeRepo.count());
    }

    @Test
    void invalidIoRequestReturnsBadRequestAndPersistsNothing() throws Exception {
        String req = """
                {"name":"bad-io","ioMode":"DMA","dataSizeBytes":1024,"bytesPerTransferUnit":4,"cyclesPerTransferUnit":5,"interruptServiceCycles":20,"interruptOverheadCyclesPerTransfer":2,"dmaSetupCycles":50,"dmaCyclesPerByte":1,"busArbitrationCyclesPerBurst":1,"cpuCyclesPerByteDuringCycleSteal":0}
                """;
        mockMvc.perform(post("/api/v1/simulations/io/run").contentType(MediaType.APPLICATION_JSON).content(req))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("BAD_REQUEST"));
        org.junit.jupiter.api.Assertions.assertEquals(0, runRepository.count());
        org.junit.jupiter.api.Assertions.assertEquals(0, ioRepo.count());
    }

    @Test
    void invalidConcurrencyRequestReturnsBadRequestAndPersistsNothing() throws Exception {
        String req = """
                {"name":"bad-conc","workers":4,"schedulingOverheadCyclesPerTask":2,"contextSwitchCycles":1,"taskCycleCosts":[]}
                """;
        mockMvc.perform(post("/api/v1/simulations/concurrency/run").contentType(MediaType.APPLICATION_JSON).content(req))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("BAD_REQUEST"));
        org.junit.jupiter.api.Assertions.assertEquals(0, runRepository.count());
        org.junit.jupiter.api.Assertions.assertEquals(0, concRepo.count());
    }

    @Test
    void missingRunReturnsNotFound() throws Exception {
        mockMvc.perform(get("/api/v1/simulations/runs/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("NOT_FOUND"));
    }
}
