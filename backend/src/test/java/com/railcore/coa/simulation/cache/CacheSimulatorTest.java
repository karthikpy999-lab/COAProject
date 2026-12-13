package com.railcore.coa.simulation.cache;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CacheSimulatorTest {

    private final CacheSimulator simulator = new CacheSimulator();

    @Test
    void directMappedReadMissThenHit() {
        CacheConfig config = new CacheConfig(16, 4, 1, CacheMappingType.DIRECT_MAPPED,
                ReplacementPolicy.LRU, WritePolicy.WRITE_THROUGH, 1, 10, 1L);
        List<CacheAccess> accesses = List.of(CacheAccess.read(0), CacheAccess.read(0), CacheAccess.read(16));

        CacheSimulationResult r = simulator.simulate(config, accesses);

        assertEquals(3, r.totalAccesses());
        assertEquals(1, r.hits());
        assertEquals(2, r.misses());
        assertEquals(0.333333, r.hitRatio(), 0.0001);
        assertEquals(7.666667, r.amatCycles(), 0.001); // 1 + (2/3)*10
        assertFalse(r.trace().get(0).hit());
        assertTrue(r.trace().get(1).hit());
        assertFalse(r.trace().get(2).hit());
    }

    @Test
    void setAssociativeLruEvictsLeastRecentlyUsed() {
        // 2 sets, 2 ways each, block 4 bytes
        CacheConfig config = new CacheConfig(16, 4, 2, CacheMappingType.SET_ASSOCIATIVE,
                ReplacementPolicy.LRU, WritePolicy.WRITE_BACK, 1, 10, 1L);
        // All addresses map to same set (index 0): 0(block0), 32(block8), 64(block16)
        List<CacheAccess> accesses = List.of(
                CacheAccess.read(0),   // miss, load block0
                CacheAccess.read(32),  // miss, load block8
                CacheAccess.read(0),   // hit, makes block0 MRU and block8 LRU
                CacheAccess.read(64),  // miss, evicts block8 (LRU), loads block16
                CacheAccess.read(32)   // miss because block8 was evicted
        );
        CacheSimulationResult r = simulator.simulate(config, accesses);
        assertEquals(1, r.hits());
        assertEquals(4, r.misses());
        assertTrue(r.trace().get(3).eviction());
        assertFalse(r.trace().get(4).hit());
    }

    @Test
    void setAssociativeFifoEvictsOldestInserted() {
        CacheConfig config = new CacheConfig(16, 4, 2, CacheMappingType.SET_ASSOCIATIVE,
                ReplacementPolicy.FIFO, WritePolicy.WRITE_BACK, 1, 10, 1L);
        List<CacheAccess> accesses = List.of(
                CacheAccess.read(0),   // miss load 0
                CacheAccess.read(32),  // miss load 32
                CacheAccess.read(0),   // hit (does not affect FIFO)
                CacheAccess.read(64),  // miss, should evict 0 (FIFO oldest)
                CacheAccess.read(0)    // miss if FIFO worked
        );
        CacheSimulationResult r = simulator.simulate(config, accesses);
        assertEquals(1, r.hits());
        assertEquals(4, r.misses());
        assertFalse(r.trace().get(4).hit());
    }

    @Test
    void fullyAssociativeRandomIsDeterministicWithSeed() {
        CacheConfig config = new CacheConfig(8, 4, 2, CacheMappingType.FULLY_ASSOCIATIVE,
                ReplacementPolicy.RANDOM, WritePolicy.WRITE_THROUGH, 1, 10, 42L);
        List<CacheAccess> accesses = List.of(
                CacheAccess.read(0), CacheAccess.read(8), CacheAccess.read(16), CacheAccess.read(0), CacheAccess.read(8)
        );
        CacheSimulationResult r1 = simulator.simulate(config, accesses);
        CacheSimulationResult r2 = simulator.simulate(config, accesses);
        assertEquals(r1.hits(), r2.hits());
        assertEquals(r1.misses(), r2.misses());
        assertEquals(r1.trace().stream().map(CacheAccessTrace::hit).toList(),
                r2.trace().stream().map(CacheAccessTrace::hit).toList());
    }

    @Test
    void writeThroughWritesMemoryOnEveryWrite() {
        CacheConfig config = new CacheConfig(16, 4, 1, CacheMappingType.DIRECT_MAPPED,
                ReplacementPolicy.LRU, WritePolicy.WRITE_THROUGH, 1, 10, 1L);
        List<CacheAccess> accesses = List.of(CacheAccess.write(0), CacheAccess.write(0));
        CacheSimulationResult r = simulator.simulate(config, accesses);
        assertEquals(2, r.memoryWrites());
        assertEquals(1, r.misses());
        assertEquals(1, r.hits());
    }

    @Test
    void writeBackDefersWriteUntilDirtyEviction() {
        CacheConfig config = new CacheConfig(16, 4, 1, CacheMappingType.DIRECT_MAPPED,
                ReplacementPolicy.LRU, WritePolicy.WRITE_BACK, 1, 10, 1L);
        // same set (block 0 and block 4 map to different sets in 4-line? 16/4=4 lines direct mapped)
        // Use addresses 0 (block0 set0) and 64 (block16 set0) to force eviction
        List<CacheAccess> accesses = List.of(CacheAccess.write(0), CacheAccess.read(64));
        CacheSimulationResult r = simulator.simulate(config, accesses);
        assertEquals(1, r.memoryWrites(), "dirty eviction should write back once");
        assertTrue(r.trace().get(1).eviction());
        assertTrue(r.trace().get(1).memoryWrite());
    }

    @Test
    void invalidConfigRejected() {
        assertThrows(IllegalArgumentException.class, () -> new CacheConfig(15, 4, 1,
                CacheMappingType.DIRECT_MAPPED, ReplacementPolicy.LRU, WritePolicy.WRITE_BACK, 1, 10, 1L));
        assertThrows(IllegalArgumentException.class, () -> new CacheConfig(16, 4, 2,
                CacheMappingType.DIRECT_MAPPED, ReplacementPolicy.LRU, WritePolicy.WRITE_BACK, 1, 10, 1L));
        assertThrows(IllegalArgumentException.class, () -> new CacheConfig(16, 4, 3,
                CacheMappingType.FULLY_ASSOCIATIVE, ReplacementPolicy.LRU, WritePolicy.WRITE_BACK, 1, 10, 1L));
    }

    @Test
    void emptyAccessSequenceIsHandled() {
        CacheConfig config = new CacheConfig(16, 4, 1, CacheMappingType.DIRECT_MAPPED,
                ReplacementPolicy.LRU, WritePolicy.WRITE_THROUGH, 1, 10, 1L);
        CacheSimulationResult r = simulator.simulate(config, List.of());
        assertEquals(0, r.totalAccesses());
        assertEquals(0.0, r.hitRatio());
        assertEquals(1.0, r.amatCycles()); // hit latency + 0*penalty
    }

    @Test
    void largeSequenceRunsDeterministically() {
        CacheConfig config = new CacheConfig(64, 8, 2, CacheMappingType.SET_ASSOCIATIVE,
                ReplacementPolicy.LRU, WritePolicy.WRITE_BACK, 1, 20, 7L);
        List<CacheAccess> accesses = new ArrayList<>();
        for (int i = 0; i < 10000; i++) {
            int addr = (i * 8) % 256;
            accesses.add(i % 3 == 0 ? CacheAccess.write(addr) : CacheAccess.read(addr));
        }
        CacheSimulationResult r1 = simulator.simulate(config, accesses);
        CacheSimulationResult r2 = simulator.simulate(config, accesses);
        assertEquals(r1.hits(), r2.hits());
        assertEquals(r1.misses(), r2.misses());
        assertEquals(r1.memoryWrites(), r2.memoryWrites());
        assertEquals(10000, r1.totalAccesses());
    }
}
