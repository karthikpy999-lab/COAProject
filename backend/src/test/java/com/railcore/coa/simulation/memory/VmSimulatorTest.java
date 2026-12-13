package com.railcore.coa.simulation.memory;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class VmSimulatorTest {

    private final VmSimulator simulator = new VmSimulator();

    @Test
    void basicTranslationAndPageFaults() {
        VmConfig config = new VmConfig(256, 2, 2, PageReplacementPolicy.FIFO, PageReplacementPolicy.FIFO, 1, 10, 100);
        List<Integer> refs = List.of(0, 256, 512, 0); // pages 0,1,2,0
        VmSimulationResult r = simulator.simulate(config, refs);
        assertEquals(4, r.totalReferences());
        assertEquals(4, r.pageFaults()); // 0,1,2 fault; 0 faults again after FIFO evicts page 0
        assertEquals(0, r.pageHits());
        assertEquals(1.0, r.pageFaultRate(), 0.0001);
        assertEquals(0, r.trace().get(0).physicalAddress()); // page0 -> frame0, offset 0
    }

    @Test
    void fifoPageReplacementEvictsOldest() {
        VmConfig config = new VmConfig(256, 3, 4, PageReplacementPolicy.FIFO, PageReplacementPolicy.FIFO, 1, 10, 100);
        // pages 1,2,3,4,1,2,5 (addresses 256,512,768,1024,256,512,1280), 3 frames
        // FIFO: 1F,2F,3F,4F(evict 1),1F(evict 2),2F(evict 3),5F(evict 4) = 7 faults
        List<Integer> refs = List.of(256, 512, 768, 1024, 256, 512, 1280);
        VmSimulationResult r = simulator.simulate(config, refs);
        assertEquals(7, r.pageFaults());
        assertTrue(r.trace().get(4).pageFault()); // page 1 was evicted by FIFO
        assertTrue(r.trace().get(5).pageFault()); // page 2 was evicted by FIFO
    }

    @Test
    void lruPageReplacementEvictsLeastRecentlyUsed() {
        VmConfig config = new VmConfig(256, 4, 8, PageReplacementPolicy.LRU, PageReplacementPolicy.LRU, 1, 10, 100);
        // Classic LRU-friendly sequence with 4 frames:
        // pages 1,2,3,4,1,2,5,1,2,3,4,5 => 8 faults for LRU (fewer hits missed than FIFO would produce different pattern)
        List<Integer> refs = List.of(256, 512, 768, 1024, 256, 512, 1280, 256, 512, 768, 1024, 1280);
        VmSimulationResult r = simulator.simulate(config, refs);
        // 1,2,3,4 fault (4). 1,2 hit. 5 faults (evict 3, LRU). 1,2 hit. 3 faults (evict 4). 4 faults (evict 5). 5 hits. = 8 faults
        assertEquals(8, r.pageFaults());
        assertFalse(r.trace().get(4).pageFault()); // page 1 hit
        assertFalse(r.trace().get(5).pageFault()); // page 2 hit
        assertTrue(r.trace().get(6).pageFault());  // page 5 fault
    }

    @Test
    void tlbHitAvoidsPageTableLookup() {
        VmConfig config = new VmConfig(256, 2, 2, PageReplacementPolicy.FIFO, PageReplacementPolicy.LRU, 1, 10, 100);
        List<Integer> refs = List.of(0, 1, 2, 3); // same page 0
        VmSimulationResult r = simulator.simulate(config, refs);
        assertEquals(1, r.pageFaults());
        assertEquals(3, r.tlbHits());
        assertEquals(1, r.tlbMisses());
        assertEquals(0.75, r.tlbHitRatio(), 0.0001);
    }

    @Test
    void tlbReplacementIsTracked() {
        VmConfig config = new VmConfig(256, 4, 2, PageReplacementPolicy.FIFO, PageReplacementPolicy.FIFO, 1, 10, 100);
        // pages 0,1,2,0 -> TLB size 2: 0 miss,1 miss,2 replaces 0 in TLB,0 miss in TLB but page hit
        List<Integer> refs = List.of(0, 256, 512, 0);
        VmSimulationResult r = simulator.simulate(config, refs);
        assertEquals(4, r.tlbMisses()); // all miss (last 0 was evicted from 2-entry TLB)
        assertEquals(0, r.tlbHits());
        assertFalse(r.trace().get(3).pageFault()); // page 0 still in page table
        assertFalse(r.trace().get(3).tlbHit());
    }

    @Test
    void effectiveAccessTimeCalculated() {
        VmConfig config = new VmConfig(256, 1, 1, PageReplacementPolicy.FIFO, PageReplacementPolicy.FIFO, 2, 20, 200);
        List<Integer> refs = List.of(0, 256); // page 0 fault, page 1 fault (replaces)
        VmSimulationResult r = simulator.simulate(config, refs);
        // EAT = tlbHitLatency + memoryAccessLatency + pageFaultRate*pageFaultPenalty = 2+20 + 1.0*200 = 222
        assertEquals(222.0, r.effectiveAccessTimeNs(), 0.001);
    }

    @Test
    void invalidConfigAndInputs() {
        assertThrows(IllegalArgumentException.class, () -> new VmConfig(255, 1, 1, PageReplacementPolicy.FIFO, PageReplacementPolicy.FIFO, 1, 1, 1));
        VmConfig config = new VmConfig(256, 1, 1, PageReplacementPolicy.FIFO, PageReplacementPolicy.FIFO, 1, 1, 1);
        assertThrows(IllegalArgumentException.class, () -> simulator.simulate(config, null));
        List<Integer> bad = new ArrayList<>();
        bad.add(-1);
        assertThrows(IllegalArgumentException.class, () -> simulator.simulate(config, bad));
    }

    @Test
    void emptyReferencesHandled() {
        VmConfig config = new VmConfig(256, 2, 2, PageReplacementPolicy.LRU, PageReplacementPolicy.LRU, 1, 10, 100);
        VmSimulationResult r = simulator.simulate(config, List.of());
        assertEquals(0, r.totalReferences());
        assertEquals(0.0, r.tlbHitRatio());
        assertEquals(0.0, r.pageFaultRate());
        assertEquals(11.0, r.effectiveAccessTimeNs(), 0.001);
    }

    @Test
    void largeReferenceSequenceIsDeterministic() {
        VmConfig config = new VmConfig(128, 8, 4, PageReplacementPolicy.LRU, PageReplacementPolicy.LRU, 1, 10, 100);
        List<Integer> refs = new ArrayList<>();
        for (int i = 0; i < 5000; i++) refs.add((i * 37) % 4096);
        VmSimulationResult r1 = simulator.simulate(config, refs);
        VmSimulationResult r2 = simulator.simulate(config, refs);
        assertEquals(r1.pageFaults(), r2.pageFaults());
        assertEquals(r1.tlbHits(), r2.tlbHits());
        assertEquals(r1.pageHits(), r2.pageHits());
    }
}
