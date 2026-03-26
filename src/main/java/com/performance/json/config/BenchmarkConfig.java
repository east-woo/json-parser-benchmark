package com.performance.json.config;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Configuration parameters for benchmark scenarios.
 * Controls load testing, parser selection, and test duration.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BenchmarkConfig {

    /**
     * Target messages per second for load testing.
     * Common values: 1000, 5000, 10000, 20000
     */
    @Builder.Default
    private int targetTps = 5000;

    /**
     * Number of consumer threads processing messages.
     * Common values: 1, 4, 8, 16
     */
    @Builder.Default
    private int threadCount = 4;

    /**
     * Capacity of the LinkedBlockingQueue.
     * Controls how many messages can queue before backpressure kicks in.
     */
    @Builder.Default
    private int queueCapacity = 10000;

    /**
     * Size of JSON test payloads.
     * Common values: "1KB", "10KB", "36KB", "100KB"
     */
    @Builder.Default
    private String jsonSize = "10KB";

    /**
     * JSON parser implementation to test.
     * Options: DSL-JSON, Jackson-Singleton, Jackson-New, Jsoniter-Typed, Jsoniter-Any, Jackson-JsonNode
     */
    @Builder.Default
    private String parserType = "Jackson-Singleton";

    /**
     * Duration of the benchmark test in seconds.
     */
    @Builder.Default
    private int durationSeconds = 30;

    /**
     * JVM warmup time in seconds before measurement starts.
     */
    @Builder.Default
    private int warmupSeconds = 10;
}
