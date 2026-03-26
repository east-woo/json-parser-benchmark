package com.performance.json.pipeline;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Token bucket rate limiter implementation.
 * Controls the rate of permit acquisition using the token bucket algorithm.
 * Allows for burst capacity up to 2 seconds worth of permits.
 */
public class RateLimiter {
    private final double permitsPerSecond;
    private final AtomicLong nextFreeTicketMicros;
    private final AtomicLong storedPermits;
    private final long maxPermits;
    private static final long MICROSECONDS_PER_SECOND = 1_000_000L;
    
    /**
     * Creates a rate limiter with the specified permits per second.
     * 
     * @param permitsPerSecond the rate of permits to allow
     */
    public RateLimiter(double permitsPerSecond) {
        if (permitsPerSecond <= 0) {
            throw new IllegalArgumentException("Permits per second must be positive");
        }
        this.permitsPerSecond = permitsPerSecond;
        this.nextFreeTicketMicros = new AtomicLong(nowMicros());
        this.maxPermits = Math.max(1, (long) (permitsPerSecond * 2)); // 2 seconds burst
        this.storedPermits = new AtomicLong((long) permitsPerSecond);
    }
    
    /**
     * Acquires a permit, blocking until one is available.
     * 
     * @throws InterruptedException if the thread is interrupted while waiting
     */
    public void acquire() throws InterruptedException {
        long microsToWait = reserveNextTicket();
        if (microsToWait > 0) {
            Thread.sleep(microsToWait / 1000, (int) ((microsToWait % 1000) * 1000));
        }
    }
    
    /**
     * Tries to acquire a permit without waiting.
     * 
     * @return true if permit was acquired, false if would need to wait
     */
    public boolean tryAcquire() {
        long nowMicros = nowMicros();
        long nextFree = nextFreeTicketMicros.get();
        long stored = storedPermits.get();
        
        // Calculate permits acquired since last reservation
        long newPermits = Math.max(0, (nowMicros - nextFree) * (long) permitsPerSecond / MICROSECONDS_PER_SECOND);
        stored = Math.min(maxPermits, stored + newPermits);
        
        if (stored > 0) {
            // Use stored permit
            if (storedPermits.compareAndSet(stored, stored - 1)) {
                nextFreeTicketMicros.set(nowMicros);
                return true;
            }
        }
        return false;
    }
    
    /**
     * Reserves the next available ticket and returns wait time in microseconds.
     * 
     * @return microseconds to wait before the permit is available
     */
    private long reserveNextTicket() {
        long nowMicros = nowMicros();
        long nextFree = nextFreeTicketMicros.get();
        long stored = storedPermits.get();
        
        // Calculate permits acquired since last reservation
        long newPermits = Math.max(0, (nowMicros - nextFree) * (long) permitsPerSecond / MICROSECONDS_PER_SECOND);
        stored = Math.min(maxPermits, stored + newPermits);
        
        if (stored > 0) {
            // Use stored permit
            storedPermits.decrementAndGet();
            nextFreeTicketMicros.set(nowMicros);
            return 0;
        } else {
            // Wait for next permit
            long waitMicros = nextFree - nowMicros;
            nextFreeTicketMicros.addAndGet((long) (MICROSECONDS_PER_SECOND / permitsPerSecond));
            return Math.max(0, waitMicros);
        }
    }
    
    /**
     * Returns current time in microseconds.
     * 
     * @return current time in microseconds
     */
    private long nowMicros() {
        return System.nanoTime() / 1000;
    }
    
    /**
     * Gets the configured permits per second.
     * 
     * @return permits per second
     */
    public double getPermitsPerSecond() {
        return permitsPerSecond;
    }
    
    /**
     * Gets the maximum burst permits (2 seconds worth).
     * 
     * @return maximum permits that can be burst
     */
    public long getMaxPermits() {
        return maxPermits;
    }
}