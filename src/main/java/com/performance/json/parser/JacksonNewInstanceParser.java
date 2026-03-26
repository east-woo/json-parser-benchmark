package com.performance.json.parser;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.performance.json.model.Order;

/**
 * Jackson parser implementation creating a new ObjectMapper instance for each parse.
 * Measures the overhead of ObjectMapper instantiation.
 */
public class JacksonNewInstanceParser implements JsonParser {
    
    @Override
    public Object parse(String json) throws Exception {
        ObjectMapper mapper = new ObjectMapper()
                .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        return mapper.readValue(json, Order.class);
    }
    
    @Override
    public String getName() {
        return "Jackson-NewInstance";
    }
}