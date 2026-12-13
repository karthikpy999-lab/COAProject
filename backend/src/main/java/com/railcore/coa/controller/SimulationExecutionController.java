package com.railcore.coa.controller;

import com.railcore.coa.dto.common.ApiResponse;
import com.railcore.coa.dto.simulation.*;
import com.railcore.coa.service.SimulationExecutionService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/simulations")
public class SimulationExecutionController {
    private final SimulationExecutionService service;
    public SimulationExecutionController(SimulationExecutionService service) { this.service = service; }

    @PostMapping("/cache/run")
    public ResponseEntity<ApiResponse<SimulationRunDetailResponse>> runCache(@Valid @RequestBody CacheRunRequest request, HttpServletRequest http) {
        SimulationRunDetailResponse result = service.runCache(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(result, true, http.getRequestURI()));
    }

    @PostMapping("/vm/run")
    public ResponseEntity<ApiResponse<SimulationRunDetailResponse>> runVm(@Valid @RequestBody VmRunRequest request, HttpServletRequest http) {
        SimulationRunDetailResponse result = service.runVm(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(result, true, http.getRequestURI()));
    }

    @PostMapping("/ieee754/run")
    public ResponseEntity<ApiResponse<SimulationRunDetailResponse>> runIeee754(@Valid @RequestBody Ieee754RunRequest request, HttpServletRequest http) {
        SimulationRunDetailResponse result = service.runIeee754(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(result, true, http.getRequestURI()));
    }

    @PostMapping("/io/run")
    public ResponseEntity<ApiResponse<SimulationRunDetailResponse>> runIo(@Valid @RequestBody IoRunRequest request, HttpServletRequest http) {
        SimulationRunDetailResponse result = service.runIo(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(result, true, http.getRequestURI()));
    }

    @PostMapping("/concurrency/run")
    public ResponseEntity<ApiResponse<SimulationRunDetailResponse>> runConcurrency(@Valid @RequestBody ConcurrencyRunRequest request, HttpServletRequest http) {
        SimulationRunDetailResponse result = service.runConcurrency(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(result, true, http.getRequestURI()));
    }
}
