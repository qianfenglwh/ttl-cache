package com.github.ttlcache;

import org.junit.jupiter.api.Test;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

public class CacheEntryTest {
    
    @Test
    public void testCacheEntryCreation() {
        String value = "test";
        long ttl = 1000;
        TimeUnit unit = TimeUnit.MILLISECONDS;
        
        CacheEntry<String> entry = new CacheEntry<>(value, unit.toNanos(ttl));
        
        assertEquals(value, entry.getValue());
        assertTrue(entry.getExpiryTimestamp() > System.nanoTime());
        assertFalse(entry.isExpired());
    }
    
    @Test
    public void testCacheEntryExpiration() throws InterruptedException {
        String value = "test";
        long ttl = 50; // 50毫秒
        TimeUnit unit = TimeUnit.MILLISECONDS;
        
        CacheEntry<String> entry = new CacheEntry<>(value, unit.toNanos(ttl));
        
        assertFalse(entry.isExpired());
        
        Thread.sleep(100); // 等待过期
        
        assertTrue(entry.isExpired());
    }
}