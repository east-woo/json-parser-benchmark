package com.performance.json.parser;

import com.jsoniter.JsonIterator;
import com.performance.json.model.Order;

/**
 * Jsoniter parser implementation using typed deserialization.
 * Uses JsonIterator.deserialize with Order.class for typed parsing.
 */
public class JsoniterTypedParser implements JsonParser {
    
    @Override
    public Object parse(String json) throws Exception {
        return JsonIterator.deserialize(json, Order.class);
    }
    
    @Override
    public String getName() {
        return "Jsoniter-Typed";
    }
}