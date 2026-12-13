package com.railcore.coa.controller;

import com.railcore.coa.dto.common.ApiResponse;
import com.railcore.coa.dto.simulation.SimulationRunDetailResponse;
import com.railcore.coa.entity.ModuleType;
import com.railcore.coa.service.SimulationRunService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class SimulationRunController {

    private final SimulationRunService service;

    public SimulationRunController(SimulationRunService service) {
        this.service = service;
    }

    @GetMapping("/simulations/runs")
    public ApiResponse<?> listRuns(@RequestParam(required = false) ModuleType moduleType,
                                   @RequestParam(required = false) Integer page,
                                   @RequestParam(required = false) Integer size,
                                   HttpServletRequest request) {
        if (page == null && size == null) {
            return ApiResponse.ok(service.listRecent(moduleType), true, request.getRequestURI());
        }
        int p = page == null ? 0 : page;
        int s = size == null ? 20 : size;
        return ApiResponse.ok(service.listRecentPaged(moduleType, p, s), true, request.getRequestURI());
    }

    @GetMapping("/simulations/runs/{id}")
    public ApiResponse<SimulationRunDetailResponse> getRun(@PathVariable Long id, HttpServletRequest request) {
        return ApiResponse.ok(service.get(id), true, request.getRequestURI());
    }

    @GetMapping("/metrics/summary")
    public ApiResponse<Map<String, Object>> summary(HttpServletRequest request) {
        return ApiResponse.ok(service.summary(), true, request.getRequestURI());
    }

    @GetMapping("/metrics/{moduleType}")
    public ApiResponse<Map<String, Object>> moduleMetrics(@PathVariable ModuleType moduleType, HttpServletRequest request) {
        return ApiResponse.ok(service.moduleMetrics(moduleType), true, request.getRequestURI());
    }
}
