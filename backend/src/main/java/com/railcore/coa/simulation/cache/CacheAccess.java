package com.railcore.coa.simulation.cache;

public record CacheAccess(int address, AccessType type) {
    public CacheAccess {
        if (address < 0) throw new IllegalArgumentException("address must be >= 0");
        if (type == null) throw new IllegalArgumentException("type must not be null");
    }

    public static CacheAccess read(int address) { return new CacheAccess(address, AccessType.READ); }
    public static CacheAccess write(int address) { return new CacheAccess(address, AccessType.WRITE); }
}
