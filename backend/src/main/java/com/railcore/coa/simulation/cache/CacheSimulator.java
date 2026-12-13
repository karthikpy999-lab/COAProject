package com.railcore.coa.simulation.cache;

import com.railcore.coa.simulation.common.SimulationValidation;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class CacheSimulator {

    public CacheSimulationResult simulate(CacheConfig config, List<CacheAccess> accesses) {
        SimulationValidation.requireNotNull(config, "config");
        SimulationValidation.requireNotNull(accesses, "accesses");

        int numSets = config.numSets();
        List<Map<Integer, CacheLine>> sets = new ArrayList<>(numSets);
        for (int i = 0; i < numSets; i++) {
            sets.add(new LinkedHashMap<Integer, CacheLine>());
        }
        Random random = config.randomSeed() == null ? new Random(0) : new Random(config.randomSeed());

        int hits = 0;
        int misses = 0;
        int reads = 0;
        int writes = 0;
        int memoryWrites = 0;
        int evictions = 0;
        List<CacheAccessTrace> trace = new ArrayList<>();

        long seq = 0;
        for (int i = 0; i < accesses.size(); i++) {
            CacheAccess access = accesses.get(i);
            if (access == null) throw new IllegalArgumentException("accesses[" + i + "] must not be null");
            seq++;
            if (access.type() == AccessType.READ) reads++; else writes++;

            int blockNumber = Math.floorDiv(access.address(), config.blockSizeBytes());
            int setIndex = Math.floorMod(blockNumber, numSets);
            int tag = Math.floorDiv(blockNumber, numSets);
            Map<Integer, CacheLine> set = sets.get(setIndex);

            CacheLine line = set.get(tag);
            boolean hit = line != null;
            boolean eviction = false;
            boolean memoryWrite = false;
            String note;

            if (hit) {
                hits++;
                line.lastUsed = seq;
                if (access.type() == AccessType.WRITE) {
                    if (config.writePolicy() == WritePolicy.WRITE_THROUGH) {
                        memoryWrite = true;
                        memoryWrites++;
                        note = "HIT; write-through updates cache and main memory";
                    } else {
                        line.dirty = true;
                        note = "HIT; write-back marks line dirty (memory write deferred)";
                    }
                } else {
                    note = "HIT; read served from cache";
                }
            } else {
                misses++;
                if (set.size() >= config.associativity()) {
                    CacheLine victim = selectVictim(set, config.replacementPolicy(), random);
                    set.remove(victim.tag);
                    eviction = true;
                    evictions++;
                    if (victim.dirty) {
                        memoryWrites++;
                        memoryWrite = true;
                    }
                }

                CacheLine newLine = new CacheLine(tag);
                newLine.inserted = seq;
                newLine.lastUsed = seq;
                if (access.type() == AccessType.WRITE) {
                    if (config.writePolicy() == WritePolicy.WRITE_THROUGH) {
                        memoryWrite = true;
                        memoryWrites++;
                        newLine.dirty = false;
                        note = eviction
                                ? "MISS; victim evicted; write-through writes allocated line and main memory"
                                : "MISS; block allocated; write-through writes allocated line and main memory";
                    } else {
                        newLine.dirty = true;
                        note = eviction
                                ? "MISS; victim evicted; write-back allocates line and marks dirty"
                                : "MISS; block allocated; write-back marks dirty";
                    }
                } else {
                    note = eviction ? "MISS; victim evicted; block loaded for read" : "MISS; block loaded for read";
                }
                set.put(tag, newLine);
            }

            trace.add(new CacheAccessTrace(i, access.address(), access.type(), setIndex, tag, hit, eviction, memoryWrite, note));
        }

        int total = accesses.size();
        double hitRatio = total == 0 ? 0.0 : (double) hits / total;
        double missRatio = total == 0 ? 0.0 : (double) misses / total;
        double amat = config.hitLatencyCycles() + (missRatio * config.missPenaltyCycles());

        return new CacheSimulationResult(config, total, reads, writes, hits, misses, memoryWrites, evictions,
                round(hitRatio), round(missRatio), round(amat), trace);
    }

    private CacheLine selectVictim(Map<Integer, CacheLine> set, ReplacementPolicy policy, Random random) {
        if (set.isEmpty()) throw new IllegalStateException("Cannot evict from empty set");
        if (policy == ReplacementPolicy.RANDOM) {
            int idx = random.nextInt(set.size());
            int i = 0;
            for (CacheLine line : set.values()) {
                if (i++ == idx) return line;
            }
        }
        CacheLine victim = null;
        for (CacheLine line : set.values()) {
            if (victim == null) { victim = line; continue; }
            if (policy == ReplacementPolicy.FIFO) {
                if (line.inserted < victim.inserted) victim = line;
            } else { // LRU
                if (line.lastUsed < victim.lastUsed) victim = line;
            }
        }
        return victim;
    }

    private static double round(double v) {
        return Math.round(v * 1_000_000d) / 1_000_000d;
    }

    private static final class CacheLine {
        final int tag;
        boolean dirty;
        long inserted;
        long lastUsed;
        CacheLine(int tag) { this.tag = tag; }
    }
}
