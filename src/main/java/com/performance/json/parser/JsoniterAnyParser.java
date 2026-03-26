package com.performance.json.parser;

import com.jsoniter.JsonIterator;
import com.jsoniter.any.Any;

/**
 * Jsoniter parser implementation using dynamic Any type.
 * Uses JsonIterator.deserialize for dynamic parsing without type binding.
 */
public class JsoniterAnyParser implements JsonParser {
    
    @Override
    public Object parse(String json) throws Exception {
        return JsonIterator.deserialize(json);
    }
    
    @Override
    public String getName() {
        return "Jsoniter-Any";
    }
}