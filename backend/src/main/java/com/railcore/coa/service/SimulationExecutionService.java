package com.railcore.coa.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.railcore.coa.dto.simulation.*;
import com.railcore.coa.entity.*;
import com.railcore.coa.exception.BadRequestException;
import com.railcore.coa.exception.NotFoundException;
import com.railcore.coa.repository.*;
import com.railcore.coa.simulation.cache.*;
import com.railcore.coa.simulation.concurrency.*;
import com.railcore.coa.simulation.floatingpoint.*;
import com.railcore.coa.simulation.io.*;
import com.railcore.coa.simulation.memory.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.*;

@Service
public class SimulationExecutionService {
    private static final int MAX_ACCESSES = 10000;
    private static final int MAX_TASKS = 20000;
    private static final int MAX_TASK_COST = 1_000_000;

    private final SimulationRunRepository runRepository;
    private final SimulationConfigRepository configRepository;
    private final CacheSimulationResultRepository cacheRepo;
    private final VmSimulationResultRepository vmRepo;
    private final Ieee754ResultRepository ieeeRepo;
    private final IoSimulationResultRepository ioRepo;
    private final ConcurrencySimulationResultRepository concRepo;
    private final ObjectMapper objectMapper;

    private final CacheSimulator cacheSimulator = new CacheSimulator();
    private final VmSimulator vmSimulator = new VmSimulator();
    private final Ieee754ArithmeticSimulator ieeeArithmetic = new Ieee754ArithmeticSimulator();
    private final Ieee754Analyzer ieeeAnalyzer = new Ieee754Analyzer();
    private final IoSimulator ioSimulator = new IoSimulator();
    private final ConcurrencySimulator concurrencySimulator = new ConcurrencySimulator();

    public SimulationExecutionService(SimulationRunRepository runRepository, SimulationConfigRepository configRepository,
                                      CacheSimulationResultRepository cacheRepo, VmSimulationResultRepository vmRepo,
                                      Ieee754ResultRepository ieeeRepo, IoSimulationResultRepository ioRepo,
                                      ConcurrencySimulationResultRepository concRepo, ObjectMapper objectMapper) {
        this.runRepository = runRepository; this.configRepository = configRepository; this.cacheRepo = cacheRepo; this.vmRepo = vmRepo;
        this.ieeeRepo = ieeeRepo; this.ioRepo = ioRepo; this.concRepo = concRepo; this.objectMapper = objectMapper;
    }

    @Transactional
    public SimulationRunDetailResponse runCache(CacheRunRequest req) {
        if (req.getAccesses() == null || req.getAccesses().isEmpty()) throw new BadRequestException("accesses must not be empty");
        if (req.getAccesses().size() > MAX_ACCESSES) throw new BadRequestException("accesses exceeds max " + MAX_ACCESSES);
        List<CacheAccess> accesses = new ArrayList<>();
        for (int i = 0; i < req.getAccesses().size(); i++) {
            CacheAccessRequest a = req.getAccesses().get(i);
            if (a == null) throw new BadRequestException("accesses[" + i + "] must not be null");
            accesses.add(new CacheAccess(a.getAddress(), parseEnum(AccessType.class, a.getType(), "accesses[" + i + "].type")));
        }
        CacheConfig cfg;
        try {
            cfg = new CacheConfig(req.getCacheSizeBytes(), req.getBlockSizeBytes(), req.getAssociativity(),
                    parseEnum(CacheMappingType.class, req.getMappingType(), "mappingType"),
                    parseEnum(ReplacementPolicy.class, req.getReplacementPolicy(), "replacementPolicy"),
                    parseEnum(WritePolicy.class, req.getWritePolicy(), "writePolicy"),
                    req.getHitLatencyCycles(), req.getMissPenaltyCycles(), req.getRandomSeed());
        } catch (IllegalArgumentException ex) { throw new BadRequestException(ex.getMessage()); }
        CacheSimulationResult r = cacheSimulator.simulate(cfg, accesses);
        return persistCache(req, cfg, r, baseCacheResult(cfg, r));
    }

    private SimulationRunDetailResponse persistCache(CacheRunRequest req, CacheConfig cfg, CacheSimulationResult r, Map<String, Object> result) {
        SimulationRunEntity run = startRun(ModuleType.CACHE, req.getConfigId(), req.getName(), req);
        CacheSimulationResultEntity e = new CacheSimulationResultEntity();
        e.setRun(run); e.setMappingType(cfg.mappingType().name()); e.setReplacementPolicy(cfg.replacementPolicy().name()); e.setWritePolicy(cfg.writePolicy().name());
        e.setL1SizeBytes(cfg.cacheSizeBytes()); e.setL2SizeBytes(0); e.setBlockSizeBytes(cfg.blockSizeBytes());
        e.setTotalAccesses(r.totalAccesses()); e.setL1Hits(r.hits()); e.setL1Misses(r.misses()); e.setL2Hits(0); e.setL2Misses(0);
        e.setL1HitRatio(bd(r.hitRatio())); e.setL2HitRatio(bd(0)); e.setGlobalHitRatio(bd(r.hitRatio())); e.setAmatCycles(bd4(r.amatCycles())); e.setMemoryWrites(r.memoryWrites());
        Map<String, Object> notes = new LinkedHashMap<>();
        notes.put("simulated", true); notes.put("engine", "SINGLE_LEVEL_CACHE"); notes.put("associativity", cfg.associativity()); notes.put("numSets", cfg.numSets());
        notes.put("reads", r.reads()); notes.put("writes", r.writes()); notes.put("evictions", r.evictions()); notes.put("hitRatio", r.hitRatio()); notes.put("missRatio", r.missRatio()); notes.put("amatCycles", r.amatCycles());
        notes.put("note", "L2 fields are 0 because Phase D models a single configured cache level; global metrics reflect that level.");
        e.setNotesJson(writeJson(notes));
        cacheRepo.save(e);
        finishSuccess(run, result);
        return toDetail(run, result);
    }

    @Transactional
    public SimulationRunDetailResponse runVm(VmRunRequest req) {
        if (req.getVirtualAddresses() == null || req.getVirtualAddresses().isEmpty()) throw new BadRequestException("virtualAddresses must not be empty");
        if (req.getVirtualAddresses().size() > MAX_ACCESSES) throw new BadRequestException("virtualAddresses exceeds max " + MAX_ACCESSES);
        VmConfig cfg;
        try { cfg = new VmConfig(req.getPageSizeBytes(), req.getFrameCount(), req.getTlbEntries(), parseEnum(PageReplacementPolicy.class, req.getPageReplacementPolicy(), "pageReplacementPolicy"), parseEnum(PageReplacementPolicy.class, req.getTlbReplacementPolicy(), "tlbReplacementPolicy"), req.getTlbHitLatencyNs(), req.getMemoryAccessLatencyNs(), req.getPageFaultPenaltyNs()); }
        catch (IllegalArgumentException ex) { throw new BadRequestException(ex.getMessage()); }
        VmSimulationResult r = vmSimulator.simulate(cfg, req.getVirtualAddresses());
        return persistVm(req, cfg, r, baseVmResult(cfg, r));
    }

    private SimulationRunDetailResponse persistVm(VmRunRequest req, VmConfig cfg, VmSimulationResult r, Map<String, Object> result) {
        SimulationRunEntity run = startRun(ModuleType.VM, req.getConfigId(), req.getName(), req);
        VmSimulationResultEntity e = new VmSimulationResultEntity();
        e.setRun(run); e.setPageSizeBytes(cfg.pageSizeBytes()); e.setTlbEntries(cfg.tlbEntries()); e.setFrameCount(cfg.frameCount()); e.setPageReplacementPolicy(cfg.pageReplacementPolicy().name());
        e.setTotalReferences(r.totalReferences()); e.setTlbHits(r.tlbHits()); e.setTlbMisses(r.tlbMisses()); e.setPageFaults(r.pageFaults());
        e.setTlbHitRatio(bd(r.tlbHitRatio())); e.setPageFaultRate(bd(r.pageFaultRate())); e.setEatNs(bd4(r.effectiveAccessTimeNs()));
        e.setNotesJson(writeJson(Map.of("simulated", true, "pageHits", r.pageHits(), "pageHitRatio", r.pageHitRatio(), "tlbReplacementPolicy", cfg.tlbReplacementPolicy().name(), "effectiveAccessTimeNs", r.effectiveAccessTimeNs())));
        vmRepo.save(e);
        finishSuccess(run, result);
        return toDetail(run, result);
    }

    @Transactional
    public SimulationRunDetailResponse runIeee754(Ieee754RunRequest req) {
        String op = req.getOperation() == null ? "" : req.getOperation().trim().toUpperCase(Locale.ROOT);
        if (req.getOperandA() == null) throw new BadRequestException("operandA is required");
        float a = req.getOperandA().floatValue();
        Float b = req.getOperandB() == null ? null : req.getOperandB().floatValue();
        String operationType; double resultDecimal; String resultHex; int signBit; String exponentBits; String mantissaBits; String roundingNote; Double delta;
        Map<String, Object> result = new LinkedHashMap<>();
        if ("ANALYZE".equals(op)) {
            Ieee754Format f = ieeeAnalyzer.analyze(a);
            operationType = "ANALYZE"; resultDecimal = a; resultHex = f.hex(); signBit = f.signBit(); exponentBits = f.exponentBits(); mantissaBits = f.mantissaBits(); roundingNote = "Analysis only; no arithmetic rounding applied."; delta = 0.0;
            result.put("operation", operationType); result.put("operandA", (double) a); result.put("resultDecimal", (double) a); result.put("ieee754", ieeeMap(f)); result.put("classification", f.classification());
        } else {
            if (b == null) throw new BadRequestException("operandB is required for arithmetic operations");
            Ieee754ArithmeticResult ar = switch (op) {
                case "ADD" -> ieeeArithmetic.add(a, b);
                case "SUBTRACT" -> ieeeArithmetic.subtract(a, b);
                case "MULTIPLY" -> ieeeArithmetic.multiply(a, b);
                default -> throw new BadRequestException("operation must be ANALYZE, ADD, SUBTRACT, or MULTIPLY");
            };
            operationType = ar.operation(); resultDecimal = ar.javaFloatResult(); resultHex = ar.simulatedResultFormat().hex(); signBit = ar.simulatedResultFormat().signBit(); exponentBits = ar.simulatedResultFormat().exponentBits(); mantissaBits = ar.simulatedResultFormat().mantissaBits();
            roundingNote = "Rounding mode: " + ar.roundingMode().name() + "; abs error=" + ar.roundingErrorAbs(); delta = ar.roundingErrorAbs();
            result.put("operation", operationType); result.put("operandA", (double) a); result.put("operandB", (double) b); result.put("resultDecimal", (double) ar.javaFloatResult()); result.put("exactDecimalReference", ar.exactDecimalResult());
            result.put("roundingErrorAbs", ar.roundingErrorAbs()); result.put("roundingMode", ar.roundingMode().name()); result.put("ieee754", ieeeMap(ar.simulatedResultFormat())); result.put("operandAFormat", ieeeMap(ar.operandAFormat())); result.put("operandBFormat", ieeeMap(ar.operandBFormat())); result.put("steps", ar.steps()); result.put("note", ar.educationalNote());
        }
        return persistIeee(req, operationType, a, b, resultDecimal, resultHex, signBit, exponentBits, mantissaBits, roundingNote, delta, result);
    }

    private SimulationRunDetailResponse persistIeee(Ieee754RunRequest req, String operationType, float a, Float b, double resultDecimal, String resultHex, int signBit, String exponentBits, String mantissaBits, String roundingNote, Double delta, Map<String, Object> result) {
        SimulationRunEntity run = startRun(ModuleType.IEEE754, req.getConfigId(), req.getName(), req);
        Ieee754ResultEntity e = new Ieee754ResultEntity();
        e.setRun(run); e.setOperationType(operationType); e.setInputA(a); e.setInputB(b == null ? null : b.doubleValue()); e.setResultDecimal(resultDecimal); e.setResultHex(resultHex); e.setSignBit(signBit); e.setExponentBits(exponentBits); e.setMantissaBits(mantissaBits); e.setRoundingNote(trunc(roundingNote, 255)); e.setDeltaValue(delta);
        ieeeRepo.save(e); finishSuccess(run, result); return toDetail(run, result);
    }

    @Transactional
    public SimulationRunDetailResponse runIo(IoRunRequest req) {
        IoMode mode = parseEnum(IoMode.class, req.getIoMode(), "ioMode");
        DmaMode dma = (req.getDmaMode() == null || req.getDmaMode().isBlank()) ? null : parseEnum(DmaMode.class, req.getDmaMode(), "dmaMode");
        IoSimulationConfig cfg;
        try { cfg = new IoSimulationConfig(mode, dma, req.getDataSizeBytes(), req.getBytesPerTransferUnit(), req.getCyclesPerTransferUnit(), req.getInterruptServiceCycles(), req.getInterruptOverheadCyclesPerTransfer(), req.getDmaSetupCycles(), req.getDmaCyclesPerByte(), req.getBusArbitrationCyclesPerBurst(), req.getCpuCyclesPerByteDuringCycleSteal()); }
        catch (IllegalArgumentException ex) { throw new BadRequestException(ex.getMessage()); }
        IoSimulationResult r = ioSimulator.simulate(cfg);
        return persistIo(req, cfg, r, baseIoResult(cfg, r));
    }

    private SimulationRunDetailResponse persistIo(IoRunRequest req, IoSimulationConfig cfg, IoSimulationResult r, Map<String, Object> result) {
        SimulationRunEntity run = startRun(ModuleType.IO_DMA, req.getConfigId(), req.getName(), req);
        IoSimulationResultEntity e = new IoSimulationResultEntity();
        e.setRun(run); e.setIoMode(cfg.mode().name()); e.setDmaMode(cfg.dmaMode() == null ? null : cfg.dmaMode().name()); e.setDataSizeBytes(cfg.dataBytes()); e.setCpuBusyCycles(r.cpuBusyCycles()); e.setCpuIdleCycles(r.cpuIdleCycles()); e.setBusCycles(r.busCycles()); e.setInterruptCount((int) Math.min(Integer.MAX_VALUE, r.interruptCount())); e.setThroughputValue(bd4(r.throughputBytesPerCycle())); e.setLatencyCycles(r.totalCycles());
        e.setNotesJson(writeJson(Map.of("simulated", true, "transferUnits", r.transferUnits(), "cpuUtilizationPercent", r.cpuUtilizationPercent(), "note", r.note(), "steps", r.steps())));
        ioRepo.save(e); finishSuccess(run, result); return toDetail(run, result);
    }

    @Transactional
    public SimulationRunDetailResponse runConcurrency(ConcurrencyRunRequest req) {
        if (req.getTaskCycleCosts() == null || req.getTaskCycleCosts().isEmpty()) throw new BadRequestException("taskCycleCosts must not be empty");
        if (req.getTaskCycleCosts().size() > MAX_TASKS) throw new BadRequestException("taskCycleCosts exceeds max " + MAX_TASKS);
        for (int i = 0; i < req.getTaskCycleCosts().size(); i++) { Integer v = req.getTaskCycleCosts().get(i); if (v == null || v <= 0 || v > MAX_TASK_COST) throw new BadRequestException("taskCycleCosts[" + i + "] must be between 1 and " + MAX_TASK_COST); }
        ConcurrencyConfig cfg; try { cfg = new ConcurrencyConfig(req.getWorkers(), req.getSchedulingOverheadCyclesPerTask(), req.getContextSwitchCycles()); } catch (IllegalArgumentException ex) { throw new BadRequestException(ex.getMessage()); }
        ConcurrencyWorkload workload = new ConcurrencyWorkload(req.getTaskCycleCosts());
        ConcurrencyComparisonResult r = concurrencySimulator.compare(cfg, workload);
        return persistConcurrency(req, cfg, workload, r, baseConcurrencyResult(cfg, workload, r));
    }

    private SimulationRunDetailResponse persistConcurrency(ConcurrencyRunRequest req, ConcurrencyConfig cfg, ConcurrencyWorkload workload, ConcurrencyComparisonResult r, Map<String, Object> result) {
        SimulationRunEntity run = startRun(ModuleType.CONCURRENCY, req.getConfigId(), req.getName(), req);
        ConcurrencySimulationResultEntity e = new ConcurrencySimulationResultEntity();
        e.setRun(run); e.setWorkerCount(cfg.workers()); e.setRequestCount(workload.taskCount()); e.setWorkloadProfile("CUSTOM"); e.setAvgLatencyMsModel(bd4(r.parallel().avgTaskCompletionCycles())); e.setP95LatencyMsModel(bd4(r.parallel().makespanCycles())); e.setThroughputRpsModel(bd4(r.parallel().throughputTasksPer1000Cycles())); e.setQueueMax(workload.taskCount()); e.setContentionEvents((int) Math.min(Integer.MAX_VALUE, Math.max(0, r.parallel().overheadCycles())));
        Map<String, Object> notes = new LinkedHashMap<>();
        notes.put("simulated", true); notes.put("sequentialMakespanCycles", r.sequential().makespanCycles()); notes.put("parallelMakespanCycles", r.parallel().makespanCycles()); notes.put("speedup", r.speedup()); notes.put("efficiencyPercent", r.efficiencyPercent()); notes.put("cycleSavings", r.cycleSavings()); notes.put("completedTaskCount", r.parallel().completedTasks()); notes.put("sequentialThroughputTasksPer1000Cycles", r.sequential().throughputTasksPer1000Cycles()); notes.put("parallelThroughputTasksPer1000Cycles", r.parallel().throughputTasksPer1000Cycles()); notes.put("parallelWorkerLoads", r.parallel().workerLoads()); notes.put("note", r.note()); notes.put("columnMapping", "p95_latency_ms_model stores parallel makespan cycles for schema compatibility; canonical metrics are in notes_json and API result");
        e.setNotesJson(writeJson(notes)); concRepo.save(e); finishSuccess(run, result); return toDetail(run, result);
    }

    private Map<String, Object> baseCacheResult(CacheConfig cfg, CacheSimulationResult r) { Map<String,Object> m=new LinkedHashMap<>(); m.put("mappingType",cfg.mappingType().name()); m.put("replacementPolicy",cfg.replacementPolicy().name()); m.put("writePolicy",cfg.writePolicy().name()); m.put("cacheSizeBytes",cfg.cacheSizeBytes()); m.put("blockSizeBytes",cfg.blockSizeBytes()); m.put("associativity",cfg.associativity()); m.put("numSets",cfg.numSets()); m.put("totalAccesses",r.totalAccesses()); m.put("reads",r.reads()); m.put("writes",r.writes()); m.put("hits",r.hits()); m.put("misses",r.misses()); m.put("hitRatio",r.hitRatio()); m.put("missRatio",r.missRatio()); m.put("amatCycles",r.amatCycles()); m.put("memoryWrites",r.memoryWrites()); m.put("evictions",r.evictions()); return m; }
    private Map<String, Object> baseVmResult(VmConfig cfg, VmSimulationResult r) { Map<String,Object> m=new LinkedHashMap<>(); m.put("pageSizeBytes",cfg.pageSizeBytes()); m.put("frameCount",cfg.frameCount()); m.put("tlbEntries",cfg.tlbEntries()); m.put("pageReplacementPolicy",cfg.pageReplacementPolicy().name()); m.put("tlbReplacementPolicy",cfg.tlbReplacementPolicy().name()); m.put("totalReferences",r.totalReferences()); m.put("tlbHits",r.tlbHits()); m.put("tlbMisses",r.tlbMisses()); m.put("pageFaults",r.pageFaults()); m.put("pageHits",r.pageHits()); m.put("tlbHitRatio",r.tlbHitRatio()); m.put("pageFaultRate",r.pageFaultRate()); m.put("pageHitRatio",r.pageHitRatio()); m.put("effectiveAccessTimeNs",r.effectiveAccessTimeNs()); return m; }
    private Map<String, Object> baseIoResult(IoSimulationConfig cfg, IoSimulationResult r) { Map<String,Object> m=new LinkedHashMap<>(); m.put("ioMode",cfg.mode().name()); m.put("dmaMode",cfg.dmaMode()==null?null:cfg.dmaMode().name()); m.put("dataSizeBytes",cfg.dataBytes()); m.put("transferUnits",r.transferUnits()); m.put("cpuBusyCycles",r.cpuBusyCycles()); m.put("cpuIdleCycles",r.cpuIdleCycles()); m.put("busCycles",r.busCycles()); m.put("interruptCount",r.interruptCount()); m.put("totalCycles",r.totalCycles()); m.put("latencyCycles",r.totalCycles()); m.put("cpuUtilizationPercent",r.cpuUtilizationPercent()); m.put("throughputBytesPerCycle",r.throughputBytesPerCycle()); m.put("note",r.note()); return m; }
    private Map<String, Object> baseConcurrencyResult(ConcurrencyConfig cfg, ConcurrencyWorkload workload, ConcurrencyComparisonResult r) { Map<String,Object> m=new LinkedHashMap<>(); m.put("workers",cfg.workers()); m.put("taskCount",workload.taskCount()); m.put("workloadProfile","CUSTOM"); m.put("sequential",modeMap(r.sequential())); m.put("parallel",modeMap(r.parallel())); m.put("speedup",r.speedup()); m.put("efficiencyPercent",r.efficiencyPercent()); m.put("cycleSavings",r.cycleSavings()); m.put("completedTaskCount",r.parallel().completedTasks()); m.put("note",r.note()); return m; }

    private SimulationRunEntity startRun(ModuleType moduleType, Long configId, String name, Object input) {
        SimulationRunEntity run = new SimulationRunEntity();
        run.setModuleType(moduleType); run.setStatus(SimulationStatus.SUCCESS); run.setSimulated(true); run.setRequestedBy(trunc(name, 100)); run.setStartedAt(Instant.now());
        if (configId != null) { SimulationConfigEntity cfg = configRepository.findById(configId).orElseThrow(() -> new NotFoundException("Simulation config not found: " + configId)); if (cfg.getModuleType() != moduleType) throw new BadRequestException("configId moduleType does not match run moduleType"); run.setConfig(cfg); }
        run.setInputJson(writeJsonSafe(input));
        return runRepository.save(run);
    }

    private void finishSuccess(SimulationRunEntity run, Map<String, Object> result) {
        run.setStatus(SimulationStatus.SUCCESS); run.setCompletedAt(Instant.now()); run.setDurationMs(Math.max(0, run.getCompletedAt().toEpochMilli() - run.getStartedAt().toEpochMilli())); run.setSummaryJson(writeJsonSafe(result)); run.setErrorMessage(null); runRepository.save(run);
    }

    private SimulationRunDetailResponse toDetail(SimulationRunEntity run, Map<String, Object> result) {
        SimulationRunDetailResponse dto = new SimulationRunDetailResponse();
        dto.setId(run.getId()); dto.setModuleType(run.getModuleType()); dto.setConfigId(run.getConfig() != null ? run.getConfig().getId() : null); dto.setStatus(run.getStatus()); dto.setSimulated(run.isSimulated()); dto.setStartedAt(run.getStartedAt()); dto.setCompletedAt(run.getCompletedAt()); dto.setDurationMs(run.getDurationMs()); dto.setErrorMessage(run.getErrorMessage()); dto.setResult(result);
        return dto;
    }

    private static <E extends Enum<E>> E parseEnum(Class<E> type, String raw, String field) {
        if (raw == null || raw.isBlank()) throw new BadRequestException(field + " is required");
        try { return Enum.valueOf(type, raw.trim().toUpperCase(Locale.ROOT)); } catch (Exception ex) { throw new BadRequestException(field + " is invalid: " + raw); }
    }

    private Map<String, Object> ieeeMap(Ieee754Format f) {
        Map<String, Object> m = new LinkedHashMap<>(); m.put("rawBits", f.rawBits()); m.put("hex", f.hex()); m.put("signBit", f.signBit()); m.put("exponentBits", f.exponentBits()); m.put("biasedExponent", f.biasedExponent()); m.put("unbiasedExponent", f.unbiasedExponent()); m.put("mantissaBits", f.mantissaBits()); m.put("classification", f.classification()); m.put("specialValue", f.classification()); m.put("interpretation", f.interpretation()); m.put("implicitMantissaValue", f.implicitMantissaValue()); return m;
    }
    private Map<String, Object> modeMap(ExecutionModeResult r) {
        Map<String, Object> m = new LinkedHashMap<>(); m.put("mode", r.mode()); m.put("workersUsed", r.workersUsed()); m.put("taskCount", r.taskCount()); m.put("taskCycles", r.totalTaskCycles()); m.put("overheadCycles", r.overheadCycles()); m.put("totalCycles", r.totalSimulatedCycles()); m.put("makespanCycles", r.makespanCycles()); m.put("throughputTasksPer1000Cycles", r.throughputTasksPer1000Cycles()); m.put("averageCompletionCycles", r.avgTaskCompletionCycles()); m.put("completedTasks", r.completedTasks()); m.put("workerLoadsCycles", r.workerLoads()); return m;
    }
    private String writeJson(Object value) { try { return objectMapper.writeValueAsString(value); } catch (JsonProcessingException e) { throw new BadRequestException("Failed to serialize JSON payload"); } }
    private String writeJsonSafe(Object value) { try { return objectMapper.writeValueAsString(value); } catch (Exception e) { return "{\"error\":\"serialization_failed\"}"; } }
    private static BigDecimal bd(double v) { return BigDecimal.valueOf(v).setScale(6, RoundingMode.HALF_UP); }
    private static BigDecimal bd4(double v) { return BigDecimal.valueOf(v).setScale(4, RoundingMode.HALF_UP); }
    private static String trunc(String s, int max) { if (s == null) return null; return s.length() <= max ? s : s.substring(0, max); }
}
