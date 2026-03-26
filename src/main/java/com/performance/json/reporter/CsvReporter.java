package com.performance.json.reporter;

import com.performance.json.config.BenchmarkConfig;
import com.performance.json.metrics.BenchmarkResult;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Reports benchmark results to CSV file.
 * Creates timestamped output files with comprehensive metrics.
 */
public class CsvReporter {
    private static final String[] HEADERS = {
        "parser", "threads", "tps", "jsonSize", "durationSeconds",
        "totalOperations", "meanLatencyMicros", "p50LatencyMicros", "p95LatencyMicros", "p99LatencyMicros",
        "throughput", "maxQueueSize", "gcCount", "gcTimeMillis", "maxHeapUsedMB"
    };
    
    private final String filename;
    private boolean headerWritten = false;
    
    /**
     * Creates a CsvReporter with auto-generated filename based on timestamp.
     */
    public CsvReporter() {
        this("benchmark_results_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".csv");
    }
    
    /**
     * Creates a CsvReporter with specified filename.
     *
     * @param filename the output CSV filename
     */
    public CsvReporter(String filename) {
        this.filename = filename;
    }
    
    /**
     * Writes a benchmark result to the CSV file.
     * Writes header on first call if not already written.
     *
     * @param result the benchmark result to write
     * @param config the benchmark configuration
     */
    public void writeResult(BenchmarkResult result, BenchmarkConfig config) {
        try (PrintWriter writer = new PrintWriter(new BufferedWriter(new FileWriter(filename, true)))) {
            if (!headerWritten) {
                writer.println(String.join(",", HEADERS));
                headerWritten = true;
            }
            
            double maxHeapMB = result.getMaxHeapUsedBytes() / (1024.0 * 1024.0);
            
            writer.printf("%s,%d,%d,%s,%d,%d,%.2f,%d,%d,%d,%.2f,%d,%d,%d,%.2f%n",
                config.getParserType(),
                config.getThreadCount(),
                config.getTargetTps(),
                config.getJsonSize(),
                config.getDurationSeconds(),
                result.getTotalOperations(),
                result.getMeanLatencyMicros(),
                result.getP50LatencyMicros(),
                result.getP95LatencyMicros(),
                result.getP99LatencyMicros(),
                result.getThroughputOpsPerSecond(),
                result.getMaxQueueSize(),
                result.getTotalGcCount(),
                result.getTotalGcTimeMillis(),
                maxHeapMB
            );
        } catch (IOException e) {
            System.err.println("Error writing CSV: " + e.getMessage());
        }
    }
    
    /**
     * Returns the output filename.
     *
     * @return the CSV filename
     */
    public String getFilename() {
        return filename;
    }
}