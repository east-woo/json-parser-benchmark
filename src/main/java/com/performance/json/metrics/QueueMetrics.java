package com.performance.json.metrics;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Thread-safe queue metrics collection.
 * Tracks queue size statistics for producer-consumer patterns.
 */
public class QueueMetrics {
    private final BlockingQueue<?> queue;
    private final AtomicLong maxQueueSize = new AtomicLong(0);
    private final AtomicLong totalSamples = new AtomicLong(0);
    private final AtomicLong sumQueueSizes = new AtomicLong(0);
    private final AtomicLong emptyCount = new AtomicLong(0);
    private final AtomicLong fullCount = new AtomicLong(0);

    /**
     * Creates a new QueueMetrics instance for the given queue.
     *
     * @param queue the queue to monitor
     */
    public QueueMetrics(BlockingQueue<?> queue) {
        if (queue == null) {
            throw new IllegalArgumentException("Queue cannot be null");
        }
        this.queue = queue;
    }

    /**
     * Records the current queue size and updates statistics.
     */
    public void recordQueueSize() {
        int size = queue.size();
        maxQueueSize.updateAndGet(current -> Math.max(current, size));
        totalSamples.incrementAndGet();
        sumQueueSizes.addAndGet(size);

        if (size == 0) {
            emptyCount.incrementAndGet();
        }

        int remainingCapacity = queue.remainingCapacity();
        if (remainingCapacity == 0) {
            fullCount.incrementAndGet();
        }
    }

    /**
     * Returns the current queue size.
     *
     * @return current queue size
     */
    public int getCurrentQueueSize() {
        return queue.size();
    }

    /**
     * Returns the maximum queue size observed.
     *
     * @return max queue size
     */
    public long getMaxQueueSize() {
        return maxQueueSize.get();
    }

    /**
     * Returns the average queue size across all samples.
     *
     * @return average queue size
     */
    public double getAverageQueueSize() {
        long samples = totalSamples.get();
        if (samples == 0) {
            return 0;
        }
        return (double) sumQueueSizes.get() / samples;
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
     * Returns the number of times the queue was observed empty.
     *
     * @return empty count
     */
    public long getEmptyCount() {
        return emptyCount.get();
    }

    /**
     * Returns the number of times the queue was observed full.
     *
     * @return full count
     */
    public long getFullCount() {
        return fullCount.get();
    }

    /**
     * Returns the queue's capacity.
     *
     * @return queue capacity (Integer.MAX_VALUE if unbounded)
     */
    public int getQueueCapacity() {
        int remaining = queue.remainingCapacity();
        if (remaining == Integer.MAX_VALUE) {
            return Integer.MAX_VALUE;
        }
        return queue.size() + remaining;
    }

    /**
     * Returns the percentage of time the queue was empty.
     *
     * @return empty percentage (0-100)
     */
    public double getEmptyPercentage() {
        long samples = totalSamples.get();
        if (samples == 0) {
            return 0;
        }
        return (emptyCount.get() * 100.0) / samples;
    }

    /**
     * Returns the percentage of time the queue was full.
     *
     * @return full percentage (0-100)
     */
    public double getFullPercentage() {
        long samples = totalSamples.get();
        if (samples == 0) {
            return 0;
        }
        return (fullCount.get() * 100.0) / samples;
    }

    /**
     * Returns the current queue utilization as a percentage.
     *
     * @return utilization percentage (0-100)
     */
    public double getCurrentUtilizationPercent() {
        int capacity = getQueueCapacity();
        if (capacity == Integer.MAX_VALUE || capacity <= 0) {
            return 0; // Unbounded queue
        }
        return (queue.size() * 100.0) / capacity;
    }

    /**
     * Resets all metrics to initial state.
     */
    public void reset() {
        maxQueueSize.set(0);
        totalSamples.set(0);
        sumQueueSizes.set(0);
        emptyCount.set(0);
        fullCount.set(0);
    }

    /**
     * Returns a snapshot of current queue state.
     *
     * @return queue snapshot
     */
    public QueueSnapshot getSnapshot() {
        return new QueueSnapshot(
                queue.size(),
                queue.remainingCapacity(),
                getQueueCapacity(),
                getCurrentUtilizationPercent()
        );
    }

    /**
     * Immutable queue snapshot.
     */
    public static class QueueSnapshot {
        private final int currentSize;
        private final int remainingCapacity;
        private final int capacity;
        private final double utilizationPercent;

        public QueueSnapshot(int currentSize, int remainingCapacity, int capacity, double utilizationPercent) {
            this.currentSize = currentSize;
            this.remainingCapacity = remainingCapacity;
            this.capacity = capacity;
            this.utilizationPercent = utilizationPercent;
        }

        public int getCurrentSize() {
            return currentSize;
        }

        public int getRemainingCapacity() {
            return remainingCapacity;
        }

        public int getCapacity() {
            return capacity;
        }

        public double getUtilizationPercent() {
            return utilizationPercent;
        }

        @Override
        public String toString() {
            return String.format("QueueSnapshot{size=%d, remaining=%d, capacity=%d, utilization=%.2f%%}",
                    currentSize, remainingCapacity, capacity, utilizationPercent);
        }
    }
}