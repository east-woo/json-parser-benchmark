package com.performance.json;

import com.performance.json.config.BenchmarkConfig;
import com.performance.json.metrics.BenchmarkResult;
import com.performance.json.parser.DslJsonParser;
import com.performance.json.parser.JacksonJsonNodeParser;
import com.performance.json.parser.JacksonNewInstanceParser;
import com.performance.json.parser.JacksonSingletonParser;
import com.performance.json.parser.JsonParser;
import com.performance.json.parser.JsoniterAnyParser;
import com.performance.json.parser.JsoniterTypedParser;
import com.performance.json.pipeline.Pipeline;
import com.performance.json.pipeline.PipelineBuilder;
import com.performance.json.reporter.ConsoleReporter;
import com.performance.json.reporter.CsvReporter;

import java.util.concurrent.TimeUnit;

/**
 * Main entry point for the JSON parser benchmark application.
 * Parses command-line arguments, runs warmup and benchmark phases,
 * and reports results to CSV and console.
 */
public class Main {
    
    public static void main(String[] args) {
        // Parse command line arguments
        BenchmarkConfig config = parseArgs(args);
        
        // Create parser based on config
        JsonParser parser = createParser(config.getParserType());
        
        System.out.println("Starting benchmark...");
        System.out.printf("Parser: %s, Threads: %d, TPS: %d, JSON Size: %s, Duration: %ds%n",
            config.getParserType(), config.getThreadCount(), config.getTargetTps(),
            config.getJsonSize(), config.getDurationSeconds());
        
        // Warmup
        if (config.getWarmupSeconds() > 0) {
            System.out.println("Warming up...");
            runBenchmark(config, parser, config.getWarmupSeconds(), false);
        }
        
        // Actual benchmark
        System.out.println("Running benchmark...");
        BenchmarkResult result = runBenchmark(config, parser, config.getDurationSeconds(), true);
        
        // Report results
        CsvReporter csvReporter = new CsvReporter();
        csvReporter.writeResult(result, config);
        
        ConsoleReporter consoleReporter = new ConsoleReporter();
        consoleReporter.printFinalResults(result);
        
        System.out.println("Results saved to: " + csvReporter.getFilename());
    }
    
    /**
     * Parses command-line arguments into a BenchmarkConfig.
     *
     * @param args the command-line arguments
     * @return the parsed configuration
     */
    private static BenchmarkConfig parseArgs(String[] args) {
        BenchmarkConfig.BenchmarkConfigBuilder builder = BenchmarkConfig.builder();
        
        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--parser":
                    builder.parserType(args[++i]);
                    break;
                case "--threads":
                    builder.threadCount(Integer.parseInt(args[++i]));
                    break;
                case "--tps":
                    builder.targetTps(Integer.parseInt(args[++i]));
                    break;
                case "--size":
                    builder.jsonSize(args[++i]);
                    break;
                case "--duration":
                    builder.durationSeconds(Integer.parseInt(args[++i]));
                    break;
                case "--warmup":
                    builder.warmupSeconds(Integer.parseInt(args[++i]));
                    break;
                case "--queue":
                    builder.queueCapacity(Integer.parseInt(args[++i]));
                    break;
                default:
                    System.err.println("Unknown argument: " + args[i]);
                    printUsage();
                    System.exit(1);
            }
        }
        
        return builder.build();
    }
    
    /**
     * Prints usage information.
     */
    private static void printUsage() {
        System.out.println("Usage: java -jar json-benchmark.jar [options]");
        System.out.println("Options:");
        System.out.println("  --parser <type>      Parser type (default: Jackson-Singleton)");
        System.out.println("                        Options: DSL-JSON, Jackson-Singleton, Jackson-New,");
        System.out.println("                                 Jsoniter-Typed, Jsoniter-Any, Jackson-JsonNode");
        System.out.println("  --threads <count>    Number of consumer threads (default: 4)");
        System.out.println("  --tps <rate>         Target messages per second (default: 5000)");
        System.out.println("  --size <size>        JSON payload size (default: 10KB)");
        System.out.println("  --duration <seconds>  Benchmark duration (default: 30)");
        System.out.println("  --warmup <seconds>   Warmup duration (default: 10)");
        System.out.println("  --queue <capacity>   Queue capacity (default: 10000)");
    }
    
    /**
     * Creates a JSON parser based on the specified type.
     *
     * @param parserType the parser type name
     * @return the JSON parser instance
     * @throws IllegalArgumentException if parser type is unknown
     */
    private static JsonParser createParser(String parserType) {
        switch (parserType) {
            case "DSL-JSON":
                return new DslJsonParser();
            case "Jackson-Singleton":
                return new JacksonSingletonParser();
            case "Jackson-New":
                return new JacksonNewInstanceParser();
            case "Jsoniter-Typed":
                return new JsoniterTypedParser();
            case "Jsoniter-Any":
                return new JsoniterAnyParser();
            case "Jackson-JsonNode":
                return new JacksonJsonNodeParser();
            default:
                throw new IllegalArgumentException("Unknown parser: " + parserType);
        }
    }
    
    /**
     * Runs a benchmark with the given configuration.
     *
     * @param config          the benchmark configuration
     * @param parser          the JSON parser to use
     * @param durationSeconds the duration in seconds
     * @param recordMetrics   whether to record and report metrics
     * @return the benchmark result
     */
    private static BenchmarkResult runBenchmark(BenchmarkConfig config, JsonParser parser, 
                                                 int durationSeconds, boolean recordMetrics) {
        Pipeline pipeline = PipelineBuilder.builder()
            .withConfig(config)
            .withParser(parser)
            .build();
        
        ConsoleReporter consoleReporter = null;
        if (recordMetrics) {
            consoleReporter = new ConsoleReporter();
            consoleReporter.start(pipeline, 5); // Print progress every 5 seconds
        }
        
        pipeline.start();
        
        try {
            Thread.sleep(durationSeconds * 1000L);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        pipeline.stop();
        
        if (consoleReporter != null) {
            consoleReporter.stop();
        }
        
        try {
            pipeline.awaitTermination(10, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        return pipeline.getMetricsCollector().getResults();
    }
}