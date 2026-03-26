package com.performance.json.pipeline;

import com.performance.json.config.BenchmarkConfig;
import com.performance.json.parser.JsonParser;

/**
 * Builder pattern for creating Pipeline instances.
 * Provides a fluent API for configuring and constructing pipelines.
 */
public class PipelineBuilder {
    private BenchmarkConfig config;
    private JsonParser parser;

    /**
     * Sets the benchmark configuration for the pipeline.
     *
     * @param config the benchmark configuration
     * @return this builder instance
     */
    public PipelineBuilder withConfig(BenchmarkConfig config) {
        this.config = config;
        return this;
    }

    /**
     * Sets the JSON parser for the pipeline.
     *
     * @param parser the JSON parser implementation
     * @return this builder instance
     */
    public PipelineBuilder withParser(JsonParser parser) {
        this.parser = parser;
        return this;
    }

    /**
     * Builds and returns a new Pipeline instance.
     *
     * @return a new Pipeline configured with the specified settings
     * @throws IllegalStateException if config or parser is not set
     */
    public Pipeline build() {
        if (config == null) {
            throw new IllegalStateException("Config must be set");
        }
        if (parser == null) {
            throw new IllegalStateException("Parser must be set");
        }
        return new Pipeline(config, parser);
    }

    /**
     * Creates a new PipelineBuilder instance.
     *
     * @return a new PipelineBuilder
     */
    public static PipelineBuilder builder() {
        return new PipelineBuilder();
    }
}