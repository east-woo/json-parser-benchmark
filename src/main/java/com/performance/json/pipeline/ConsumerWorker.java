package com.performance.json.pipeline;

import com.performance.json.metrics.MetricsCollector;
import com.performance.json.model.Message;
import com.performance.json.parser.JsonParser;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Consumer worker that processes messages from a blocking queue.
 * Each worker runs in its own thread and parses JSON messages,
 * performs dummy processing, and records metrics.
 */
public class ConsumerWorker implements Runnable {
    private final BlockingQueue<Message> queue;
    private final JsonParser parser;
    private final MetricsCollector metricsCollector;
    private volatile boolean running = true;
    private final AtomicLong processedCount = new AtomicLong(0);

    /**
     * Creates a new consumer worker.
     *
     * @param queue           the blocking queue to consume messages from
     * @param parser          the JSON parser to use for processing
     * @param metricsCollector the metrics collector for recording performance data
     */
    public ConsumerWorker(BlockingQueue<Message> queue, JsonParser parser,
                          MetricsCollector metricsCollector) {
        if (queue == null) {
            throw new IllegalArgumentException("Queue cannot be null");
        }
        if (parser == null) {
            throw new IllegalArgumentException("Parser cannot be null");
        }
        if (metricsCollector == null) {
            throw new IllegalArgumentException("MetricsCollector cannot be null");
        }
        
        this.queue = queue;
        this.parser = parser;
        this.metricsCollector = metricsCollector;
    }

    /**
     * Main processing loop. Continuously polls messages from the queue
     * and processes them until shutdown is called.
     */
    @Override
    public void run() {
        while (running && !Thread.currentThread().isInterrupted()) {
            try {
                Message message = queue.poll(100, TimeUnit.MILLISECONDS);
                if (message != null) {
                    processMessage(message);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

    /**
     * Processes a single message by parsing its JSON payload,
     * performing dummy processing, and recording metrics.
     *
     * @param message the message to process
     */
    private void processMessage(Message message) {
        long startNanos = System.nanoTime();
        try {
            // Parse JSON
            Object result = parser.parse(message.getPayload());

            // Dummy processing - access some fields to simulate real workload
            if (result != null) {
                dummyProcessing(result);
            }

            processedCount.incrementAndGet();

        } catch (Exception e) {
            System.err.println("Error processing message: " + e.getMessage());
        } finally {
            long processingTimeNanos = System.nanoTime() - startNanos;
            metricsCollector.recordProcessingTime(processingTimeNanos);
        }
    }

    /**
     * Simulates CPU work by computing hash codes.
     * This prevents JIT optimization from eliminating the parsing work.
     *
     * @param result the parsed result to process
     */
    private void dummyProcessing(Object result) {
        // Simulate some CPU work - hash code calculation
        int hash = result.hashCode();
        // Prevent optimization
        if (hash == Integer.MIN_VALUE) {
            System.out.println("Rare case");
        }
    }

    /**
     * Signals the worker to stop processing messages.
     * The worker will finish its current iteration and then exit.
     */
    public void shutdown() {
        running = false;
    }

    /**
     * Gets the total number of messages processed by this worker.
     *
     * @return count of processed messages
     */
    public long getProcessedCount() {
        return processedCount.get();
    }

    /**
     * Checks if the worker is still running.
     *
     * @return true if running, false if shutdown was called
     */
    public boolean isRunning() {
        return running;
    }
}