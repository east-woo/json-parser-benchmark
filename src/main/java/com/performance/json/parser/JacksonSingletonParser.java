package com.performance.json.parser;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.performance.json.model.Order;

/**
 * Jackson parser implementation using a singleton ObjectMapper instance.
 * Reuses the same ObjectMapper for all parse operations for better performance.
 */
public class JacksonSingletonParser implements JsonParser {
    
    private static final ObjectMapper INSTANCE = new ObjectMapper()
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
    
    @Override
    public Object parse(String json) throws Exception {
        return INSTANCE.readValue(json, Order.class);
    }
    
    @Override
    public String getName() {
        return "Jackson-Singleton";
    }
}