package com.performance.json.metrics;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.MemoryUsage;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Thread-safe memory metrics collection.
 * Tracks heap usage with peak tracking.
 */
public class MemoryMetrics {
    private final Runtime runtime = Runtime.getRuntime();
    private final MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
    private final AtomicLong maxHeapUsed = new AtomicLong(0);
    private final AtomicLong totalSamples = new AtomicLong(0);
    private final AtomicLong sumHeapUsed = new AtomicLong(0);

    /**
     * Records current heap usage and updates peak if necessary.
     */
    public void recordHeapUsage() {
        long used = getCurrentHeapUsedBytes();
        maxHeapUsed.updateAndGet(current -> Math.max(current, used));
        totalSamples.incrementAndGet();
        sumHeapUsed.addAndGet(used);
    }

    /**
     * Returns the current heap used in bytes.
     *
     * @return current heap used in bytes
     */
    public long getCurrentHeapUsedBytes() {
        MemoryUsage heapUsage = memoryBean.getHeapMemoryUsage();
        if (heapUsage != null) {
            return heapUsage.getUsed();
        }
        // Fallback to Runtime if MemoryMXBean is not available
        return runtime.totalMemory() - runtime.freeMemory();
    }

    /**
     * Returns the maximum heap used in bytes during the benchmark.
     *
     * @return max heap used in bytes
     */
    public long getMaxHeapUsedBytes() {
        return maxHeapUsed.get();
    }

    /**
     * Returns the average heap used in bytes during the benchmark.
     *
     * @return average heap used in bytes
     */
    public double getAverageHeapUsedBytes() {
        long samples = totalSamples.get();
        if (samples == 0) {
            return 0;
        }
        return (double) sumHeapUsed.get() / samples;
    }

    /**
     * Returns the committed heap size in bytes.
     *
     * @return committed heap size in bytes
     */
    public long getCommittedHeapBytes() {
        MemoryUsage heapUsage = memoryBean.getHeapMemoryUsage();
        if (heapUsage != null) {
            return heapUsage.getCommitted();
        }
        return runtime.totalMemory();
    }

    /**
     * Returns the maximum heap size (Xmx) in bytes.
     *
     * @return max heap size in bytes
     */
    public long getMaxHeapSizeBytes() {
        MemoryUsage heapUsage = memoryBean.getHeapMemoryUsage();
        if (heapUsage != null) {
            return heapUsage.getMax();
        }
        return runtime.maxMemory();
    }

    /**
     * Returns the total number of samples taken.
     *
     * @return total samples
     */
    public long getTotalSamples() {
        return totalSamples.get();
    }

    /**
     * Returns heap usage as a percentage of max heap.
     *
     * @return heap usage percentage (0-100)
     */
    public double getHeapUsagePercent() {
        long max = getMaxHeapSizeBytes();
        if (max <= 0) {
            return 0;
        }
        long used = getCurrentHeapUsedBytes();
        return (used * 100.0) / max;
    }

    /**
     * Returns peak heap usage as a percentage of max heap.
     *
     * @return peak heap usage percentage (0-100)
     */
    public double getPeakHeapUsagePercent() {
        long max = getMaxHeapSizeBytes();
        if (max <= 0) {
            return 0;
        }
        long peak = getMaxHeapUsedBytes();
        return (peak * 100.0) / max;
    }

    /**
     * Resets all metrics to initial state.
     */
    public void reset() {
        maxHeapUsed.set(0);
        totalSamples.set(0);
        sumHeapUsed.set(0);
    }

    /**
     * Returns a snapshot of current memory state.
     *
     * @return memory snapshot
     */
    public MemorySnapshot getSnapshot() {
        return new MemorySnapshot(
                getCurrentHeapUsedBytes(),
                getCommittedHeapBytes(),
                getMaxHeapSizeBytes(),
                getHeapUsagePercent()
        );
    }

    /**
     * Immutable memory snapshot.
     */
    public static class MemorySnapshot {
        private final long usedBytes;
        private final long committedBytes;
        private final long maxBytes;
        private final double usagePercent;

        public MemorySnapshot(long usedBytes, long committedBytes, long maxBytes, double usagePercent) {
            this.usedBytes = usedBytes;
            this.committedBytes = committedBytes;
            this.maxBytes = maxBytes;
            this.usagePercent = usagePercent;
        }

        public long getUsedBytes() {
            return usedBytes;
        }

        public long getCommittedBytes() {
            return committedBytes;
        }

        public long getMaxBytes() {
            return maxBytes;
        }

        public double getUsagePercent() {
            return usagePercent;
        }

        @Override
        public String toString() {
            return String.format("MemorySnapshot{used=%d MB, committed=%d MB, max=%d MB, usage=%.2f%%}",
                    usedBytes / (1024 * 1024),
                    committedBytes / (1024 * 1024),
                    maxBytes / (1024 * 1024),
                    usagePercent);
        }
    }
}