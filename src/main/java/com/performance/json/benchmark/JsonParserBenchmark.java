package com.performance.json.benchmark;

import com.performance.json.generator.PayloadPool;
import com.performance.json.parser.JsonParser;
import com.performance.json.parser.DslJsonParser;
import com.performance.json.parser.JacksonSingletonParser;
import com.performance.json.parser.JacksonNewInstanceParser;
import com.performance.json.parser.JsoniterTypedParser;
import com.performance.json.parser.JsoniterAnyParser;
import com.performance.json.parser.JacksonJsonNodeParser;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Level;
import org.openjdk.jmh.annotations.Measurement;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.TearDown;
import org.openjdk.jmh.annotations.Warmup;
import org.openjdk.jmh.infra.Blackhole;

import java.util.concurrent.TimeUnit;

/**
 * JMH benchmark for measuring pure JSON parsing performance across different parser implementations.
 * Tests 6 different JSON parsers with 4 different payload sizes.
 * 
 * Parsers tested:
 * - DSL-JSON (typed deserialization)
 * - Jackson-Singleton (reused ObjectMapper)
 * - Jackson-NewInstance (new ObjectMapper per parse)
 * - Jsoniter-Typed (typed deserialization)
 * - Jsoniter-Any (dynamic Any type)
 * - Jackson-JsonNode (tree model)
 * 
 * Payload sizes: 1KB, 10KB, 36KB, 100KB
 */
@State(Scope.Benchmark)
@BenchmarkMode(Mode.AverageTime)
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Fork(value = 3, jvmArgs = {"-Xms2g", "-Xmx2g"})
@Warmup(iterations = 3, time = 1)
@Measurement(iterations = 5, time = 1)
public class JsonParserBenchmark {

    @Param({"1KB", "10KB", "36KB", "100KB"})
    private String jsonSize;

    private PayloadPool payloadPool;
    private String testJson;
    
    // Parser instances
    private JsonParser dslJsonParser;
    private JsonParser jacksonSingletonParser;
    private JsonParser jacksonNewInstanceParser;
    private JsonParser jsoniterTypedParser;
    private JsonParser jsoniterAnyParser;
    private JsonParser jacksonJsonNodeParser;

    @Setup(Level.Trial)
    public void setup() {
        payloadPool = new PayloadPool();
        testJson = payloadPool.getRandomPayload(jsonSize);
        
        dslJsonParser = new DslJsonParser();
        jacksonSingletonParser = new JacksonSingletonParser();
        jacksonNewInstanceParser = new JacksonNewInstanceParser();
        jsoniterTypedParser = new JsoniterTypedParser();
        jsoniterAnyParser = new JsoniterAnyParser();
        jacksonJsonNodeParser = new JacksonJsonNodeParser();
        
        // Initialize parsers
        try {
            dslJsonParser.init();
            jacksonSingletonParser.init();
            jacksonNewInstanceParser.init();
            jsoniterTypedParser.init();
            jsoniterAnyParser.init();
            jacksonJsonNodeParser.init();
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize parsers", e);
        }
    }

    @TearDown(Level.Trial)
    public void tearDown() {
        dslJsonParser.shutdown();
        jacksonSingletonParser.shutdown();
        jacksonNewInstanceParser.shutdown();
        jsoniterTypedParser.shutdown();
        jsoniterAnyParser.shutdown();
        jacksonJsonNodeParser.shutdown();
    }

    @Benchmark
    public void benchmarkDslJson(Blackhole blackhole) throws Exception {
        Object result = dslJsonParser.parse(testJson);
        blackhole.consume(result);
    }

    @Benchmark
    public void benchmarkJacksonSingleton(Blackhole blackhole) throws Exception {
        Object result = jacksonSingletonParser.parse(testJson);
        blackhole.consume(result);
    }

    @Benchmark
    public void benchmarkJacksonNewInstance(Blackhole blackhole) throws Exception {
        Object result = jacksonNewInstanceParser.parse(testJson);
        blackhole.consume(result);
    }

    @Benchmark
    public void benchmarkJsoniterTyped(Blackhole blackhole) throws Exception {
        Object result = jsoniterTypedParser.parse(testJson);
        blackhole.consume(result);
    }

    @Benchmark
    public void benchmarkJsoniterAny(Blackhole blackhole) throws Exception {
        Object result = jsoniterAnyParser.parse(testJson);
        blackhole.consume(result);
    }

    @Benchmark
    public void benchmarkJacksonJsonNode(Blackhole blackhole) throws Exception {
        Object result = jacksonJsonNodeParser.parse(testJson);
        blackhole.consume(result);
    }
}