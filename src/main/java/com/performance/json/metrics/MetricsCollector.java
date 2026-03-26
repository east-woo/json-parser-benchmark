package com.performance.json.metrics;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Central metrics collector that aggregates all benchmark metrics.
 * Thread-safe for use in multi-threaded benchmark scenarios.
 */
public class MetricsCollector {
    private final LatencyMetrics latencyMetrics;
    private final GcMetrics gcMetrics;
    private final MemoryMetrics memoryMetrics;
    private final QueueMetrics queueMetrics;

    private final long startTimeNanos;
    private final AtomicLong endTimeNanos = new AtomicLong(0);
    private final AtomicLong operationCount = new AtomicLong(0);
    private volatile boolean finished = false;

    private final String benchmarkName;

    /**
     * Creates a new MetricsCollector for the given queue.
     *
     * @param queue the queue to monitor (must not be null)
     */
    public MetricsCollector(BlockingQueue<?> queue) {
        this(queue, "Benchmark");
    }

    /**
     * Creates a new MetricsCollector for the given queue with a custom name.
     *
     * @param queue          the queue to monitor (must not be null)
     * @param benchmarkName  the name of the benchmark
     */
    public MetricsCollector(BlockingQueue<?> queue, String benchmarkName) {
        if (queue == null) {
            throw new IllegalArgumentException("Queue cannot be null");
        }
        this.benchmarkName = benchmarkName != null ? benchmarkName : "Benchmark";
        this.queueMetrics = new QueueMetrics(queue);
        this.gcMetrics = new GcMetrics();
        this.memoryMetrics = new MemoryMetrics();
        this.latencyMetrics = new LatencyMetrics();
        this.startTimeNanos = System.nanoTime();
    }

    /**
     * Records a processing time measurement in nanoseconds.
     *
     * @param nanos processing time in nanoseconds
     */
    public void recordProcessingTime(long nanos) {
        if (finished) {
            return;
        }
        latencyMetrics.recordLatency(nanos);
        operationCount.incrementAndGet();
    }

    /**
     * Records a queue size snapshot.
     */
    public void recordQueueSnapshot() {
        if (finished) {
            return;
        }
        queueMetrics.recordQueueSize();
    }

    /**
     * Records a memory usage snapshot.
     */
    public void recordMemorySnapshot() {
        if (finished) {
            return;
        }
        memoryMetrics.recordHeapUsage();
    }

    /**
     * Increments the operation count.
     */
    public void incrementOperationCount() {
        if (finished) {
            return;
        }
        operationCount.incrementAndGet();
    }

    /**
     * Adds to the operation count.
     *
     * @param delta the number of operations to add
     */
    public void addOperationCount(long delta) {
        if (finished || delta <= 0) {
            return;
        }
        operationCount.addAndGet(delta);
    }

    /**
     * Marks the benchmark as finished and records the end time.
     */
    public void finish() {
        if (!finished) {
            finished = true;
            endTimeNanos.set(System.nanoTime());
        }
    }

    /**
     * Returns whether the benchmark has finished.
     *
     * @return true if finished
     */
    public boolean isFinished() {
        return finished;
    }

    /**
     * Returns the elapsed time in milliseconds.
     *
     * @return elapsed time in ms
     */
    public long getElapsedTimeMillis() {
        long end = finished ? endTimeNanos.get() : System.nanoTime();
        return (end - startTimeNanos) / 1_000_000;
    }

    /**
     * Returns the total number of operations recorded.
     *
     * @return operation count
     */
    public long getOperationCount() {
        return operationCount.get();
    }

    /**
     * Returns the throughput in operations per second.
     *
     * @return ops per second
     */
    public double getThroughputOpsPerSecond() {
        long elapsedMillis = getElapsedTimeMillis();
        if (elapsedMillis <= 0) {
            return 0;
        }
        return (operationCount.get() * 1000.0) / elapsedMillis;
    }

    /**
     * Returns the latency metrics instance.
     *
     * @return latency metrics
     */
    public LatencyMetrics getLatencyMetrics() {
        return latencyMetrics;
    }

    /**
     * Returns the GC metrics instance.
     *
     * @return GC metrics
     */
    public GcMetrics getGcMetrics() {
        return gcMetrics;
    }

    /**
     * Returns the memory metrics instance.
     *
     * @return memory metrics
     */
    public MemoryMetrics getMemoryMetrics() {
        return memoryMetrics;
    }

    /**
     * Returns the queue metrics instance.
     *
     * @return queue metrics
     */
    public QueueMetrics getQueueMetrics() {
        return queueMetrics;
    }

    /**
     * Aggregates all collected metrics into a BenchmarkResult.
     * Automatically calls finish() if not already called.
     *
     * @return aggregated benchmark result
     */
    public BenchmarkResult getResults() {
        if (!finished) {
            finish();
        }

        long durationMillis = getElapsedTimeMillis();
        long totalOps = operationCount.get();
        double throughput = getThroughputOpsPerSecond();

        return new BenchmarkResult.Builder()
                .benchmarkName(benchmarkName)
                .durationMillis(durationMillis)
                .totalOperations(totalOps)
                .throughputOpsPerSecond(throughput)

                // Latency metrics
                .meanLatencyMicros(latencyMetrics.getMeanLatencyMicros())
                .p50LatencyMicros(latencyMetrics.getP50Micros())
                .p95LatencyMicros(latencyMetrics.getP95Micros())
                .p99LatencyMicros(latencyMetrics.getP99Micros())
                .p999LatencyMicros(latencyMetrics.getP999Micros())
                .maxLatencyMicros(latencyMetrics.getMaxMicros())
                .minLatencyMicros(latencyMetrics.getMinMicros())

                // GC metrics
                .totalGcCount(gcMetrics.getTotalGcCount())
                .totalGcTimeMillis(gcMetrics.getTotalGcTimeMillis())
                .gcDetails(gcMetrics.getDetailedStats())

                // Memory metrics
                .maxHeapUsedBytes(memoryMetrics.getMaxHeapUsedBytes())
                .avgHeapUsedBytes(memoryMetrics.getAverageHeapUsedBytes())
                .committedHeapBytes(memoryMetrics.getCommittedHeapBytes())
                .maxHeapSizeBytes(memoryMetrics.getMaxHeapSizeBytes())
                .peakHeapUsagePercent(memoryMetrics.getPeakHeapUsagePercent())

                // Queue metrics
                .maxQueueSize(queueMetrics.getMaxQueueSize())
                .avgQueueSize(queueMetrics.getAverageQueueSize())
                .emptyQueueCount(queueMetrics.getEmptyCount())
                .fullQueueCount(queueMetrics.getFullCount())
                .emptyQueuePercent(queueMetrics.getEmptyPercentage())
                .fullQueuePercent(queueMetrics.getFullPercentage())

                .build();
    }

    /**
     * Resets all metrics to initial state.
     * Note: This creates new GC metrics instance to reset initial GC state.
     */
    public void reset() {
        latencyMetrics.reset();
        memoryMetrics.reset();
        queueMetrics.reset();
        operationCount.set(0);
        endTimeNanos.set(0);
        finished = false;
    }

    /**
     * Returns a formatted summary string of current metrics.
     *
     * @return formatted summary
     */
    public String getSummary() {
        return getResults().toSummaryString();
    }

    /**
     * Creates a snapshot of current metrics without finishing the benchmark.
     *
     * @return current metrics snapshot
     */
    public MetricsSnapshot getSnapshot() {
        return new MetricsSnapshot(
                getElapsedTimeMillis(),
                operationCount.get(),
                getThroughputOpsPerSecond(),
                latencyMetrics.getMeanLatencyMicros(),
                latencyMetrics.getP50Micros(),
                latencyMetrics.getP99Micros(),
                gcMetrics.getTotalGcCount(),
                gcMetrics.getTotalGcTimeMillis(),
                memoryMetrics.getMaxHeapUsedBytes(),
                queueMetrics.getMaxQueueSize()
        );
    }

    /**
     * Immutable snapshot of metrics at a point in time.
     */
    public static class MetricsSnapshot {
        private final long elapsedMillis;
        private final long operationCount;
        private final double throughput;
        private final double meanLatencyMicros;
        private final long p50LatencyMicros;
        private final long p99LatencyMicros;
        private final long gcCount;
        private final long gcTimeMillis;
        private final long maxHeapBytes;
        private final long maxQueueSize;

        public MetricsSnapshot(long elapsedMillis, long operationCount, double throughput,
                                double meanLatencyMicros, long p50LatencyMicros, long p99LatencyMicros,
                                long gcCount, long gcTimeMillis, long maxHeapBytes, long maxQueueSize) {
            this.elapsedMillis = elapsedMillis;
            this.operationCount = operationCount;
            this.throughput = throughput;
            this.meanLatencyMicros = meanLatencyMicros;
            this.p50LatencyMicros = p50LatencyMicros;
            this.p99LatencyMicros = p99LatencyMicros;
            this.gcCount = gcCount;
            this.gcTimeMillis = gcTimeMillis;
            this.maxHeapBytes = maxHeapBytes;
            this.maxQueueSize = maxQueueSize;
        }

        public long getElapsedMillis() {
            return elapsedMillis;
        }

        public long getOperationCount() {
            return operationCount;
        }

        public double getThroughput() {
            return throughput;
        }

        public double getMeanLatencyMicros() {
            return meanLatencyMicros;
        }

        public long getP50LatencyMicros() {
            return p50LatencyMicros;
        }

        public long getP99LatencyMicros() {
            return p99LatencyMicros;
        }

        public long getGcCount() {
            return gcCount;
        }

        public long getGcTimeMillis() {
            return gcTimeMillis;
        }

        public long getMaxHeapBytes() {
            return maxHeapBytes;
        }

        public long getMaxQueueSize() {
            return maxQueueSize;
        }

        @Override
        public String toString() {
            return String.format("Snapshot{elapsed=%dms, ops=%d, throughput=%.2f/s, meanLat=%.2fµs, p99=%dµs, gc=%d/%dms, heap=%dMB, queue=%d}",
                    elapsedMillis, operationCount, throughput, meanLatencyMicros, p99LatencyMicros,
                    gcCount, gcTimeMillis, maxHeapBytes / (1024 * 1024), maxQueueSize);
        }
    }
}