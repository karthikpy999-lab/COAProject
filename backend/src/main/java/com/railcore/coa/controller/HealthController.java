package com.railcore.coa.controller;

import com.railcore.coa.dto.common.ApiResponse;
import com.railcore.coa.dto.common.HealthResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class HealthController {

    private final JdbcTemplate jdbcTemplate;
    private final String appName;

    public HealthController(JdbcTemplate jdbcTemplate,
                            @Value("${spring.application.name:railcore-coa-backend}") String appName) {
        this.jdbcTemplate = jdbcTemplate;
        this.appName = appName;
    }

    @GetMapping("/health")
    public ApiResponse<HealthResponse> health(HttpServletRequest request) {
        boolean dbOk = false;
        try {
            Integer one = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
            dbOk = Integer.valueOf(1).equals(one);
        } catch (Exception ignored) {
            dbOk = false;
        }

        HealthResponse data = new HealthResponse();
        data.setStatus(dbOk ? "UP" : "DEGRADED");
        data.setApplication(appName);
        data.setVersion("0.1.0-SNAPSHOT");
        data.setDatabaseConnected(dbOk);
        data.setTimestamp(Instant.now());
        Map<String, String> notes = new LinkedHashMap<>();
        notes.put("mode", "ACADEMIC_SIMULATION");
        notes.put("simulatedData", "No real railway schedules, bookings, or ticket inventory");
        data.setNotes(notes);

        return ApiResponse.ok(data, false, request.getRequestURI());
    }
}
