package com.performance.json.pipeline;

import com.performance.json.metrics.MetricsCollector;
import com.performance.json.parser.JsonParser;

import java.util.concurrent.BlockingQueue;

/**
 * Factory for creating ConsumerWorker instances.
 * Encapsulates shared dependencies (parser and metrics collector)
 * to simplify worker creation.
 */
public class ConsumerWorkerFactory {
    private final JsonParser parser;
    private final MetricsCollector metricsCollector;

    /**
     * Creates a factory with the specified parser and metrics collector.
     *
     * @param parser          the JSON parser to use for all workers
     * @param metricsCollector the metrics collector for all workers
     */
    public ConsumerWorkerFactory(JsonParser parser, MetricsCollector metricsCollector) {
        if (parser == null) {
            throw new IllegalArgumentException("Parser cannot be null");
        }
        if (metricsCollector == null) {
            throw new IllegalArgumentException("MetricsCollector cannot be null");
        }
        
        this.parser = parser;
        this.metricsCollector = metricsCollector;
    }

    /**
     * Creates a new ConsumerWorker instance for the given queue.
     *
     * @param queue the blocking queue the worker will consume from
     * @return a new ConsumerWorker instance
     */
    public ConsumerWorker createWorker(BlockingQueue<com.performance.json.model.Message> queue) {
        if (queue == null) {
            throw new IllegalArgumentException("Queue cannot be null");
        }
        return new ConsumerWorker(queue, parser, metricsCollector);
    }

    /**
     * Gets the parser used by this factory.
     *
     * @return the JSON parser
     */
    public JsonParser getParser() {
        return parser;
    }

    /**
     * Gets the metrics collector used by this factory.
     *
     * @return the metrics collector
     */
    public MetricsCollector getMetricsCollector() {
        return metricsCollector;
    }
}