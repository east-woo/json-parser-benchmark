#!/bin/bash

# JSON Parser Benchmark Runner Script
# Runs all benchmark scenarios and collects results

echo "=========================================="
echo "JSON Parser Benchmark - Test Runner"
echo "=========================================="
echo ""

# Configuration
DURATION=30
WARMUP=10
QUEUE_SIZE=10000

# Create results directory
mkdir -p results

echo "Building project..."
mvn clean package -DskipTests

if [ $? -ne 0 ]; then
    echo "Build failed!"
    exit 1
fi

echo ""
echo "Starting benchmark scenarios..."
echo ""

# Scenario 1: Thread variation (1, 4, 8, 16 threads) with Jackson-Singleton
echo "=========================================="
echo "Scenario 1: Thread Variation"
echo "=========================================="
for threads in 1 4 8 16; do
    echo "Running with $threads threads..."
    java -jar target/json-parser-benchmark-1.0-SNAPSHOT.jar \
        --parser Jackson-Singleton \
        --threads $threads \
        --tps 5000 \
        --size 10KB \
        --duration $DURATION \
        --warmup $WARMUP \
        --queue $QUEUE_SIZE
done

# Scenario 2: TPS variation (1000, 5000, 10000, 20000) with Jackson-Singleton
echo ""
echo "=========================================="
echo "Scenario 2: TPS Variation"
echo "=========================================="
for tps in 1000 5000 10000 20000; do
    echo "Running with $tps TPS..."
    java -jar target/json-parser-benchmark-1.0-SNAPSHOT.jar \
        --parser Jackson-Singleton \
        --threads 8 \
        --tps $tps \
        --size 10KB \
        --duration $DURATION \
        --warmup $WARMUP \
        --queue $QUEUE_SIZE
done

# Scenario 3: Parser comparison (all 6 parsers)
echo ""
echo "=========================================="
echo "Scenario 3: Parser Comparison"
echo "=========================================="
for parser in DSL-JSON Jackson-Singleton Jackson-New Jsoniter-Typed Jsoniter-Any Jackson-JsonNode; do
    echo "Running with $parser parser..."
    java -jar target/json-parser-benchmark-1.0-SNAPSHOT.jar \
        --parser "$parser" \
        --threads 8 \
        --tps 5000 \
        --size 10KB \
        --duration $DURATION \
        --warmup $WARMUP \
        --queue $QUEUE_SIZE
done

# Scenario 4: JSON size variation (1KB, 10KB, 36KB, 100KB)
echo ""
echo "=========================================="
echo "Scenario 4: JSON Size Variation"
echo "=========================================="
for size in 1KB 10KB 36KB 100KB; do
    echo "Running with $size JSON..."
    java -jar target/json-parser-benchmark-1.0-SNAPSHOT.jar \
        --parser Jackson-Singleton \
        --threads 8 \
        --tps 5000 \
        --size $size \
        --duration $DURATION \
        --warmup $WARMUP \
        --queue $QUEUE_SIZE
done

echo ""
echo "=========================================="
echo "All scenarios completed!"
echo "=========================================="
echo ""
echo "Results saved to:"
ls -lh benchmark_results_*.csv 2>/dev/null || echo "No CSV files found"
echo ""

# Run JMH Benchmark
echo "=========================================="
echo "Running JMH Microbenchmark"
echo "=========================================="
echo "This may take 10-15 minutes..."
echo ""

java -jar target/benchmarks.jar \
    -f 3 \
    -wi 3 \
    -i 5 \
    -p jsonSize=1KB,10KB,36KB,100KB \
    -rf csv \
    -rff jmh_results.csv

echo ""
echo "JMH results saved to: jmh_results.csv"
echo ""
echo "=========================================="
echo "All benchmarks completed!"
echo "=========================================="
