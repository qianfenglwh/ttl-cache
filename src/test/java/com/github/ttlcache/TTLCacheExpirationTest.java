package com.github.ttlcache;

import org.junit.jupiter.api.Test;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

public class TTLCacheExpirationTest {
    
    @Test
    public void testExpiration() throws InterruptedException {
        TTLCache<String, String> cache = TTLCache.<String, String>builder()
                .maxSize(10)
                .defaultTTL(100, TimeUnit.MILLISECONDS)
                .build();
        
        cache.put("key1", "value1");
        assertEquals("value1", cache.get("key1"));
        
        Thread.sleep(150); // 等待过期
        
        assertNull(cache.get("key1"));
        
        cache.close();
    }
    
    @Test
    public void testExpirationWithTTL() throws InterruptedException {
        TTLCache<String, String> cache = TTLCache.<String, String>builder()
                .maxSize(10)
                .defaultTTL(1000, TimeUnit.MILLISECONDS)
                .build();
        
        // 使用特定TTL的put
        cache.put("key1", "value1", 50, TimeUnit.MILLISECONDS);
        assertEquals("value1", cache.get("key1"));
        
        Thread.sleep(100);
        
        assertNull(cache.get("key1"));
        
        cache.close();
    }
    
    @Test
    public void testExpirationWithDefaultTTL() throws InterruptedException {
        TTLCache<String, String> cache = TTLCache.<String, String>builder()
                .maxSize(10)
                .defaultTTL(50, TimeUnit.MILLISECONDS)
                .build();
        
        cache.put("key1", "value1");
        assertEquals("value1", cache.get("key1"));
        
        Thread.sleep(100); // 等待过期
        
        assertNull(cache.get("key1"));
        
        cache.close();
    }
    
    @Test
    public void testLazyCleanup() throws InterruptedException {
        TTLCache<String, String> cache = TTLCache.<String, String>builder()
                .maxSize(10)
                .defaultTTL(100, TimeUnit.MILLISECONDS)
                .build();
        
        cache.put("key1", "value1");
        assertEquals("value1", cache.get("key1"));
        
        Thread.sleep(150); // 等待过期
        
        // 访问过期条目时会自动清理
        assertNull(cache.get("key1"));
        assertEquals(0, cache.size());
        
        cache.close();
    }
}