package com.railcore.coa.controller;

import com.railcore.coa.dto.common.ApiResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/meta")
public class MetaController {

    @GetMapping("/config-options")
    public ApiResponse<Map<String, Object>> configOptions(HttpServletRequest request) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("simulated", true);
        data.put("measurementNote", "All simulation outputs are modelled COA metrics; no real hardware counters are measured.");
        data.put("modules", List.of("CACHE", "VM", "IEEE754", "IO_DMA", "CONCURRENCY", "FULL"));

        Map<String, Object> cache = new LinkedHashMap<>();
        cache.put("mappingTypes", List.of("DIRECT_MAPPED", "SET_ASSOCIATIVE", "FULLY_ASSOCIATIVE"));
        cache.put("replacementPolicies", List.of("LRU", "FIFO", "RANDOM"));
        cache.put("writePolicies", List.of("WRITE_THROUGH", "WRITE_BACK"));
        cache.put("constraints", Map.of("blockSizeBytes", "power of two, > 0", "cacheSizeBytes", "multiple of block size", "setAssociativity", ">=1 for set-associative"));
        data.put("cache", cache);

        Map<String, Object> vm = new LinkedHashMap<>();
        vm.put("pageReplacementPolicies", List.of("FIFO", "LRU"));
        vm.put("constraints", Map.of("pageSizeBytes", "power of two, > 0", "frameCount", "> 0", "tlbEntries", "> 0"));
        data.put("vm", vm);

        Map<String, Object> io = new LinkedHashMap<>();
        io.put("ioModes", List.of("PROGRAMMED_IO", "INTERRUPT_DRIVEN", "DMA"));
        io.put("dmaModes", List.of("BURST", "CYCLE_STEALING"));
        data.put("ioDma", io);

        Map<String, Object> concurrency = new LinkedHashMap<>();
        concurrency.put("workloadProfiles", List.of("READ_HEAVY", "WRITE_HEAVY", "MIXED", "BURST"));
        concurrency.put("constraints", Map.of("workerCount", "1..64", "requestCount", "1..10000"));
        data.put("concurrency", concurrency);

        Map<String, Object> passengerOps = new LinkedHashMap<>();
        passengerOps.put("implementedInPhaseF", true);
        passengerOps.put("endpoints", List.of(
                "POST /api/v1/client/search",
                "POST /api/v1/client/availability",
                "POST /api/v1/client/bookings",
                "GET /api/v1/client/pnr/{pnr}",
                "POST /api/v1/client/refunds",
                "GET /api/v1/client/history?clientScopeKey=..."
        ));
        passengerOps.put("note", "Simulated-only passenger operations. Illustrative trains/availability/bookings/PNR/refunds/history only. No real railway data, no payments, no real ticket issuance.");
        data.put("passengerOperations", passengerOps);

        return ApiResponse.ok(data, false, request.getRequestURI());
    }
}
