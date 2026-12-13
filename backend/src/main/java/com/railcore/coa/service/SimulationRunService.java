package com.railcore.coa.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.railcore.coa.dto.metrics.SimulationRunResponse;
import com.railcore.coa.dto.simulation.SimulationRunDetailResponse;
import com.railcore.coa.entity.*;
import com.railcore.coa.exception.NotFoundException;
import com.railcore.coa.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class SimulationRunService {
    private final SimulationRunRepository repository;
    private final CacheSimulationResultRepository cacheRepo;
    private final VmSimulationResultRepository vmRepo;
    private final Ieee754ResultRepository ieeeRepo;
    private final IoSimulationResultRepository ioRepo;
    private final ConcurrencySimulationResultRepository concRepo;
    private final ObjectMapper objectMapper;

    public SimulationRunService(SimulationRunRepository repository, CacheSimulationResultRepository cacheRepo,
                                VmSimulationResultRepository vmRepo, Ieee754ResultRepository ieeeRepo,
                                IoSimulationResultRepository ioRepo, ConcurrencySimulationResultRepository concRepo,
                                ObjectMapper objectMapper) {
        this.repository = repository; this.cacheRepo = cacheRepo; this.vmRepo = vmRepo; this.ieeeRepo = ieeeRepo;
        this.ioRepo = ioRepo; this.concRepo = concRepo; this.objectMapper = objectMapper;
    }

    @Transactional(readOnly = true)
    public List<SimulationRunResponse> listRecent(ModuleType moduleType) {
        List<SimulationRunEntity> runs = (moduleType == null)
                ? repository.findTop50ByOrderByStartedAtDesc()
                : repository.findTop50ByModuleTypeOrderByStartedAtDesc(moduleType);
        return runs.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public Map<String, Object> listRecentPaged(ModuleType moduleType, int page, int size) {
        int safePage = Math.max(0, page);
        int safeSize = Math.min(Math.max(1, size), 100);
        Pageable pageable = PageRequest.of(safePage, safeSize);
        Page<SimulationRunEntity> p = (moduleType == null)
                ? repository.findAllByOrderByStartedAtDesc(pageable)
                : repository.findByModuleTypeOrderByStartedAtDesc(moduleType, pageable);
        List<SimulationRunResponse> items = p.getContent().stream().map(this::toResponse).toList();
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("items", items);
        out.put("page", p.getNumber());
        out.put("size", p.getSize());
        out.put("totalElements", p.getTotalElements());
        out.put("totalPages", p.getTotalPages());
        out.put("moduleType", moduleType == null ? null : moduleType.name());
        return out;
    }

    @Transactional(readOnly = true)
    public SimulationRunDetailResponse get(Long id) {
        SimulationRunEntity run = repository.findById(id).orElseThrow(() -> new NotFoundException("Simulation run not found: " + id));
        return toDetail(run);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> summary() {
        Map<String, Object> summary = new LinkedHashMap<>();
        summary.put("totalRuns", repository.count());
        summary.put("successfulRuns", repository.countByStatus(SimulationStatus.SUCCESS));
        summary.put("failedRuns", repository.countByStatus(SimulationStatus.FAILED));
        summary.put("validationErrors", repository.countByStatus(SimulationStatus.VALIDATION_ERROR));
        summary.put("simulated", true);
        summary.put("note", "Aggregate counts from persisted simulation run history (Phase E: includes real engine execution runs).");
        Map<String, Object> byModule = new LinkedHashMap<>();
        for (ModuleType mt : ModuleType.values()) {
            long total = repository.countByModuleType(mt);
            if (total == 0) continue;
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("totalRuns", total);
            m.put("successfulRuns", repository.countByModuleTypeAndStatus(mt, SimulationStatus.SUCCESS));
            byModule.put(mt.name(), m);
        }
        summary.put("byModule", byModule);
        return summary;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> moduleMetrics(ModuleType moduleType) {
        if (moduleType == null) throw new NotFoundException("moduleType is required");
        List<SimulationRunEntity> runs = repository.findTop50ByModuleTypeOrderByStartedAtDesc(moduleType);
        List<Long> ids = runs.stream().map(SimulationRunEntity::getId).toList();
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("moduleType", moduleType.name());
        out.put("simulated", true);
        out.put("sampleSize", ids.size());
        out.put("totalRuns", repository.countByModuleType(moduleType));
        out.put("successfulRuns", repository.countByModuleTypeAndStatus(moduleType, SimulationStatus.SUCCESS));
        switch (moduleType) {
            case CACHE -> out.put("metrics", cacheMetrics(ids));
            case VM -> out.put("metrics", vmMetrics(ids));
            case IEEE754 -> out.put("metrics", ieeeMetrics(ids));
            case IO_DMA -> out.put("metrics", ioMetrics(ids));
            case CONCURRENCY -> out.put("metrics", concurrencyMetrics(ids));
            case FULL -> out.put("metrics", Map.of("note", "FULL module aggregation not implemented; use individual module metrics."));
        }
        return out;
    }

    private Map<String, Object> cacheMetrics(List<Long> ids) {
        List<CacheSimulationResultEntity> rows = ids.isEmpty() ? List.of() : cacheRepo.findByRunIdIn(ids);
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("persistedResultRows", rows.size());
        m.put("avgHitRatio", avg(rows, CacheSimulationResultEntity::getGlobalHitRatio));
        m.put("avgMissRatio", rows.isEmpty() ? 0.0 : round(rows.stream().mapToDouble(r -> 1.0 - r.getGlobalHitRatio().doubleValue()).average().orElse(0)));
        m.put("avgAmatCycles", avg4(rows, CacheSimulationResultEntity::getAmatCycles));
        m.put("totalHits", rows.stream().mapToLong(CacheSimulationResultEntity::getL1Hits).sum());
        m.put("totalMisses", rows.stream().mapToLong(CacheSimulationResultEntity::getL1Misses).sum());
        return m;
    }
    private Map<String, Object> vmMetrics(List<Long> ids) {
        List<VmSimulationResultEntity> rows = ids.isEmpty() ? List.of() : vmRepo.findByRunIdIn(ids);
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("persistedResultRows", rows.size());
        m.put("avgPageFaultRate", avg(rows, VmSimulationResultEntity::getPageFaultRate));
        m.put("avgTlbHitRatio", avg(rows, VmSimulationResultEntity::getTlbHitRatio));
        m.put("avgEatNs", avg4(rows, VmSimulationResultEntity::getEatNs));
        m.put("totalPageFaults", rows.stream().mapToLong(VmSimulationResultEntity::getPageFaults).sum());
        m.put("totalTlbHits", rows.stream().mapToLong(VmSimulationResultEntity::getTlbHits).sum());
        m.put("totalTlbMisses", rows.stream().mapToLong(VmSimulationResultEntity::getTlbMisses).sum());
        return m;
    }
    private Map<String, Object> ieeeMetrics(List<Long> ids) {
        List<Ieee754ResultEntity> rows = ids.isEmpty() ? List.of() : ieeeRepo.findByRunIdIn(ids);
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("persistedResultRows", rows.size());
        m.put("operations", rows.stream().collect(Collectors.groupingBy(Ieee754ResultEntity::getOperationType, Collectors.counting())));
        return m;
    }
    private Map<String, Object> ioMetrics(List<Long> ids) {
        List<IoSimulationResultEntity> rows = ids.isEmpty() ? List.of() : ioRepo.findByRunIdIn(ids);
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("persistedResultRows", rows.size());
        m.put("avgThroughputBytesPerCycle", avg4(rows, IoSimulationResultEntity::getThroughputValue));
        m.put("avgLatencyCycles", rows.isEmpty() ? 0.0 : round(rows.stream().mapToLong(IoSimulationResultEntity::getLatencyCycles).average().orElse(0)));
        m.put("totalInterruptCount", rows.stream().mapToLong(IoSimulationResultEntity::getInterruptCount).sum());
        m.put("totalCpuBusyCycles", rows.stream().mapToLong(IoSimulationResultEntity::getCpuBusyCycles).sum());
        m.put("totalBusCycles", rows.stream().mapToLong(IoSimulationResultEntity::getBusCycles).sum());
        return m;
    }
    private Map<String, Object> concurrencyMetrics(List<Long> ids) {
        List<ConcurrencySimulationResultEntity> rows = ids.isEmpty() ? List.of() : concRepo.findByRunIdIn(ids);
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("persistedResultRows", rows.size());
        m.put("avgSimulatedMakespanCycles", avg4(rows, ConcurrencySimulationResultEntity::getP95LatencyMsModel));
        m.put("avgParallelThroughputTasksPer1000Cycles", avg4(rows, ConcurrencySimulationResultEntity::getThroughputRpsModel));
        m.put("totalCompletedTasks", rows.stream().mapToLong(ConcurrencySimulationResultEntity::getRequestCount).sum());
        m.put("note", "Concurrency columns were reused for schema compatibility; see run detail/notes_json for canonical speedup/efficiency/makespan fields.");
        return m;
    }

    private SimulationRunResponse toResponse(SimulationRunEntity e) {
        SimulationRunResponse dto = new SimulationRunResponse();
        dto.setId(e.getId()); dto.setModuleType(e.getModuleType()); dto.setConfigId(e.getConfig() != null ? e.getConfig().getId() : null);
        dto.setStatus(e.getStatus()); dto.setSimulated(e.isSimulated()); dto.setSeed(e.getSeed()); dto.setRequestedBy(e.getRequestedBy());
        dto.setErrorMessage(e.getErrorMessage()); dto.setStartedAt(e.getStartedAt()); dto.setCompletedAt(e.getCompletedAt()); dto.setDurationMs(e.getDurationMs());
        dto.setResultSummary(readJson(e.getSummaryJson()));
        return dto;
    }

    private SimulationRunDetailResponse toDetail(SimulationRunEntity run) {
        SimulationRunDetailResponse dto = new SimulationRunDetailResponse();
        dto.setId(run.getId()); dto.setModuleType(run.getModuleType()); dto.setConfigId(run.getConfig() != null ? run.getConfig().getId() : null);
        dto.setStatus(run.getStatus()); dto.setSimulated(run.isSimulated()); dto.setSeed(run.getSeed()); dto.setRequestedBy(run.getRequestedBy());
        dto.setErrorMessage(run.getErrorMessage()); dto.setStartedAt(run.getStartedAt()); dto.setCompletedAt(run.getCompletedAt());
        dto.setDurationMs(run.getDurationMs());
        Map<String, Object> result = readJson(run.getSummaryJson());
        if (result == null) result = new LinkedHashMap<>();
        final Map<String, Object> res = result;
        switch (run.getModuleType()) {
            case CACHE -> cacheRepo.findByRunId(run.getId()).ifPresent(r -> res.put("persistedCacheResultId", r.getId()));
            case VM -> vmRepo.findByRunId(run.getId()).ifPresent(r -> res.put("persistedVmResultId", r.getId()));
            case IEEE754 -> ieeeRepo.findByRunId(run.getId()).ifPresent(r -> { res.put("persistedIeee754ResultId", r.getId()); res.put("resultHex", r.getResultHex()); });
            case IO_DMA -> ioRepo.findByRunId(run.getId()).ifPresent(r -> res.put("persistedIoResultId", r.getId()));
            case CONCURRENCY -> concRepo.findByRunId(run.getId()).ifPresent(r -> res.put("persistedConcurrencyResultId", r.getId()));
            case FULL -> { }
        }
        dto.setResult(res);
        return dto;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> readJson(String json) {
        if (json == null || json.isBlank()) return null;
        try { return objectMapper.readValue(json, Map.class); } catch (Exception e) { return Map.of("raw", json); }
    }

    private static <T> double avg(List<T> rows, Function<T, java.math.BigDecimal> fn) {
        if (rows.isEmpty()) return 0.0;
        return round(rows.stream().map(fn).filter(Objects::nonNull).mapToDouble(java.math.BigDecimal::doubleValue).average().orElse(0));
    }
    private static <T> double avg4(List<T> rows, Function<T, java.math.BigDecimal> fn) { return avg(rows, fn); }
    private static double round(double v) { return Math.round(v * 1_000_000d) / 1_000_000d; }
}
