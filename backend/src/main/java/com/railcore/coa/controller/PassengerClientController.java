package com.railcore.coa.controller;

import com.railcore.coa.dto.client.*;
import com.railcore.coa.dto.common.ApiResponse;
import com.railcore.coa.service.PassengerSimulationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/client")
public class PassengerClientController {

    private final PassengerSimulationService service;

    public PassengerClientController(PassengerSimulationService service) {
        this.service = service;
    }

    @PostMapping("/search")
    public ApiResponse<List<TrainSearchResult>> search(@Valid @RequestBody SearchRequest request, HttpServletRequest http) {
        return ApiResponse.ok(service.search(request), true, http.getRequestURI());
    }

    @PostMapping("/availability")
    public ApiResponse<AvailabilityResponse> availability(@Valid @RequestBody AvailabilityRequest request, HttpServletRequest http) {
        return ApiResponse.ok(service.availability(request), true, http.getRequestURI());
    }

    @PostMapping("/bookings")
    public ResponseEntity<ApiResponse<BookingResponse>> book(@Valid @RequestBody BookingRequest request, HttpServletRequest http) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(service.book(request), true, http.getRequestURI()));
    }

    @GetMapping("/pnr/{pnr}")
    public ApiResponse<BookingResponse> pnr(@PathVariable String pnr, HttpServletRequest http) {
        return ApiResponse.ok(service.getByPnr(pnr), true, http.getRequestURI());
    }

    @PostMapping("/refunds")
    public ApiResponse<RefundResponse> refund(@Valid @RequestBody RefundRequest request, HttpServletRequest http) {
        return ApiResponse.ok(service.refund(request), true, http.getRequestURI());
    }

    @GetMapping("/history")
    public ApiResponse<List<BookingResponse>> history(@RequestParam String clientScopeKey, HttpServletRequest http) {
        return ApiResponse.ok(service.history(clientScopeKey), true, http.getRequestURI());
    }
}
