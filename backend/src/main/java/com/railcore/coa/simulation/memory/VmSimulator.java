package com.railcore.coa.simulation.memory;

import com.railcore.coa.simulation.common.SimulationValidation;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class VmSimulator {

    public VmSimulationResult simulate(VmConfig config, List<Integer> virtualAddresses) {
        SimulationValidation.requireNotNull(config, "config");
        SimulationValidation.requireNotNull(virtualAddresses, "virtualAddresses");

        Map<Integer, Integer> pageTable = new LinkedHashMap<>(); // page -> frame
        Map<Integer, Long> pageLastUsed = new LinkedHashMap<>();
        Deque<Integer> pageFifo = new ArrayDeque<>();
        List<Integer> frameToPage = new ArrayList<>();
        for (int i = 0; i < config.frameCount(); i++) frameToPage.add(null);
        boolean[] frameUsed = new boolean[config.frameCount()];

        Map<Integer, Integer> tlb = new LinkedHashMap<>(); // page -> frame
        Map<Integer, Long> tlbLastUsed = new LinkedHashMap<>();
        Deque<Integer> tlbFifo = new ArrayDeque<>();

        int tlbHits = 0;
        int tlbMisses = 0;
        int pageFaults = 0;
        int pageHits = 0;
        long seq = 0;
        List<VmAccessTrace> trace = new ArrayList<>();

        for (int i = 0; i < virtualAddresses.size(); i++) {
            Integer vaObj = virtualAddresses.get(i);
            if (vaObj == null) throw new IllegalArgumentException("virtualAddresses[" + i + "] must not be null");
            int va = vaObj;
            if (va < 0) throw new IllegalArgumentException("virtualAddresses[" + i + "] must be >= 0");
            seq++;

            int pageNumber = va / config.pageSizeBytes();
            int offset = va % config.pageSizeBytes();

            boolean tlbHit = tlb.containsKey(pageNumber);
            boolean pageFault = false;
            Integer frame;
            String note;

            if (tlbHit) {
                tlbHits++;
                frame = tlb.get(pageNumber);
                tlbLastUsed.put(pageNumber, seq);
                pageLastUsed.put(pageNumber, seq);
                pageHits++;
                note = "TLB HIT; frame resolved from TLB";
            } else {
                tlbMisses++;
                if (pageTable.containsKey(pageNumber)) {
                    frame = pageTable.get(pageNumber);
                    pageHits++;
                    pageLastUsed.put(pageNumber, seq);
                    note = "TLB MISS, PAGE HIT; frame resolved from page table";
                } else {
                    pageFault = true;
                    pageFaults++;
                    frame = allocateFrame(frameToPage, frameUsed, pageTable, pageLastUsed, pageFifo,
                            tlb, tlbLastUsed, tlbFifo, config.pageReplacementPolicy());
                    pageTable.put(pageNumber, frame);
                    frameToPage.set(frame, pageNumber);
                    frameUsed[frame] = true;
                    pageLastUsed.put(pageNumber, seq);
                    pageFifo.addLast(pageNumber);
                    note = "TLB MISS, PAGE FAULT; page loaded into frame " + frame;
                }
                putTlb(tlb, tlbLastUsed, tlbFifo, pageNumber, frame, config.tlbEntries(), config.tlbReplacementPolicy(), seq);
            }

            int physicalAddress = frame * config.pageSizeBytes() + offset;
            trace.add(new VmAccessTrace(i, va, pageNumber, offset, tlbHit, pageFault, frame, physicalAddress, note));
        }

        int total = virtualAddresses.size();
        double tlbHitRatio = total == 0 ? 0.0 : (double) tlbHits / total;
        double pageFaultRate = total == 0 ? 0.0 : (double) pageFaults / total;
        double pageHitRatio = total == 0 ? 0.0 : (double) pageHits / total;
        // Educational EAT model: TLB lookup + memory access; on page fault add penalty.
        double eat = config.tlbHitLatencyNs() + config.memoryAccessLatencyNs() + (pageFaultRate * config.pageFaultPenaltyNs());

        return new VmSimulationResult(config, total, tlbHits, tlbMisses, pageFaults, pageHits,
                round(tlbHitRatio), round(pageFaultRate), round(pageHitRatio), round(eat), trace);
    }

    private int allocateFrame(List<Integer> frameToPage, boolean[] frameUsed, Map<Integer, Integer> pageTable,
                              Map<Integer, Long> pageLastUsed, Deque<Integer> pageFifo,
                              Map<Integer, Integer> tlb, Map<Integer, Long> tlbLastUsed, Deque<Integer> tlbFifo,
                              PageReplacementPolicy policy) {
        for (int i = 0; i < frameUsed.length; i++) {
            if (!frameUsed[i]) return i;
        }
        Integer victimPage = null;
        if (policy == PageReplacementPolicy.FIFO) {
            victimPage = pageFifo.pollFirst();
            while (victimPage != null && !pageTable.containsKey(victimPage)) {
                victimPage = pageFifo.pollFirst();
            }
        } else {
            long min = Long.MAX_VALUE;
            for (Map.Entry<Integer, Integer> e : pageTable.entrySet()) {
                long lu = pageLastUsed.getOrDefault(e.getKey(), Long.MIN_VALUE);
                if (lu < min) {
                    min = lu;
                    victimPage = e.getKey();
                }
            }
        }
        if (victimPage == null) throw new IllegalStateException("No victim page found for replacement");
        Integer frame = pageTable.remove(victimPage);
        pageLastUsed.remove(victimPage);
        frameToPage.set(frame, null);
        // Invalidate stale TLB entry for evicted page.
        tlb.remove(victimPage);
        tlbLastUsed.remove(victimPage);
        tlbFifo.remove(victimPage);
        return frame;
    }

    private void putTlb(Map<Integer, Integer> tlb, Map<Integer, Long> tlbLastUsed, Deque<Integer> tlbFifo,
                        int page, int frame, int capacity, PageReplacementPolicy policy, long seq) {
        if (tlb.containsKey(page)) {
            tlb.put(page, frame);
            tlbLastUsed.put(page, seq);
            return;
        }
        if (tlb.size() >= capacity) {
            Integer victim = null;
            if (policy == PageReplacementPolicy.FIFO) {
                victim = tlbFifo.pollFirst();
                while (victim != null && !tlb.containsKey(victim)) {
                    victim = tlbFifo.pollFirst();
                }
            } else {
                long min = Long.MAX_VALUE;
                for (Map.Entry<Integer, Integer> e : tlb.entrySet()) {
                    long lu = tlbLastUsed.getOrDefault(e.getKey(), Long.MIN_VALUE);
                    if (lu < min) {
                        min = lu;
                        victim = e.getKey();
                    }
                }
                if (victim != null) tlbFifo.remove(victim);
            }
            if (victim != null) {
                tlb.remove(victim);
                tlbLastUsed.remove(victim);
            }
        }
        tlb.put(page, frame);
        tlbLastUsed.put(page, seq);
        tlbFifo.addLast(page);
    }

    private static double round(double v) {
        return Math.round(v * 1_000_000d) / 1_000_000d;
    }
}
