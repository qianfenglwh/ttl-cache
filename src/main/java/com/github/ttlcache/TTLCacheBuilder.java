package com.github.ttlcache;

import java.util.concurrent.TimeUnit;

public class TTLCacheBuilder<K, V> {
    private int maxSize = 1000;
    private long defaultTTLMillis = 60000; // 1 minute
    private long cleanupIntervalMillis = 1000; // 1 second
    
    public TTLCacheBuilder<K, V> maxSize(int maxSize) {
        if (maxSize <= 0) {
            throw new IllegalArgumentException("maxSize must be positive");
        }
        this.maxSize = maxSize;
        return this;
    }
    
    public TTLCacheBuilder<K, V> defaultTTL(long duration, TimeUnit unit) {
        if (duration <= 0) {
            throw new IllegalArgumentException("TTL duration must be positive");
        }
        this.defaultTTLMillis = unit.toMillis(duration);
        return this;
    }
    
    public TTLCacheBuilder<K, V> cleanupInterval(long duration, TimeUnit unit) {
        if (duration <= 0) {
            throw new IllegalArgumentException("Cleanup interval must be positive");
        }
        this.cleanupIntervalMillis = unit.toMillis(duration);
        return this;
    }
    
    public TTLCache<K, V> build() {
        if (maxSize <= 0) {
            throw new IllegalArgumentException("maxSize must be positive");
        }
        return new TTLCache<>(maxSize, defaultTTLMillis, cleanupIntervalMillis);
    }
}