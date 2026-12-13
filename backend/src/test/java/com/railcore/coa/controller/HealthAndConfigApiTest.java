package com.railcore.coa.controller;

import com.railcore.coa.repository.SimulationConfigRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@org.springframework.test.context.ActiveProfiles("test")
@AutoConfigureMockMvc
class HealthAndConfigApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private SimulationConfigRepository configRepository;

    @BeforeEach
    void clean() {
        configRepository.deleteAll();
    }

    @Test
    void healthEndpointReturnsUp() throws Exception {
        mockMvc.perform(get("/api/v1/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("UP"))
                .andExpect(jsonPath("$.data.databaseConnected").value(true))
                .andExpect(jsonPath("$.data.notes.mode").value("ACADEMIC_SIMULATION"));
    }

    @Test
    void metaEndpointReturnsConfigOptions() throws Exception {
        mockMvc.perform(get("/api/v1/meta/config-options"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.cache.mappingTypes", hasItems("DIRECT_MAPPED", "SET_ASSOCIATIVE", "FULLY_ASSOCIATIVE")))
                .andExpect(jsonPath("$.data.passengerOperations.implementedInPhaseF").value(true))
                .andExpect(jsonPath("$.data.passengerOperations.endpoints", hasItem("POST /api/v1/client/search")));
    }

    @Test
    void createGetUpdateDeleteConfig() throws Exception {
        String body = """
                {
                  "name": "Cache Demo A",
                  "moduleType": "CACHE",
                  "description": "demo",
                  "config": {"mappingType":"DIRECT_MAPPED","blockSizeBytes":16}
                }
                """;

        String locationCreated = mockMvc.perform(post("/api/v1/configs")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.id", notNullValue()))
                .andExpect(jsonPath("$.data.name").value("Cache Demo A"))
                .andReturn().getResponse().getContentAsString();

        // extract id via simple parse
        String id = locationCreated.replaceAll(".*\\\"id\\\":(\\d+).*", "$1");

        mockMvc.perform(get("/api/v1/configs/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.moduleType").value("CACHE"));

        String update = """
                {
                  "name": "Cache Demo A2",
                  "moduleType": "CACHE",
                  "description": "updated",
                  "config": {"mappingType":"SET_ASSOCIATIVE","blockSizeBytes":32}
                }
                """;
        mockMvc.perform(put("/api/v1/configs/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(update))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.name").value("Cache Demo A2"));

        mockMvc.perform(get("/api/v1/configs?moduleType=CACHE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", hasSize(1)));

        mockMvc.perform(delete("/api/v1/configs/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));

        mockMvc.perform(get("/api/v1/configs/" + id))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("NOT_FOUND"));
    }

    @Test
    void validationErrorIsConsistent() throws Exception {
        String bad = """
                {"name":"","moduleType":"CACHE","config":{}}
                """;
        mockMvc.perform(post("/api/v1/configs").contentType(MediaType.APPLICATION_JSON).content(bad))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.error.details", not(empty())));
    }
}

