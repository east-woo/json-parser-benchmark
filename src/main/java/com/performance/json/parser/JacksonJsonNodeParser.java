package com.performance.json.parser;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

/**
 * Jackson parser implementation using JsonNode (tree model).
 * Parses JSON into a tree structure rather than binding to POJOs.
 */
public class JacksonJsonNodeParser implements JsonParser {
    
    private static final ObjectMapper INSTANCE = new ObjectMapper()
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
    
    @Override
    public Object parse(String json) throws Exception {
        return INSTANCE.readTree(json);
    }
    
    @Override
    public String getName() {
        return "Jackson-JsonNode";
    }
}