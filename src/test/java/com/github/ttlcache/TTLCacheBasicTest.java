package com.github.ttlcache;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class TTLCacheBasicTest {
    
    @Test
    public void testPutAndGet() {
        TTLCache<String, String> cache = TTLCache.<String, String>builder()
                .maxSize(10)
                .defaultTTL(1000, java.util.concurrent.TimeUnit.MILLISECONDS)
                .build();
        
        // 测试 put 和 get
        cache.put("key1", "value1");
        assertEquals("value1", cache.get("key1"));
        
        // 测试覆盖
        cache.put("key1", "value2");
        assertEquals("value2", cache.get("key1"));
        
        cache.close();
    }
    
    @Test
    public void testRemove() {
        TTLCache<String, String> cache = TTLCache.<String, String>builder()
                .maxSize(10)
                .defaultTTL(1000, java.util.concurrent.TimeUnit.MILLISECONDS)
                .build();
        
        cache.put("key1", "value1");
        assertEquals("value1", cache.remove("key1"));
        assertNull(cache.remove("key1")); // 删除后再次删除应该返回 null
        
        cache.close();
    }
    
    @Test
    public void testSize() {
        TTLCache<String, String> cache = TTLCache.<String, String>builder()
                .maxSize(10)
                .defaultTTL(1000, java.util.concurrent.TimeUnit.MILLISECONDS)
                .build();
        
        assertEquals(0, cache.size());
        
        cache.put("key1", "value1");
        cache.put("key2", "value2");
        assertEquals(2, cache.size());
        
        cache.remove("key1");
        assertEquals(1, cache.size());
        
        cache.clear();
        assertEquals(0, cache.size());
        
        cache.close();
    }
    
    @Test
    public void testPutWithTTL() {
        TTLCache<String, String> cache = TTLCache.<String, String>builder()
                .maxSize(10)
                .defaultTTL(1000, java.util.concurrent.TimeUnit.MILLISECONDS)
                .build();
        
        cache.put("key1", "value1", 500, java.util.concurrent.TimeUnit.MILLISECONDS);
        assertEquals("value1", cache.get("key1"));
        
        cache.close();
    }
}