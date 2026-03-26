package com.performance.json.parser;

import com.dslplatform.json.DslJson;
import com.performance.json.model.Order;

import java.io.ByteArrayInputStream;

/**
 * DSL-JSON parser implementation using typed deserialization.
 * Uses DslJson with Order.class for high-performance JSON parsing.
 */
public class DslJsonParser implements JsonParser {
    
    private final DslJson<Object> dslJson;
    
    public DslJsonParser() {
        this.dslJson = new DslJson<>();
    }
    
    @Override
    public Object parse(String json) throws Exception {
        ByteArrayInputStream inputStream = new ByteArrayInputStream(json.getBytes());
        return dslJson.deserialize(Order.class, inputStream);
    }
    
    @Override
    public String getName() {
        return "DSL-JSON";
    }
}