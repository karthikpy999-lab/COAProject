package com.railcore.coa.controller;

import com.railcore.coa.dto.common.ApiResponse;
import com.railcore.coa.dto.config.SimulationConfigRequest;
import com.railcore.coa.dto.config.SimulationConfigResponse;
import com.railcore.coa.entity.ModuleType;
import com.railcore.coa.service.SimulationConfigService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/configs")
public class SimulationConfigController {

    private final SimulationConfigService service;

    public SimulationConfigController(SimulationConfigService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<SimulationConfigResponse>> create(@Valid @RequestBody SimulationConfigRequest request,
                                                                        HttpServletRequest httpRequest) {
        SimulationConfigResponse data = service.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(data, false, httpRequest.getRequestURI()));
    }

    @GetMapping
    public ApiResponse<List<SimulationConfigResponse>> list(@RequestParam(required = false) ModuleType moduleType,
                                                            HttpServletRequest request) {
        return ApiResponse.ok(service.list(moduleType), false, request.getRequestURI());
    }

    @GetMapping("/{id}")
    public ApiResponse<SimulationConfigResponse> get(@PathVariable Long id, HttpServletRequest request) {
        return ApiResponse.ok(service.get(id), false, request.getRequestURI());
    }

    @PutMapping("/{id}")
    public ApiResponse<SimulationConfigResponse> update(@PathVariable Long id,
                                                        @Valid @RequestBody SimulationConfigRequest body,
                                                        HttpServletRequest request) {
        return ApiResponse.ok(service.update(id, body), false, request.getRequestURI());
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> delete(@PathVariable Long id, HttpServletRequest request) {
        service.delete(id);
        return ApiResponse.ok(null, false, request.getRequestURI());
    }
}
