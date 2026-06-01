package com.github.ttlcache;

class CacheEntry<V> {
    private final V value;
    private final long expiryTimestamp; // System.nanoTime() 基准

    CacheEntry(V value, long ttlNanos) {
        this.value = value;
        this.expiryTimestamp = System.nanoTime() + ttlNanos;
    }

    V getValue() {
        return value;
    }
    
    long getExpiryTimestamp() {
        return expiryTimestamp;
    }
    
    boolean isExpired() {
        return System.nanoTime() > expiryTimestamp;
    }
}