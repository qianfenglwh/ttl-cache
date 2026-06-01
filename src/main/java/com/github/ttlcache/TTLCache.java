package com.github.ttlcache;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class TTLCache<K, V> implements AutoCloseable {
    private final ConcurrentHashMap<K, CacheEntry<V>> cache;
    private final int maxSize;
    private final long defaultTTLMillis;
    private final long cleanupIntervalMillis;
    private final EvictionScheduler scheduler;
    private final AtomicBoolean isClosed = new AtomicBoolean(false);
    
    TTLCache(int maxSize, long defaultTTLMillis, long cleanupIntervalMillis) {
        this.maxSize = maxSize;
        this.defaultTTLMillis = defaultTTLMillis;
        this.cleanupIntervalMillis = cleanupIntervalMillis;
        this.cache = new ConcurrentHashMap<>();
        this.scheduler = new EvictionScheduler(this::cleanup, cleanupIntervalMillis);
        this.scheduler.start();
    }
    
    public static <K, V> TTLCacheBuilder<K, V> builder() {
        return new TTLCacheBuilder<>();
    }
    
    public void put(K key, V value, long ttl, TimeUnit unit) {
        checkKeyAndValue(key, value);
        if (ttl <= 0) {
            throw new IllegalArgumentException("TTL must be positive");
        }
        
        long ttlNanos = unit.toNanos(ttl);
        CacheEntry<V> newEntry = new CacheEntry<>(value, ttlNanos);
        
        // 使用 compute 避免读-修改-写竞争
        cache.compute(key, (k, existingEntry) -> {
            // 在这里我们直接替换新条目，同时检查容量限制（如果有需要）
            processSizeLimit(k);
            return newEntry;
        });
    }
    
    public void put(K key, V value) {
        checkKeyAndValue(key, value);
        
        long ttlNanos = TimeUnit.MILLISECONDS.toNanos(defaultTTLMillis);
        CacheEntry<V> newEntry = new CacheEntry<>(value, ttlNanos);
        
        // 用 compute 避免读-修改-写竞争
        cache.compute(key, (k, existingEntry) -> {
            processSizeLimit(k);
            return newEntry;
        });
    }
    
    public V get(K key) {
        if (key == null) {
            throw new NullPointerException("key cannot be null");
        }

        // 使用 compute 访问条目，如果过期则自动移除
        CacheEntry<V> result = cache.compute(key, (k, entry) -> {
            if (entry == null) {
                return null;
            }

            // 检查条目是否过期
            if (entry.isExpired()) {
                return null; // 自动从 cache 中移除已过期的条目
            }

            return entry; // 返回未过期的条目
        });
        
        return result != null ? result.getValue() : null;
    }
    
    public V remove(K key) {
        if (key == null) {
            throw new NullPointerException("key cannot be null");
        }
        
        CacheEntry<V> removedEntry = cache.remove(key);
        return removedEntry != null ? removedEntry.getValue() : null;
    }
    
    public int size() {
        // 遍历缓存来统计未过期条目，不加锁
        int count = 0;
        for (CacheEntry<V> entry : cache.values()) {
            if (entry != null && !entry.isExpired()) {
                count++;
            }
        }
        return count;
    }
    
    public void clear() {
        cache.clear();
    }
    
    @Override
    public void close() {
        if (isClosed.compareAndSet(false, true)) {
            scheduler.close();
        }
    }
    
    // 用于后台清理的私有方法
    private void cleanup() {
        // 使用迭代器删除过期条目
        cache.entrySet().removeIf(entry -> entry.getValue() == null || entry.getValue().isExpired());
    }
    
    // 处理容量限制的私有方法
    private void processSizeLimit(K key) {
        if (cache.size() >= maxSize) {
            // 先执行一次惰性扫描，移除过期条目
            cleanup();

            // 如果仍然超限，需要从缓存中移除一些条目
            if (cache.size() >= maxSize) {
                // 找到最早过期的条目并删除
                K oldestKey = null;
                long earliestExpiry = Long.MAX_VALUE;
                
                // 遍历所有条目，包括过期和未过期的条目，找出最早过期的条目
                for (var entry : cache.entrySet()) {
                    CacheEntry<V> cacheEntry = entry.getValue();
                    if (cacheEntry != null && cacheEntry.getExpiryTimestamp() < earliestExpiry) {
                        earliestExpiry = cacheEntry.getExpiryTimestamp();
                        oldestKey = entry.getKey();
                    }
                }
                
                // 删除最早过期的条目（即使是过期的）
                if (oldestKey != null) {
                    cache.remove(oldestKey);
                }
            }
        }
    }
    
    // 检查 key 和 value 是否为 null 的辅助方法
    private void checkKeyAndValue(K key, V value) {
        if (key == null) {
            throw new NullPointerException("key cannot be null");
        }
        if (value == null) {
            throw new NullPointerException("value cannot be null");
        }
    }
}