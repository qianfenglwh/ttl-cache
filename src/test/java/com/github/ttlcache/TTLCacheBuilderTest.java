package com.github.ttlcache;

import com.github.ttlcache.exception.CacheException;
import org.junit.jupiter.api.Test;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

public class TTLCacheBuilderTest {
    
    @Test
    public void testBuilderWithValidParameters() {
        TTLCache<String, String> cache = TTLCache.<String, String>builder()
                .maxSize(100)
                .defaultTTL(500, TimeUnit.MILLISECONDS)
                .cleanupInterval(1000, TimeUnit.MILLISECONDS)
                .build();
        
        assertNotNull(cache);
        cache.close();
    }
    
    @Test
    public void testBuilderWithInvalidMaxSize() {
        assertThrows(IllegalArgumentException.class, () -> {
            TTLCache.<String, String>builder()
                    .maxSize(0)
                    .build();
        });
        
        assertThrows(IllegalArgumentException.class, () -> {
            TTLCache.<String, String>builder()
                    .maxSize(-1)
                    .build();
        });
    }
    
    @Test
    public void testBuilderWithInvalidTTL() {
        assertThrows(IllegalArgumentException.class, () -> {
            TTLCache.<String, String>builder()
                    .defaultTTL(0, TimeUnit.MILLISECONDS)
                    .build();
        });
        
        assertThrows(IllegalArgumentException.class, () -> {
            TTLCache.<String, String>builder()
                    .defaultTTL(-1, TimeUnit.MILLISECONDS)
                    .build();
        });
    }
    
    @Test
    public void testBuilderWithInvalidCleanupInterval() {
        assertThrows(IllegalArgumentException.class, () -> {
            TTLCache.<String, String>builder()
                    .cleanupInterval(0, TimeUnit.MILLISECONDS)
                    .build();
        });
        
        assertThrows(IllegalArgumentException.class, () -> {
            TTLCache.<String, String>builder()
                    .cleanupInterval(-1, TimeUnit.MILLISECONDS)
                    .build();
        });
    }
    
    @Test
    public void testBuilderDefaultValues() {
        TTLCache<String, String> cache = TTLCache.<String, String>builder()
                .build();
        
        assertNotNull(cache);
        cache.close();
    }
}