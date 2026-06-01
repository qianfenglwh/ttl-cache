package com.github.ttlcache;

import org.junit.jupiter.api.Test;

import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

public class TTLCacheConcurrencyTest {
    
    @Test
    public void testConcurrentPutAndGet() throws InterruptedException {
        TTLCache<String, String> cache = TTLCache.<String, String>builder()
                .maxSize(100)
                .defaultTTL(1000, java.util.concurrent.TimeUnit.MILLISECONDS)
                .build();
        
        int threadCount = 100;
        ExecutorService executorService = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);
        
        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            executorService.submit(() -> {
                try {
                    String key = "key" + threadId;
                    cache.put(key, "value" + threadId);
                    assertEquals("value" + threadId, cache.get(key));
                } finally {
                    latch.countDown();
                }
            });
        }
        
        latch.await(5, TimeUnit.SECONDS);
        executorService.shutdown();
        
        assertEquals(threadCount, cache.size());
        cache.close();
    }
    
    @Test
    public void testConcurrentOperations() throws InterruptedException {
        TTLCache<String, String> cache = TTLCache.<String, String>builder()
                .maxSize(100)
                .defaultTTL(1000, java.util.concurrent.TimeUnit.MILLISECONDS)
                .build();
        
        int threadCount = 50;
        ExecutorService executorService = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);
        
        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            executorService.submit(() -> {
                try {
                    // 执行多种操作
                    cache.put("key" + threadId, "value" + threadId);
                    String value = cache.get("key" + threadId);
                    assertEquals("value" + threadId, value);
                    cache.remove("key" + threadId);
                } finally {
                    latch.countDown();
                }
            });
        }
        
        latch.await(5, TimeUnit.SECONDS);
        executorService.shutdown();
        
        assertEquals(0, cache.size());
        cache.close();
    }
    
    @Test
    public void testConcurrentExpiration() throws InterruptedException {
        TTLCache<String, String> cache = TTLCache.<String, String>builder()
                .maxSize(50)
                .defaultTTL(10, TimeUnit.MILLISECONDS)
                .build();
        
        int threadCount = 20;
        ExecutorService executorService = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);
        
        for (int i = 0; i < threadCount; i++) {
            final int threadId = i;
            executorService.submit(() -> {
                try {
                    // 多线程写入
                    cache.put("key" + threadId, "value" + threadId);
                    
                    // 一些线程读取一些线程等待过期
                    if (threadId % 2 == 0) {
                        Thread.sleep(15); // 使部分条目过期
                    }
                    
                    // 读取（可能会触发清理）
                    cache.get("key" + threadId);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    latch.countDown();
                }
            });
        }
        
        latch.await(5, TimeUnit.SECONDS);
        executorService.shutdown();
        
        // 确保不会抛出异常或死锁
        cache.close();
    }
}