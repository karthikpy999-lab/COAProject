package com.railcore.coa.service;

import com.railcore.coa.dto.simulation.ConcurrencyRunRequest;
import com.railcore.coa.entity.ModuleType;
import com.railcore.coa.repository.ConcurrencySimulationResultRepository;
import com.railcore.coa.repository.SimulationRunRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
class SimulationExecutionConcurrencyTest {
    @Autowired private SimulationExecutionService service;
    @Autowired private SimulationRunRepository runRepository;
    @Autowired private ConcurrencySimulationResultRepository concRepo;

    @BeforeEach
    void clean() { concRepo.deleteAll(); runRepository.deleteAll(); }

    @Test
    void concurrentRunRequestsPersistDistinctRuns() throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(4);
        List<Callable<Long>> tasks = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            final int n = i;
            tasks.add(() -> {
                ConcurrencyRunRequest req = new ConcurrencyRunRequest();
                req.setName("parallel-" + n);
                req.setWorkers(2);
                req.setSchedulingOverheadCyclesPerTask(1);
                req.setContextSwitchCycles(1);
                req.setTaskCycleCosts(List.of(50, 60, 70, 80));
                return service.runConcurrency(req).getId();
            });
        }
        List<Future<Long>> futures = pool.invokeAll(tasks);
        List<Long> ids = new ArrayList<>();
        for (Future<Long> f : futures) ids.add(f.get(20, TimeUnit.SECONDS));
        pool.shutdown();
        assertEquals(4, ids.stream().distinct().count());
        assertEquals(4, runRepository.count());
        assertEquals(4, concRepo.count());
        assertTrue(runRepository.findAll().stream().allMatch(r -> r.getModuleType() == ModuleType.CONCURRENCY));
    }
}
