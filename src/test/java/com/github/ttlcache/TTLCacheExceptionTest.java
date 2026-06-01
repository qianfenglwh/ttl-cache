package com.github.ttlcache;

import com.github.ttlcache.exception.CacheException;
import org.junit.jupiter.api.Test;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

public class TTLCacheExceptionTest {
    
    @Test
    public void testPutWithNullKey() {
        TTLCache<String, String> cache = TTLCache.<String, String>builder()
                .maxSize(10)
                .defaultTTL(1000, TimeUnit.MILLISECONDS)
                .build();
        
        assertThrows(NullPointerException.class, () -> {
            cache.put(null, "value");
        });
        
        cache.close();
    }
    
    @Test
    public void testPutWithNullValue() {
        TTLCache<String, String> cache = TTLCache.<String, String>builder()
                .maxSize(10)
                .defaultTTL(1000, TimeUnit.MILLISECONDS)
                .build();
        
        assertThrows(NullPointerException.class, () -> {
            cache.put("key", null);
        });
        
        cache.close();
    }
    
    @Test
    public void testPutWithInvalidTTL() {
        TTLCache<String, String> cache = TTLCache.<String, String>builder()
                .maxSize(10)
                .defaultTTL(1000, TimeUnit.MILLISECONDS)
                .build();
        
        assertThrows(IllegalArgumentException.class, () -> {
            cache.put("key", "value", 0, TimeUnit.MILLISECONDS);
        });
        
        assertThrows(IllegalArgumentException.class, () -> {
            cache.put("key", "value", -1, TimeUnit.MILLISECONDS);
        });
        
        cache.close();
    }
    
    @Test
    public void testRemoveWithNullKey() {
        TTLCache<String, String> cache = TTLCache.<String, String>builder()
                .maxSize(10)
                .defaultTTL(1000, TimeUnit.MILLISECONDS)
                .build();
        
        assertThrows(NullPointerException.class, () -> {
            cache.remove(null);
        });
        
        cache.close();
    }
    
    @Test
    public void testGetWithNullKey() {
        TTLCache<String, String> cache = TTLCache.<String, String>builder()
                .maxSize(10)
                .defaultTTL(1000, TimeUnit.MILLISECONDS)
                .build();
        
        assertThrows(NullPointerException.class, () -> {
            cache.get(null);
        });
        
        cache.close();
    }
    
    @Test
    public void testBuilderWithInvalidMaxSizeInBuild() {
        assertThrows(IllegalArgumentException.class, () -> {
            TTLCache.<String, String>builder()
                    .maxSize(0)
                    .build();
        });
    }
}