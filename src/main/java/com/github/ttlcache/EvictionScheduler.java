package com.github.ttlcache;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

class EvictionScheduler implements AutoCloseable {
    private final ScheduledExecutorService executorService;
    private final Runnable cleanupTask;
    private final long intervalMillis;
    private final AtomicBoolean isClosed = new AtomicBoolean(false);

    EvictionScheduler(Runnable cleanupTask, long intervalMillis) {
        this.cleanupTask = cleanupTask;
        this.intervalMillis = intervalMillis;
        this.executorService = Executors.newSingleThreadScheduledExecutor(
            r -> new Thread(r, "TTLCache-EvictionScheduler"));
    }

    void start() {
        if (isClosed.get()) {
            throw new IllegalStateException("Scheduler is already closed");
        }
        executorService.scheduleAtFixedRate(
            cleanupTask, 
            intervalMillis, 
            intervalMillis, 
            TimeUnit.MILLISECONDS);
    }

    @Override
    public void close() {
        if (isClosed.compareAndSet(false, true)) {
            executorService.shutdown();
            try {
                if (!executorService.awaitTermination(5, TimeUnit.SECONDS)) {
                    executorService.shutdownNow();
                }
            } catch (InterruptedException e) {
                executorService.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }
}