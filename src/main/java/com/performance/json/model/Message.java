package com.performance.json.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Wrapper class for queue messages with timing information.
 * Tracks when a message enters the queue to measure queue waiting time (backpressure).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Message {

    /**
     * JSON content of the message.
     */
    private String payload;

    /**
     * When the message entered the queue.
     */
    private Instant enqueueTime;

    /**
     * nanoTime when message was enqueued for precise latency measurement.
     */
    private long enqueueNanoTime;

    /**
     * Unique identifier for the message.
     */
    private String messageId;

    /**
     * Calculates the queue waiting time in microseconds.
     * Uses nanoTime for precise measurement of backpressure.
     *
     * @return time spent in queue in microseconds
     */
    public long getQueueWaitTimeMicros() {
        return (System.nanoTime() - enqueueNanoTime) / 1000;
    }
}
