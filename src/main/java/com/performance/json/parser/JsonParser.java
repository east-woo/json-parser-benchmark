package com.performance.json.parser;

/**
 * Interface for JSON parser implementations used in performance benchmarks.
 * Each implementation wraps a different JSON parsing library with specific strategies.
 */
public interface JsonParser {
    
    /**
     * Parse a JSON string into an object.
     * 
     * @param json the JSON string to parse
     * @return the parsed object (type varies by implementation)
     * @throws Exception if parsing fails
     */
    Object parse(String json) throws Exception;
    
    /**
     * Get the name of this parser for identification in benchmarks.
     * 
     * @return the parser name
     */
    String getName();
    
    /**
     * Initialize the parser (e.g., warm up caches, register modules).
     * Default implementation does nothing.
     * 
     * @throws Exception if initialization fails
     */
    default void init() throws Exception {}
    
    /**
     * Shutdown the parser and release resources.
     * Default implementation does nothing.
     */
    default void shutdown() {}
}