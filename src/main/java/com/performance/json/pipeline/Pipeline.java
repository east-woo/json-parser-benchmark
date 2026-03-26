package com.performance.json.pipeline;

import com.performance.json.config.BenchmarkConfig;
import com.performance.json.generator.PayloadPool;
import com.performance.json.metrics.MetricsCollector;
import com.performance.json.model.Message;
import com.performance.json.parser.JsonParser;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/**
 * Orchestrates the producer-consumer pipeline for benchmark testing.
 * Manages a single producer thread and multiple consumer worker threads.
 */
public class Pipeline {
    private final BlockingQueue<Message> queue;
    private final Producer producer;
    private final ExecutorService consumerExecutor;
    private final List<ConsumerWorker> workers;
    private final MetricsCollector metricsCollector;
    private final int threadCount;

    /**
     * Creates a pipeline with the specified configuration and parser.
     *
     * @param config the benchmark configuration
     * @param parser the JSON parser to use for processing
     */
    public Pipeline(BenchmarkConfig config, JsonParser parser) {
        if (config == null) {
            throw new IllegalArgumentException("Config cannot be null");
        }
        if (parser == null) {
            throw new IllegalArgumentException("Parser cannot be null");
        }
        
        this.queue = new LinkedBlockingQueue<>(config.getQueueCapacity());
        this.threadCount = config.getThreadCount();
        this.metricsCollector = new MetricsCollector(queue);

        PayloadPool payloadPool = new PayloadPool();
        this.producer = new Producer(queue, payloadPool, config.getTargetTps(), config.getJsonSize());

        ConsumerWorkerFactory factory = new ConsumerWorkerFactory(parser, metricsCollector);
        this.workers = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            workers.add(factory.createWorker(queue));
        }

        this.consumerExecutor = Executors.newFixedThreadPool(threadCount);
    }

    /**
     * Starts the pipeline by launching consumer threads first,
     * then starting the producer thread.
     */
    public void start() {
        // Start consumers first
        for (ConsumerWorker worker : workers) {
            consumerExecutor.submit(worker);
        }

        // Start producer
        Thread producerThread = new Thread(producer);
        producerThread.setName("Producer");
        producerThread.start();
    }

    /**
     * Stops the pipeline by shutting down the producer and all consumers.
     */
    public void stop() {
        producer.shutdown();
        for (ConsumerWorker worker : workers) {
            worker.shutdown();
        }
    }

    /**
     * Waits for the pipeline to terminate.
     *
     * @param timeout the maximum time to wait
     * @param unit    the time unit of the timeout argument
     * @return true if termination completed within the timeout
     * @throws InterruptedException if interrupted while waiting
     */
    public boolean awaitTermination(long timeout, TimeUnit unit) throws InterruptedException {
        consumerExecutor.shutdown();
        return consumerExecutor.awaitTermination(timeout, unit);
    }

    /**
     * Gets the metrics collector for this pipeline.
     *
     * @return the metrics collector
     */
    public MetricsCollector getMetricsCollector() {
        return metricsCollector;
    }

    /**
     * Gets the total number of messages processed by all workers.
     *
     * @return total processed count across all workers
     */
    public long getTotalProcessedCount() {
        return workers.stream().mapToLong(ConsumerWorker::getProcessedCount).sum();
    }

    /**
     * Gets the total number of messages produced.
     *
     * @return total produced count
     */
    public long getProducerCount() {
        return producer.getMessageCount();
    }

    /**
     * Gets the producer instance.
     *
     * @return the producer
     */
    public Producer getProducer() {
        return producer;
    }

    /**
     * Gets the list of consumer workers.
     *
     * @return unmodifiable list of workers
     */
    public List<ConsumerWorker> getWorkers() {
        return new ArrayList<>(workers);
    }

    /**
     * Gets the queue used by this pipeline.
     *
     * @return the blocking queue
     */
    public BlockingQueue<Message> getQueue() {
        return queue;
    }

    /**
     * Gets the number of consumer threads.
     *
     * @return thread count
     */
    public int getThreadCount() {
        return threadCount;
    }
}