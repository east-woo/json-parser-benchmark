package com.performance.json.generator;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * Pre-generates and caches JSON payloads for benchmark testing.
 * Provides fast access to pre-generated payloads of various sizes.
 */
public class PayloadPool {
    private final JsonMessageGenerator generator;
    private final Map<String, List<String>> payloadCache;
    private final int samplesPerSize;
    private final Random random;
    
    /**
     * Default constructor with 100 samples per size.
     */
    public PayloadPool() {
        this(new JsonMessageGenerator(), 100);
    }
    
    /**
     * Constructor with custom generator and sample count.
     * 
     * @param generator the JSON message generator
     * @param samplesPerSize number of samples to generate per size category
     */
    public PayloadPool(JsonMessageGenerator generator, int samplesPerSize) {
        this.generator = generator;
        this.samplesPerSize = samplesPerSize;
        this.payloadCache = new HashMap<>();
        this.random = new Random(54321); // Fixed seed for reproducible selection
        initializeCache();
    }
    
    /**
     * Pre-generates JSON payloads for each size category.
     */
    private void initializeCache() {
        payloadCache.put("1KB", generateSamples(1024));
        payloadCache.put("10KB", generateSamples(10 * 1024));
        payloadCache.put("36KB", generateSamples(36 * 1024));
        payloadCache.put("100KB", generateSamples(100 * 1024));
    }
    
    /**
     * Generates sample payloads for a specific target size.
     * 
     * @param targetSize the target size in bytes
     * @return list of generated JSON strings
     */
    private List<String> generateSamples(int targetSize) {
        List<String> samples = new ArrayList<>();
        for (int i = 0; i < samplesPerSize; i++) {
            samples.add(generator.generateJson(targetSize));
        }
        return samples;
    }
    
    /**
     * Gets a random payload for the specified size category.
     * 
     * @param size the size category ("1KB", "10KB", "36KB", "100KB")
     * @return a random JSON payload from the cached samples
     * @throws IllegalArgumentException if the size category is unknown
     */
    public String getRandomPayload(String size) {
        List<String> samples = payloadCache.get(size);
        if (samples == null || samples.isEmpty()) {
            throw new IllegalArgumentException("Unknown size: " + size);
        }
        return samples.get(random.nextInt(samples.size()));
    }
    
    /**
     * Gets all samples for a specific size category.
     * 
     * @param size the size category
     * @return list of all cached samples for the size
     */
    public List<String> getAllSamples(String size) {
        List<String> samples = payloadCache.get(size);
        if (samples == null) {
            throw new IllegalArgumentException("Unknown size: " + size);
        }
        return new ArrayList<>(samples);
    }
    
    /**
     * Gets the actual byte sizes of cached payloads.
     * Returns the size of the first sample for each category.
     * 
     * @return map of size category to actual byte size
     */
    public Map<String, Integer> getPayloadSizes() {
        Map<String, Integer> sizes = new HashMap<>();
        payloadCache.forEach((key, list) -> {
            if (!list.isEmpty()) {
                sizes.put(key, list.get(0).getBytes(StandardCharsets.UTF_8).length);
            }
        });
        return sizes;
    }
    
    /**
     * Gets the number of samples per size category.
     * 
     * @return samples per size
     */
    public int getSamplesPerSize() {
        return samplesPerSize;
    }
    
    /**
     * Gets all available size categories.
     * 
     * @return set of size category names
     */
    public java.util.Set<String> getAvailableSizes() {
        return payloadCache.keySet();
    }
    
    /**
     * Regenerates the payload cache.
     * Useful for testing or when fresh data is needed.
     */
    public void refreshCache() {
        payloadCache.clear();
        initializeCache();
    }
    
    /**
     * Gets the total number of cached payloads.
     * 
     * @return total count of cached payloads across all sizes
     */
    public int getTotalCachedPayloads() {
        return payloadCache.values().stream()
            .mapToInt(List::size)
            .sum();
    }
}