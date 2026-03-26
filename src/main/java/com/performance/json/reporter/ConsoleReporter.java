package com.performance.json.reporter;

import com.performance.json.metrics.BenchmarkResult;
import com.performance.json.metrics.MetricsCollector;
import com.performance.json.metrics.QueueMetrics;
import com.performance.json.pipeline.Pipeline;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Reports benchmark progress and results to console.
 * Provides real-time progress updates and final summary.
 */
public class ConsoleReporter {
    private final ScheduledExecutorService scheduler;
    private Pipeline pipeline;
    
    /**
     * Creates a new ConsoleReporter.
     */
    public ConsoleReporter() {
        this.scheduler = Executors.newSingleThreadScheduledExecutor();
    }
    
    /**
     * Starts periodic progress reporting.
     *
     * @param pipeline        the pipeline to monitor
     * @param intervalSeconds the reporting interval in seconds
     */
    public void start(Pipeline pipeline, long intervalSeconds) {
        this.pipeline = pipeline;
        scheduler.scheduleAtFixedRate(this::printStats, 0, intervalSeconds, TimeUnit.SECONDS);
    }
    
    /**
     * Prints current progress statistics.
     */
    private void printStats() {
        if (pipeline == null) {
            return;
        }
        
        MetricsCollector collector = pipeline.getMetricsCollector();
        QueueMetrics queueMetrics = collector.getQueueMetrics();
        
        System.out.printf("[PROGRESS] Queue: %d, Processed: %d, Produced: %d%n",
            queueMetrics.getCurrentQueueSize(),
            pipeline.getTotalProcessedCount(),
            pipeline.getProducerCount()
        );
    }
    
    /**
     * Stops the progress reporter.
     */
    public void stop() {
        scheduler.shutdown();
        try {
            if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
    
    /**
     * Prints the final benchmark results summary.
     *
     * @param result the benchmark result
     */
    public void printFinalResults(BenchmarkResult result) {
        System.out.println("\n========== BENCHMARK RESULTS ==========");
        System.out.printf("Total Operations: %d%n", result.getTotalOperations());
        System.out.printf("Mean Latency: %.2f μs%n", result.getMeanLatencyMicros());
        System.out.printf("P50 Latency: %d μs%n", result.getP50LatencyMicros());
        System.out.printf("P95 Latency: %d μs%n", result.getP95LatencyMicros());
        System.out.printf("P99 Latency: %d μs%n", result.getP99LatencyMicros());
        System.out.printf("Throughput: %.2f ops/sec%n", result.getThroughputOpsPerSecond());
        System.out.printf("Max Queue Size: %d%n", result.getMaxQueueSize());
        System.out.printf("GC Count: %d, GC Time: %d ms%n", result.getTotalGcCount(), result.getTotalGcTimeMillis());
        System.out.printf("Max Heap Used: %.2f MB%n", result.getMaxHeapUsedBytes() / (1024.0 * 1024.0));
        System.out.println("=======================================\n");
    }
}