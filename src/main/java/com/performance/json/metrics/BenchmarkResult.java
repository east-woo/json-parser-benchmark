package com.performance.json.metrics;

import java.util.Map;

/**
 * Immutable result container for benchmark metrics.
 * Aggregates all collected metrics into a single result object.
 */
public class BenchmarkResult {
    private final String benchmarkName;
    private final long durationMillis;
    private final long totalOperations;
    private final double throughputOpsPerSecond;

    // Latency metrics
    private final double meanLatencyMicros;
    private final long p50LatencyMicros;
    private final long p95LatencyMicros;
    private final long p99LatencyMicros;
    private final long p999LatencyMicros;
    private final long maxLatencyMicros;
    private final long minLatencyMicros;

    // GC metrics
    private final long totalGcCount;
    private final long totalGcTimeMillis;
    private final Map<String, GcMetrics.GcStats> gcDetails;

    // Memory metrics
    private final long maxHeapUsedBytes;
    private final double avgHeapUsedBytes;
    private final long committedHeapBytes;
    private final long maxHeapSizeBytes;
    private final double peakHeapUsagePercent;

    // Queue metrics
    private final long maxQueueSize;
    private final double avgQueueSize;
    private final long emptyQueueCount;
    private final long fullQueueCount;
    private final double emptyQueuePercent;
    private final double fullQueuePercent;

    private BenchmarkResult(Builder builder) {
        this.benchmarkName = builder.benchmarkName;
        this.durationMillis = builder.durationMillis;
        this.totalOperations = builder.totalOperations;
        this.throughputOpsPerSecond = builder.throughputOpsPerSecond;

        this.meanLatencyMicros = builder.meanLatencyMicros;
        this.p50LatencyMicros = builder.p50LatencyMicros;
        this.p95LatencyMicros = builder.p95LatencyMicros;
        this.p99LatencyMicros = builder.p99LatencyMicros;
        this.p999LatencyMicros = builder.p999LatencyMicros;
        this.maxLatencyMicros = builder.maxLatencyMicros;
        this.minLatencyMicros = builder.minLatencyMicros;

        this.totalGcCount = builder.totalGcCount;
        this.totalGcTimeMillis = builder.totalGcTimeMillis;
        this.gcDetails = builder.gcDetails;

        this.maxHeapUsedBytes = builder.maxHeapUsedBytes;
        this.avgHeapUsedBytes = builder.avgHeapUsedBytes;
        this.committedHeapBytes = builder.committedHeapBytes;
        this.maxHeapSizeBytes = builder.maxHeapSizeBytes;
        this.peakHeapUsagePercent = builder.peakHeapUsagePercent;

        this.maxQueueSize = builder.maxQueueSize;
        this.avgQueueSize = builder.avgQueueSize;
        this.emptyQueueCount = builder.emptyQueueCount;
        this.fullQueueCount = builder.fullQueueCount;
        this.emptyQueuePercent = builder.emptyQueuePercent;
        this.fullQueuePercent = builder.fullQueuePercent;
    }

    // Getters

    public String getBenchmarkName() {
        return benchmarkName;
    }

    public long getDurationMillis() {
        return durationMillis;
    }

    public long getTotalOperations() {
        return totalOperations;
    }

    public double getThroughputOpsPerSecond() {
        return throughputOpsPerSecond;
    }

    public double getMeanLatencyMicros() {
        return meanLatencyMicros;
    }

    public long getP50LatencyMicros() {
        return p50LatencyMicros;
    }

    public long getP95LatencyMicros() {
        return p95LatencyMicros;
    }

    public long getP99LatencyMicros() {
        return p99LatencyMicros;
    }

    public long getP999LatencyMicros() {
        return p999LatencyMicros;
    }

    public long getMaxLatencyMicros() {
        return maxLatencyMicros;
    }

    public long getMinLatencyMicros() {
        return minLatencyMicros;
    }

    public long getTotalGcCount() {
        return totalGcCount;
    }

    public long getTotalGcTimeMillis() {
        return totalGcTimeMillis;
    }

    public Map<String, GcMetrics.GcStats> getGcDetails() {
        return gcDetails;
    }

    public long getMaxHeapUsedBytes() {
        return maxHeapUsedBytes;
    }

    public double getAvgHeapUsedBytes() {
        return avgHeapUsedBytes;
    }

    public long getCommittedHeapBytes() {
        return committedHeapBytes;
    }

    public long getMaxHeapSizeBytes() {
        return maxHeapSizeBytes;
    }

    public double getPeakHeapUsagePercent() {
        return peakHeapUsagePercent;
    }

    public long getMaxQueueSize() {
        return maxQueueSize;
    }

    public double getAvgQueueSize() {
        return avgQueueSize;
    }

    public long getEmptyQueueCount() {
        return emptyQueueCount;
    }

    public long getFullQueueCount() {
        return fullQueueCount;
    }

    public double getEmptyQueuePercent() {
        return emptyQueuePercent;
    }

    public double getFullQueuePercent() {
        return fullQueuePercent;
    }

    /**
     * Returns a formatted summary string of the benchmark results.
     *
     * @return formatted summary
     */
    public String toSummaryString() {
        StringBuilder sb = new StringBuilder();
        sb.append("=== Benchmark Results: ").append(benchmarkName).append(" ===\n");
        sb.append(String.format("Duration: %d ms (%.2f seconds)%n", durationMillis, durationMillis / 1000.0));
        sb.append(String.format("Total Operations: %d%n", totalOperations));
        sb.append(String.format("Throughput: %.2f ops/sec%n%n", throughputOpsPerSecond));

        sb.append("--- Latency ---\n");
        sb.append(String.format("Mean: %.2f µs%n", meanLatencyMicros));
        sb.append(String.format("P50: %d µs%n", p50LatencyMicros));
        sb.append(String.format("P95: %d µs%n", p95LatencyMicros));
        sb.append(String.format("P99: %d µs%n", p99LatencyMicros));
        sb.append(String.format("P99.9: %d µs%n", p999LatencyMicros));
        sb.append(String.format("Max: %d µs%n", maxLatencyMicros));
        sb.append(String.format("Min: %d µs%n%n", minLatencyMicros));

        sb.append("--- GC ---\n");
        sb.append(String.format("Total GC Count: %d%n", totalGcCount));
        sb.append(String.format("Total GC Time: %d ms%n%n", totalGcTimeMillis));

        sb.append("--- Memory ---\n");
        sb.append(String.format("Peak Heap Used: %.2f MB%n", maxHeapUsedBytes / (1024.0 * 1024.0)));
        sb.append(String.format("Avg Heap Used: %.2f MB%n", avgHeapUsedBytes / (1024.0 * 1024.0)));
        sb.append(String.format("Peak Usage: %.2f%%%n%n", peakHeapUsagePercent));

        sb.append("--- Queue ---\n");
        sb.append(String.format("Max Queue Size: %d%n", maxQueueSize));
        sb.append(String.format("Avg Queue Size: %.2f%n", avgQueueSize));
        sb.append(String.format("Empty Queue: %d (%.2f%%)%n", emptyQueueCount, emptyQueuePercent));
        sb.append(String.format("Full Queue: %d (%.2f%%)%n", fullQueueCount, fullQueuePercent));

        return sb.toString();
    }

    /**
     * Builder for creating BenchmarkResult instances.
     */
    public static class Builder {
        private String benchmarkName;
        private long durationMillis;
        private long totalOperations;
        private double throughputOpsPerSecond;

        private double meanLatencyMicros;
        private long p50LatencyMicros;
        private long p95LatencyMicros;
        private long p99LatencyMicros;
        private long p999LatencyMicros;
        private long maxLatencyMicros;
        private long minLatencyMicros;

        private long totalGcCount;
        private long totalGcTimeMillis;
        private Map<String, GcMetrics.GcStats> gcDetails;

        private long maxHeapUsedBytes;
        private double avgHeapUsedBytes;
        private long committedHeapBytes;
        private long maxHeapSizeBytes;
        private double peakHeapUsagePercent;

        private long maxQueueSize;
        private double avgQueueSize;
        private long emptyQueueCount;
        private long fullQueueCount;
        private double emptyQueuePercent;
        private double fullQueuePercent;

        public Builder benchmarkName(String benchmarkName) {
            this.benchmarkName = benchmarkName;
            return this;
        }

        public Builder durationMillis(long durationMillis) {
            this.durationMillis = durationMillis;
            return this;
        }

        public Builder totalOperations(long totalOperations) {
            this.totalOperations = totalOperations;
            return this;
        }

        public Builder throughputOpsPerSecond(double throughputOpsPerSecond) {
            this.throughputOpsPerSecond = throughputOpsPerSecond;
            return this;
        }

        public Builder meanLatencyMicros(double meanLatencyMicros) {
            this.meanLatencyMicros = meanLatencyMicros;
            return this;
        }

        public Builder p50LatencyMicros(long p50LatencyMicros) {
            this.p50LatencyMicros = p50LatencyMicros;
            return this;
        }

        public Builder p95LatencyMicros(long p95LatencyMicros) {
            this.p95LatencyMicros = p95LatencyMicros;
            return this;
        }

        public Builder p99LatencyMicros(long p99LatencyMicros) {
            this.p99LatencyMicros = p99LatencyMicros;
            return this;
        }

        public Builder p999LatencyMicros(long p999LatencyMicros) {
            this.p999LatencyMicros = p999LatencyMicros;
            return this;
        }

        public Builder maxLatencyMicros(long maxLatencyMicros) {
            this.maxLatencyMicros = maxLatencyMicros;
            return this;
        }

        public Builder minLatencyMicros(long minLatencyMicros) {
            this.minLatencyMicros = minLatencyMicros;
            return this;
        }

        public Builder totalGcCount(long totalGcCount) {
            this.totalGcCount = totalGcCount;
            return this;
        }

        public Builder totalGcTimeMillis(long totalGcTimeMillis) {
            this.totalGcTimeMillis = totalGcTimeMillis;
            return this;
        }

        public Builder gcDetails(Map<String, GcMetrics.GcStats> gcDetails) {
            this.gcDetails = gcDetails;
            return this;
        }

        public Builder maxHeapUsedBytes(long maxHeapUsedBytes) {
            this.maxHeapUsedBytes = maxHeapUsedBytes;
            return this;
        }

        public Builder avgHeapUsedBytes(double avgHeapUsedBytes) {
            this.avgHeapUsedBytes = avgHeapUsedBytes;
            return this;
        }

        public Builder committedHeapBytes(long committedHeapBytes) {
            this.committedHeapBytes = committedHeapBytes;
            return this;
        }

        public Builder maxHeapSizeBytes(long maxHeapSizeBytes) {
            this.maxHeapSizeBytes = maxHeapSizeBytes;
            return this;
        }

        public Builder peakHeapUsagePercent(double peakHeapUsagePercent) {
            this.peakHeapUsagePercent = peakHeapUsagePercent;
            return this;
        }

        public Builder maxQueueSize(long maxQueueSize) {
            this.maxQueueSize = maxQueueSize;
            return this;
        }

        public Builder avgQueueSize(double avgQueueSize) {
            this.avgQueueSize = avgQueueSize;
            return this;
        }

        public Builder emptyQueueCount(long emptyQueueCount) {
            this.emptyQueueCount = emptyQueueCount;
            return this;
        }

        public Builder fullQueueCount(long fullQueueCount) {
            this.fullQueueCount = fullQueueCount;
            return this;
        }

        public Builder emptyQueuePercent(double emptyQueuePercent) {
            this.emptyQueuePercent = emptyQueuePercent;
            return this;
        }

        public Builder fullQueuePercent(double fullQueuePercent) {
            this.fullQueuePercent = fullQueuePercent;
            return this;
        }

        public BenchmarkResult build() {
            return new BenchmarkResult(this);
        }
    }
}