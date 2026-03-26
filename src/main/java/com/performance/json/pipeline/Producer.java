package com.performance.json.pipeline;

import com.performance.json.generator.PayloadPool;
import com.performance.json.model.Message;

import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Message producer that generates JSON messages at a controlled rate.
 * Uses a token bucket rate limiter to control throughput (TPS).
 * Messages are placed in a BlockingQueue for consumers to process.
 */
public class Producer implements Runnable {
    private final BlockingQueue<Message> queue;
    private final PayloadPool payloadPool;
    private final RateLimiter rateLimiter;
    private final String jsonSize;
    private final AtomicLong messageCounter;
    private volatile boolean running = true;
    
    /**
     * Creates a producer with the specified parameters.
     * 
     * @param queue the blocking queue to place messages in
     * @param payloadPool the pool of pre-generated JSON payloads
     * @param targetTps the target transactions per second
     * @param jsonSize the size category of JSON payloads ("1KB", "10KB", "36KB", "100KB")
     */
    public Producer(BlockingQueue<Message> queue, PayloadPool payloadPool, 
                    double targetTps, String jsonSize) {
        if (queue == null) {
            throw new IllegalArgumentException("Queue cannot be null");
        }
        if (payloadPool == null) {
            throw new IllegalArgumentException("PayloadPool cannot be null");
        }
        if (targetTps <= 0) {
            throw new IllegalArgumentException("Target TPS must be positive");
        }
        if (jsonSize == null || jsonSize.isEmpty()) {
            throw new IllegalArgumentException("JSON size cannot be null or empty");
        }
        
        this.queue = queue;
        this.payloadPool = payloadPool;
        this.rateLimiter = new RateLimiter(targetTps);
        this.jsonSize = jsonSize;
        this.messageCounter = new AtomicLong(0);
    }
    
    /**
     * Main producer loop. Generates messages at the controlled rate
     * and places them in the queue.
     */
    @Override
    public void run() {
        while (running && !Thread.currentThread().isInterrupted()) {
            try {
                rateLimiter.acquire();
                
                String payload = payloadPool.getRandomPayload(jsonSize);
                Message message = Message.builder()
                    .messageId(UUID.randomUUID().toString())
                    .payload(payload)
                    .enqueueTime(Instant.now())
                    .enqueueNanoTime(System.nanoTime())
                    .build();
                
                if (!queue.offer(message, 1, TimeUnit.SECONDS)) {
                    // Queue full - drop message or handle backpressure
                    System.err.println("Queue full, message dropped");
                } else {
                    messageCounter.incrementAndGet();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
    
    /**
     * Signals the producer to stop generating messages.
     * The producer will finish its current iteration and then exit.
     */
    public void shutdown() {
        running = false;
    }
    
    /**
     * Gets the total number of messages successfully produced.
     * 
     * @return count of messages produced
     */
    public long getMessageCount() {
        return messageCounter.get();
    }
    
    /**
     * Gets the configured rate limiter.
     * 
     * @return the rate limiter instance
     */
    public RateLimiter getRateLimiter() {
        return rateLimiter;
    }
    
    /**
     * Checks if the producer is still running.
     * 
     * @return true if running, false if shutdown was called
     */
    public boolean isRunning() {
        return running;
    }
}