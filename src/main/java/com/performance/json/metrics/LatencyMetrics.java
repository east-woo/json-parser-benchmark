package com.performance.json.metrics;

import org.HdrHistogram.Histogram;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Thread-safe latency metrics collection using HdrHistogram.
 * Tracks latency distribution with percentile support.
 */
public class LatencyMetrics {
    private final Histogram histogram;
    private final AtomicLong totalCount = new AtomicLong(0);
    private final AtomicLong totalTimeNanos = new AtomicLong(0);

    /**
     * Creates a new LatencyMetrics instance with 3 significant digits precision.
     */
    public LatencyMetrics() {
        this.histogram = new Histogram(3); // 3 significant digits
    }

    /**
     * Records a latency measurement in nanoseconds.
     * Internally converts to microseconds for histogram storage.
     *
     * @param nanos latency in nanoseconds
     */
    public void recordLatency(long nanos) {
        if (nanos < 0) {
            return; // Ignore negative values
        }
        histogram.recordValue(nanos / 1000); // Convert to microseconds
        totalCount.incrementAndGet();
        totalTimeNanos.addAndGet(nanos);
    }

    /**
     * Returns the mean latency in microseconds.
     *
     * @return mean latency in microseconds
     */
    public double getMeanMicros() {
        return histogram.getMean();
    }

    /**
     * Returns the 50th percentile latency in microseconds.
     *
     * @return p50 latency in microseconds
     */
    public long getP50Micros() {
        return histogram.getValueAtPercentile(50.0);
    }

    /**
     * Returns the 95th percentile latency in microseconds.
     *
     * @return p95 latency in microseconds
     */
    public long getP95Micros() {
        return histogram.getValueAtPercentile(95.0);
    }

    /**
     * Returns the 99th percentile latency in microseconds.
     *
     * @return p99 latency in microseconds
     */
    public long getP99Micros() {
        return histogram.getValueAtPercentile(99.0);
    }

    /**
     * Returns the 99.9th percentile latency in microseconds.
     *
     * @return p99.9 latency in microseconds
     */
    public long getP999Micros() {
        return histogram.getValueAtPercentile(99.9);
    }

    /**
     * Returns the maximum recorded latency in microseconds.
     *
     * @return max latency in microseconds
     */
    public long getMaxMicros() {
        return histogram.getMaxValue();
    }

    /**
     * Returns the minimum recorded latency in microseconds.
     *
     * @return min latency in microseconds
     */
    public long getMinMicros() {
        return histogram.getMinNonZeroValue();
    }

    /**
     * Returns the total count of recorded latencies.
     *
     * @return total count
     */
    public long getTotalCount() {
        return totalCount.get();
    }

    /**
     * Returns the mean latency in microseconds calculated from total time.
     * This is more accurate than histogram mean for small sample sizes.
     *
     * @return mean latency in microseconds
     */
    public double getMeanLatencyMicros() {
        long count = totalCount.get();
        if (count == 0) {
            return 0;
        }
        return (totalTimeNanos.get() / 1000.0) / count;
    }

    /**
     * Returns the total time spent processing in nanoseconds.
     *
     * @return total time in nanoseconds
     */
    public long getTotalTimeNanos() {
        return totalTimeNanos.get();
    }

    /**
     * Resets all metrics to initial state.
     */
    public void reset() {
        histogram.reset();
        totalCount.set(0);
        totalTimeNanos.set(0);
    }

    /**
     * Returns a snapshot of the histogram for detailed analysis.
     *
     * @return copy of the histogram
     */
    public Histogram getHistogramSnapshot() {
        return histogram.copy();
    }
}