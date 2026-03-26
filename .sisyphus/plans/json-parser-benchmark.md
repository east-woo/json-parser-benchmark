# JSON 파싱 성능 테스트 시스템 구현 계획

## TL;DR
> **목표**: 실제 운영 환경을 모방한 Producer-Consumer 구조에서 6가지 JSON 파서(DSL-JSON, Jackson, jsoniter)의 성능을 측정하고, 지연시간/처리량/메모리/GC/Queue 적체 지표를 분석하는 테스트 시스템 구현
> 
> **Deliverables**:
> - Maven 프로젝트 (pom.xml)
> - 6가지 JSON 파싱 전략 구현 (Strategy Pattern)
> - **JMH 마이크로 벤치마크** (개별 파서 성능 측정)
> - Producer-Consumer 파이프라인 (LinkedBlockingQueue, 실제 운영 시뮬레이션)
> - 메트릭스 수집 시스템 (Latency P99, Throughput, GC, Memory, Queue)
> - 설정 기반 테스트 시나리오 실행기
> - CSV 결과 출력 (Pipeline + JMH) 및 분석 보고서
> 
> **예상 규모**: 대형 프로젝트 (20+ 파일, 복잡한 의존성)
> **실행 전략**: 4 Waves 병렬 실행

---

## Context

### 사용자 요청사항
실제 운영 환경과 유사한 구조에서 JSON 파싱 성능이 시스템 전체에 미치는 영향을 검증하는 테스트 시스템 구현

**핵심 검증 대상**:
- 전체 처리 지연 (Latency: avg, p50, p95, p99)
- 처리량 (Throughput)
- 메모리 사용량 및 객체 생성량
- GC 발생 및 수행 시간
- Queue 적체 (Backpressure)

**시스템 구조**: Producer → LinkedBlockingQueue → Consumer Workers → JSON 파싱 → 더미 처리

**테스트 변수**:
- TPS: 1K / 5K / 10K / 20K
- JSON 크기: 1KB / 10KB / 36KB / 100KB
- Consumer 스레드: 1 / 4 / 8 / 16
- 파서: DSL-JSON, Jackson Singleton, Jackson New Instance, jsoniter Typed, jsoniter Any, Jackson JsonNode

### 기술 스택
- Java 17+
- Maven
- Jackson 2.16.1
- DSL-JSON 1.10.0
- jsoniter 0.9.23
- HdrHistogram (Latency 측정)
- Lombok
- **JMH (Java Microbenchmark Harness) 1.37** - 마이크로 벤치마크용

---

## Work Objectives

### Core Objective
Producer-Consumer 파이프라인 기반의 JSON 파싱 성능 벤치마크 시스템을 구현하고, 다양한 조건(TPS, 스레드 수, JSON 크기, 파서 종류)에서 성능 지표를 측정하여 CSV로 출력

### Concrete Deliverables
1. **Maven 프로젝트 구조** (pom.xml)
2. **도메인 모델** (Order, Message 등)
3. **JSON 파서 인터페이스 및 6가지 구현체**
4. **Producer** (TPS 제어 가능)
5. **Consumer Worker** (스레드풀 기반)
6. **메트릭스 수집기** (Latency, Throughput, GC, Memory, Queue)
7. **JSON 생성기** (크기 조절 가능)
8. **메인 실행기** (설정 기반 시나리오 실행)
9. **CSV 결과 출력기**
10. **JMH 마이크로 벤치마크** (6가지 파서 개별 성능 측정)
11. **실제 테스트 실행 및 결과 분석 보고서 (Markdown)**

### Definition of Done
- [ ] `mvn clean package` 성공
- [ ] `java -jar target/json-parser-benchmark-1.0-SNAPSHOT.jar` 실행 가능
- [ ] 30초 이상 지속 테스트 완료
- [ ] CSV 결과 파일 생성 확인
- [ ] 모든 6가지 파서 전략 정상 동작
- [ ] **JMH 벤치마크 실행 및 결과 수집**
- [ ] **JMH 결과 vs Pipeline 결과 비교 분석**

### Must Have
- LinkedBlockingQueue 기반 Producer-Consumer 구조
- 6가지 JSON 파싱 전략 (Strategy Pattern)
- HdrHistogram 기반 Latency 측정 (p50, p95, p99)
- GC 모니터링 (GC MXBean)
- 메모리 모니터링 (Runtime)
- Queue 사이즈 모니터링
- 설정 기반 테스트 시나리오
- CSV 결과 출력
- **JMH 마이크로 벤치마크** (개별 파서 성능 측정, Pipeline 결과와 비교 분석)

### Must NOT Have
- 실제 DB 연결
- 네트워크 I/O
- 복잡한 비즈니스 로직
- GUI

---

## Verification Strategy

### Test Decision
- **Infrastructure exists**: NO (새 프로젝트)
- **Automated tests**: NO (수동 실행 및 결과 검증)
- **Agent-Executed QA**: 필수 - 모든 작업 완료 후 실제 실행 및 결과 검증

### QA Policy
모든 Task는 Agent-Executed QA Scenario 포함 필수

---

## Execution Strategy

### Parallel Execution Waves

```
Wave 1 (프로젝트 기초):
├── Task 1: Maven 프로젝트 생성 (pom.xml)
├── Task 2: 도메인 모델 클래스 생성 (Order, Message)
└── Task 3: 설정 클래스 생성 (BenchmarkConfig)

Wave 2 (핵심 컴포넌트):
├── Task 4: JSON 파서 인터페이스 및 6가지 구현체
├── Task 5: 메트릭스 수집 시스템
└── Task 6: JSON 메시지 생성기

Wave 3 (파이프라인):
├── Task 7: Producer 구현
├── Task 8: Consumer Worker 구현
└── Task 9: 파이프라인 코디네이터

Wave 4 (실행 및 결과):
├── Task 10: 메인 실행기 및 CSV 출력
├── Task 11: 실제 테스트 실행
└── Task 12: 결과 분석 및 Markdown 보고서 작성
```

---

## TODOs

### Wave 1: 프로젝트 기초

- [ ] 1. Maven 프로젝트 생성 (pom.xml)

  **What to do**:
  - `pom.xml` 파일 생성
  - 의존성 추가: Jackson, DSL-JSON, jsoniter, HdrHistogram, Lombok, SLF4J
  - Java 17 설정
  - Maven Shade Plugin 설정 (실행 가능한 JAR)

  **Must NOT do**:
  - 불필요한 의존성 추가
  - 로컬 저장소 의존성

  **Recommended Agent Profile**:
  - **Category**: `quick`
  - **Skills**: []
  - **Rationale**: 단순 설정 파일 작성

  **Parallelization**:
  - **Can Run In Parallel**: YES
  - **Parallel Group**: Wave 1
  - **Blocks**: Task 2, Task 3
  - **Blocked By**: None

  **Acceptance Criteria**:
  - [ ] `mvn clean compile` 성공
  - [ ] `target/classes` 디렉토리 생성됨

  **QA Scenarios**:
  ```
  Scenario: Maven 프로젝트 빌드 검증
    Tool: Bash
    Preconditions: pom.xml 파일 존재
    Steps:
      1. mvn clean compile 실행
    Expected Result: BUILD SUCCESS 메시지 출력
    Evidence: .sisyphus/evidence/task-1-maven-build.log
  ```

  **Commit**: YES
  - Message: `chore: Initialize Maven project with dependencies`

---

- [ ] 2. 도메인 모델 클래스 생성

  **What to do**:
  - `Order.java`: 주문 정보 모델 (중첩 객체, 배열 포함)
    - Order, Customer, OrderItem, ShippingAddress, PaymentInfo 클래스
    - Lombok @Data, @Builder 사용
  - `Message.java`: Queue 메시지 Wrapper
    - payload, enqueueTime, messageId 필드
    - Queue 대기 시간 계산 메서드

  **Must NOT do**:
  - getter/setter 수동 작성 (Lombok 사용)
  - 비즈니스 로직 추가

  **Recommended Agent Profile**:
  - **Category**: `quick`
  - **Skills**: []

  **Parallelization**:
  - **Can Run In Parallel**: YES (Wave 1)
  - **Blocked By**: Task 1

  **Acceptance Criteria**:
  - [ ] `Order.java` 컴파일 성공
  - [ ] `Message.java` 컴파일 성공
  - [ ] Lombok 어노테이션 정상 동작

  **QA Scenarios**:
  ```
  Scenario: 도메인 모델 컴파일 검증
    Tool: Bash
    Steps:
      1. mvn clean compile
      2. javap -p target/classes/com/performance/json/model/Order.class | grep -E "(get|set)"
    Expected Result: Lombok이 생성한 getter/setter 메서드 존재
    Evidence: .sisyphus/evidence/task-2-model-compile.log
  ```

  **Commit**: YES
  - Message: `feat: Add domain models (Order, Message)`

---

- [ ] 3. 설정 클래스 생성

  **What to do**:
  - `BenchmarkConfig.java`: 벤치마크 설정 클래스
    - targetTps (int): 목표 TPS
    - threadCount (int): Consumer 스레드 수
    - queueCapacity (int): Queue 크기
    - jsonSize (String): "1KB", "10KB", "36KB", "100KB"
    - parserType (String): 파서 전략명
    - durationSeconds (int): 테스트 지속 시간
    - warmupSeconds (int): 웜업 시간

  **Must NOT do**:
  - 복잡한 설정 파일 파싱

  **Recommended Agent Profile**:
  - **Category**: `quick`

  **Parallelization**:
  - **Can Run In Parallel**: YES (Wave 1)
  - **Blocked By**: Task 1

  **Acceptance Criteria**:
  - [ ] 모든 설정 필드 정의
  - [ ] Builder 패턴 또는 생성자 제공

  **Commit**: YES
  - Message: `feat: Add benchmark configuration class`

---

### Wave 2: 핵심 컴포넌트

- [ ] 4. JSON 파서 인터페이스 및 6가지 구현체

  **What to do**:
  - `JsonParser.java`: 인터페이스 정의
    - `Object parse(String json)` 메서드
    - `String getName()` 메서드
  
  - 구현체 생성:
    - `DslJsonParser.java`: DSL-JSON 타입 바인딩
    - `JacksonSingletonParser.java`: Jackson ObjectMapper (Singleton)
    - `JacksonNewInstanceParser.java`: Jackson ObjectMapper (매 호출 new)
    - `JsoniterTypedParser.java`: jsoniter 타입 바인딩
    - `JsoniterAnyParser.java`: jsoniter Any 동적 파싱
    - `JacksonJsonNodeParser.java`: Jackson JsonNode 트리 모델

  **Must NOT do**:
  - 예외 처리 누락
  - ObjectMapper 매 호출 생성 (JacksonSingleton만 제외)

  **Recommended Agent Profile**:
  - **Category**: `unspecified-high`
  - **Skills**: []
  - **Rationale**: 외부 라이브러리 사용, 정확한 API 호출 필요

  **Parallelization**:
  - **Can Run In Parallel**: NO (순차적)
  - **Blocked By**: Task 2 (Order 클래스 필요)

  **Acceptance Criteria**:
  - [ ] 6가지 구현체 모두 컴파일 성공
  - [ ] 각 구현체 `getName()` 고유한 이름 반환

  **QA Scenarios**:
  ```
  Scenario: 모든 파서 정상 동작 검증
    Tool: Bash
    Preconditions: Order 객체 직렬화된 JSON 문자열
    Steps:
      1. 각 파서로 JSON 파싱 시도
      2. 결과가 null이 아닌지 확인
    Expected Result: 모든 파서가 예외 없이 파싱 완료
    Evidence: .sisyphus/evidence/task-4-parser-test.log
  ```

  **Commit**: YES
  - Message: `feat: Implement 6 JSON parser strategies`

---

- [ ] 5. 메트릭스 수집 시스템

  **What to do**:
  - `MetricsCollector.java`: 메트릭스 수집 메인 클래스
  - `LatencyMetrics.java`: HdrHistogram 기반 Latency 측정
    - recordLatency(long nanos)
    - getMean(), getP50(), getP95(), getP99()
  - `GcMetrics.java`: GC 모니터링
    - GarbageCollectorMXBean 활용
    - GC 횟수, 총 시간 수집
  - `MemoryMetrics.java`: 메모리 모니터링
    - Runtime.getRuntime() 활용
    - Heap 사용량 수집
  - `QueueMetrics.java`: Queue 모니터링
    - Queue 사이즈 수집
    - Max queue size 추적

  **Must NOT do**:
  - 동기화 누락 (멀티스레드 환경)

  **Recommended Agent Profile**:
  - **Category**: `unspecified-high`
  - **Rationale**: 동시성 고려 필요

  **Parallelization**:
  - **Can Run In Parallel**: NO
  - **Blocked By**: None

  **Acceptance Criteria**:
  - [ ] HdrHistogram 의존성 사용
  - [ ] GC MXBean 정상 접근
  - [ ] Thread-safe 구현

  **QA Scenarios**:
  ```
  Scenario: 메트릭스 수집 기능 검증
    Tool: Bash
    Steps:
      1. MetricsCollector 인스턴스 생성
      2. 여러 스레드에서 동시에 recordLatency 호출
      3. 결과 값이 예상 범위 내인지 확인
    Expected Result: 동시성 문제 없이 정상 수집
    Evidence: .sisyphus/evidence/task-5-metrics-test.log
  ```

  **Commit**: YES
  - Message: `feat: Add metrics collection system (Latency, GC, Memory, Queue)`

---

- [ ] 6. JSON 메시지 생성기

  **What to do**:
  - `JsonMessageGenerator.java`: 크기 조절 가능한 JSON 생성기
    - `generateOrder(int targetSizeBytes)`: Order 객체 생성 후 JSON 직렬화
    - 크기 조절 방법: OrderItem 개수, notes 문자열 길이, metadata 항목 조절
    - 미리 생성된 JSON 템플릿 캐싱 (성능 고려)
  
  - `PayloadPool.java`: 재사용 가능한 Payload 풀
    - 테스트 시작 시 여러 크기의 JSON 미리 생성
    - 랜덤 선택하여 제공

  **Must NOT do**:
  - 매 메시지마다 Jackson 직렬화 (성능 저하)

  **Recommended Agent Profile**:
  - **Category**: `unspecified-high`

  **Parallelization**:
  - **Can Run In Parallel**: NO
  - **Blocked By**: Task 2 (Order 클래스)

  **Acceptance Criteria**:
  - [ ] 1KB, 10KB, 36KB, 100KB 크기의 JSON 생성 가능
  - [ ] 생성된 JSON 유효성 검증 (다시 파싱 가능)

  **QA Scenarios**:
  ```
  Scenario: JSON 크기 생성 검증
    Tool: Bash
    Steps:
      1. 각 크기(1KB, 10KB, 36KB, 100KB)별 JSON 생성
      2. byte[].length 측정
    Expected Result: 목표 크기 ±10% 범위
    Evidence: .sisyphus/evidence/task-6-json-size.log
  ```

  **Commit**: YES
  - Message: `feat: Add JSON message generator with size control`

---

- [ ] 6.5. JMH 마이크로 벤치마크 구현

  **What to do**:
  - `JsonParserBenchmark.java`: JMH 벤치마크 클래스
    - `@State(Scope.Benchmark)`: 벤치마크 상태 설정
    - `@Param({"1KB", "10KB", "36KB", "100KB"})`: JSON 크기 파라미터
    - 6가지 파서별 `@Benchmark` 메서드 구현
      - `benchmarkDslJson()`: DSL-JSON 파싱
      - `benchmarkJacksonSingleton()`: Jackson Singleton 파싱
      - `benchmarkJacksonNewInstance()`: Jackson New Instance 파싱
      - `benchmarkJsoniterTyped()`: jsoniter Typed 파싱
      - `benchmarkJsoniterAny()`: jsoniter Any 파싱
      - `benchmarkJacksonJsonNode()`: Jackson JsonNode 파싱
    - `@Setup`: 테스트용 JSON 데이터 준비
    - `@BenchmarkMode(Mode.AverageTime)`: 평균 실행 시간 측정
    - `@OutputTimeUnit(TimeUnit.MICROSECONDS)`: 마이크로초 단위 출력
    - `@Fork(3)`, `@Warmup(iterations=3)`, `@Measurement(iterations=5)`
  
  - `pom.xml`에 JMH 의존성 및 플러그인 추가
    - `jmh-core`, `jmh-generator-annprocess`
    - `maven-shade-plugin`에 JMH 메인 클래스 설정

  **Must NOT do**:
  - 벤치마크 메서드에 데드코드 제거 방지 누락 (Blackhole 사용)
  - JVM 최적화로 인한 불공정 비교 (각 파서별 독립적 Fork)

  **Recommended Agent Profile**:
  - **Category**: `unspecified-high`
  - **Rationale**: JMH 정확한 사용법 필요, 마이크로 벤치마크 특화

  **Parallelization**:
  - **Can Run In Parallel**: NO
  - **Blocked By**: Task 4 (Parser), Task 6 (Generator)

  **Acceptance Criteria**:
  - [ ] JMH 의존성 추가 (pom.xml)
  - [ ] 6가지 파서 모두 벤치마크 메서드 구현
  - [ ] Blackhole 사용하여 데드코드 제거 방지
  - [ ] `mvn jmh:benchmark` 또는 JAR 실행 가능

  **QA Scenarios**:
  ```
  Scenario: JMH 벤치마크 실행 검증
    Tool: Bash
    Steps:
      1. mvn clean package
      2. java -jar target/benchmarks.jar -f 1 -wi 1 -i 3 -p jsonSize=10KB
    Expected Result: 모든 파서 벤치마크 결과 출력 (ops/time)
    Evidence: .sisyphus/evidence/task-6-5-jmh-results.log
  ```

  **Commit**: YES
  - Message: `feat: Add JMH microbenchmark for 6 JSON parsers`

---

### Wave 3: 파이프라인

- [ ] 7. Producer 구현

  **What to do**:
  - `Producer.java`: TPS 제어 가능한 메시지 생성기
    - `run()`: 메시지 생성 루프
    - TPS 제어: `RateLimiter` 또는 `Thread.sleep` 기반 조절
    - `shutdown()`: 안전한 종료
  - `RateLimiter.java`: 토큰 버킷 알고리즘 구현
    - acquire(): 토큰 획득, 부족하면 대기
    - setRate(double permitsPerSecond): TPS 설정

  **Must NOT do**:
  - TPS 초과 (backpressure 고려)
  - 바쁜 대기 (busy waiting)

  **Recommended Agent Profile**:
  - **Category**: `unspecified-high`

  **Parallelization**:
  - **Can Run In Parallel**: NO
  - **Blocked By**: Task 3 (Config), Task 6 (Generator)

  **Acceptance Criteria**:
  - [ ] 목표 TPS에 근접한 메시지 생성
  - [ ] Queue full 시 대기 또는 drop 정책

  **QA Scenarios**:
  ```
  Scenario: Producer TPS 검증
    Tool: Bash
    Steps:
      1. 1000 TPS 설정으로 Producer 실행
      2. 10초간 메시지 생성
      3. 초당 생성량 측정
    Expected Result: 1000 ± 50 TPS
    Evidence: .sisyphus/evidence/task-7-producer-tps.log
  ```

  **Commit**: YES
  - Message: `feat: Implement Producer with rate limiting`

---

- [ ] 8. Consumer Worker 구현

  **What to do**:
  - `ConsumerWorker.java`: JSON 파싱 및 처리 워커
    - `run()`: Queue에서 메시지 가져오기 루프
    - `processMessage(Message msg)`: 파싱 및 더미 처리
    - 더미 처리: Order 객체의 몇 가지 필드 접근/변환
    - 처리 시간 측정 (nanoTime)
  - `ConsumerWorkerFactory.java`: 워커 생성 팩토리
    - JsonParser 주입
    - MetricsCollector 주입

  **Must NOT do**:
  - 실제 I/O 작업
  - 무거운 CPU 작업 (더미 처리만)

  **Recommended Agent Profile**:
  - **Category**: `unspecified-high`

  **Parallelization**:
  - **Can Run In Parallel**: NO
  - **Blocked By**: Task 4 (Parser), Task 5 (Metrics)

  **Acceptance Criteria**:
  - [ ] 메시지 처리 시간 정확히 측정
  - [ ] 예외 발생 시 로깅하고 계속 진행

  **QA Scenarios**:
  ```
  Scenario: Consumer 메시지 처리 검증
    Tool: Bash
    Steps:
      1. Queue에 테스트 메시지 100개 넣기
      2. ConsumerWorker 1개 실행
      3. 모든 메시지 처리 완료 확인
    Expected Result: 100개 모두 처리, Metrics에 기록
    Evidence: .sisyphus/evidence/task-8-consumer-test.log
  ```

  **Commit**: YES
  - Message: `feat: Implement ConsumerWorker with metrics integration`

---

- [ ] 9. 파이프라인 코디네이터

  **What to do**:
  - `Pipeline.java`: Producer-Consumer 파이프라인 조율
    - `start()`: Producer, Consumer 스레드풀 시작
    - `stop()`: 안전한 종료 (Graceful shutdown)
    - `awaitTermination()`: 모든 작업 완료 대기
  - `PipelineBuilder.java`: 빌더 패턴으로 파이프라인 구성
    - 설정, 파서, 메트릭스 주입

  **Must NOT do**:
  - 강제 종료로 인한 데이터 손실
  - 스레드 누수

  **Recommended Agent Profile**:
  - **Category**: `unspecified-high`

  **Parallelization**:
  - **Can Run In Parallel**: NO
  - **Blocked By**: Task 7 (Producer), Task 8 (Consumer)

  **Acceptance Criteria**:
  - [ ] 스레드풀 정상 시작/종료
  - [ ] Graceful shutdown 동작

  **QA Scenarios**:
  ```
  Scenario: 파이프라인 생명주기 검증
    Tool: Bash
    Steps:
      1. Pipeline 시작
      2. 5초 후 stop() 호출
      3. 모든 스레드 종료 확인
    Expected Result: 데드락 없이 정상 종료
    Evidence: .sisyphus/evidence/task-9-pipeline-lifecycle.log
  ```

  **Commit**: YES
  - Message: `feat: Implement Pipeline coordinator with graceful shutdown`

---

### Wave 4: 실행 및 결과

- [ ] 10. 메인 실행기 및 CSV 출력

  **What to do**:
  - `Main.java`: 애플리케이션 진입점
    - 명령행 인자 파싱 (TPS, Thread, Size, Parser, Duration)
    - 파서 타입에 따른 JsonParser 인스턴스 생성
    - Pipeline 실행
    - 결과 출력
  - `CsvReporter.java`: CSV 파일 출력
    - 헤더: parser, threads, tps, jsonSize, avgLatency, p50, p95, p99, throughput, queueMaxSize, gcCount, gcTime
    - 결과 파일명: `benchmark_results_YYYYMMDD_HHMMSS.csv`
  - `ConsoleReporter.java`: 콘솔 실시간 출력
    - 진행 상황 표시
    - 현재 TPS, Queue size, 메모리 사용량

  **Must NOT do**:
  - 하드코딩된 경로
  - 리소스 누수 (파일 핸들)

  **Recommended Agent Profile**:
  - **Category**: `unspecified-high`

  **Parallelization**:
  - **Can Run In Parallel**: NO
  - **Blocked By**: Task 9 (Pipeline)

  **Acceptance Criteria**:
  - [ ] JAR 파일 실행 가능
  - [ ] CSV 파일 정상 생성
  - [ ] 모든 메트릭스 CSV에 포함

  **QA Scenarios**:
  ```
  Scenario: JAR 빌드 및 실행 검증
    Tool: Bash
    Steps:
      1. mvn clean package
      2. java -jar target/json-parser-benchmark-1.0-SNAPSHOT.jar --parser=jackson --tps=1000 --threads=4 --size=10KB --duration=5
    Expected Result: 실행 완료, CSV 파일 생성
    Evidence: .sisyphus/evidence/task-10-jar-execution.log, benchmark_results_*.csv
  ```

  **Commit**: YES
  - Message: `feat: Add Main entry point and CSV reporter`

---

- [ ] 11. 실제 테스트 실행

  **What to do**:
  - 테스트 시나리오 정의 및 실행
    - 시나리오 1: 동일 TPS(5K), Thread 변화 (1, 4, 8, 16) - Jackson Singleton
    - 시나리오 2: 동일 Thread(8), TPS 변화 (1K, 5K, 10K, 20K) - Jackson Singleton
    - 시나리오 3: 동일 조건, Parser 비교 (6가지 모두) - TPS 5K, Thread 8
    - 시나리오 4: 동일 조건, JSON 크기 변화 (1KB, 10KB, 36KB, 100KB)
  - 각 테스트 30초씩 실행
  - JVM Warm-up 10초
  - 결과 CSV 누적 저장

  **Must NOT do**:
  - 너무 짧은 테스트 (< 30초)
  - JVM Warm-up 없이 바로 측정

  **Recommended Agent Profile**:
  - **Category**: `unspecified-high`

  **Parallelization**:
  - **Can Run In Parallel**: NO (순차 실행)
  - **Blocked By**: Task 10

  **Acceptance Criteria**:
  - [ ] 4개 시나리오 모두 실행 완료
  - [ ] 각 시나리오 30초 이상 실행
  - [ ] 결과 CSV 파일 생성

  **QA Scenarios**:
  ```
  Scenario: 전체 테스트 시나리오 실행
    Tool: Bash
    Steps:
      1. run_all_scenarios.sh 스크립트 실행
      2. 각 시나리오별 로그 확인
      3. 최종 CSV 파일 확인
    Expected Result: 모든 시나리오 성공, CSV에 결과 누적
    Evidence: .sisyphus/evidence/task-11-full-test.log, benchmark_results_*.csv
  ```

  **Commit**: YES
  - Message: `test: Execute benchmark scenarios and collect results`

---

- [ ] 11.5. JMH 벤치마크 실행

  **What to do**:
  - JMH 벤치마크 실행 및 결과 수집
    - 명령: `java -jar target/benchmarks.jar -f 3 -wi 3 -i 5 -p jsonSize=1KB,10KB,36KB,100KB`
    - Fork 3회, Warmup 3회, Measurement 5회
    - 4가지 JSON 크기 모두 테스트
  - 결과 파일 저장
    - `jmh_results.txt`: JMH 콘솔 출력 저장
    - 결과 파싱하여 CSV로 변환: `jmh_results.csv`
    - 컬럼: parser, jsonSize, score, error, unit
  
  **JMH vs Pipeline 비교 준비**:
  - JMH: 순수 파싱 성능 (마이크로 레벨)
  - Pipeline: 실제 운영 환경 (매크로 레벨)
  - 두 결과의 차이 분석 준비

  **Must NOT do**:
  - 너무 적은 반복 횟수 (< 3)
  - JSON 크기별 결과 누락

  **Recommended Agent Profile**:
  - **Category**: `unspecified-high`

  **Parallelization**:
  - **Can Run In Parallel**: NO
  - **Blocked By**: Task 6.5 (JMH 구현)

  **Acceptance Criteria**:
  - [ ] JMH 실행 완료 (5-10분 소요)
  - [ ] 6가지 파서 x 4가지 크기 = 24개 결과
  - [ ] 결과 파일 저장 완료

  **QA Scenarios**:
  ```
  Scenario: JMH 전체 실행 검증
    Tool: Bash
    Steps:
      1. java -jar target/benchmarks.jar -f 1 -wi 1 -i 2 -p jsonSize=1KB
      2. 결과에 모든 파서 목록 확인 (DslJson, JacksonSingleton, ...)
    Expected Result: 6개 파서 모두 결과 포함
    Evidence: .sisyphus/evidence/task-11-5-jmh-full.log, jmh_results.csv
  ```

  **Commit**: YES
  - Message: `test: Execute JMH benchmarks and collect microbenchmark results`

---

- [ ] 12. 결과 분석 및 Markdown 보고서 작성

  **What to do**:
  - Pipeline CSV 결과 파일 분석 (`benchmark_results_*.csv`)
    - 각 파서별 Latency (p50, p95, p99) 비교
    - Thread 수에 따른 Throughput 변화
    - TPS 증가에 따른 Queue 적체 분석
    - GC 발생 횟수 및 시간 비교
  
  - JMH 결과 파일 분석 (`jmh_results.csv`)
    - 각 파서별 순수 파싱 성능 (ops/ms 또는 us/op)
    - JSON 크기별 성능 변화
    - JMH vs Pipeline 결과 비교
      - 마이크로 레벨 vs 매크로 레벨 차이
      - Queue 대기, Context Switch, GC 등 오버헤드 분석
  
  - Markdown 형식의 기술 블로그 글 작성
    - 제목: "JSON 파싱 라이브러리 성능 비교: JMH 마이크로 벤치마크 vs 실제 운영 환경 시뮬레이션"
    - 구조:
      1. 서론 (문제의식 및 테스트 목적)
      2. 테스트 환경 및 방법론
         - JMH 마이크로 벤치마크 설명
         - Producer-Consumer Pipeline 설명
      3. JMH 결과 분석 (순수 파싱 성능)
         - 6가지 파서별 성능 비교 표
         - JSON 크기별 성능 변화
      4. Pipeline 결과 분석 (실제 운영 환경)
         - Latency (p50, p95, p99) 분석
         - Throughput 및 Queue 적체 분석
         - GC 및 메모리 사용량 분석
      5. JMH vs Pipeline 비교 분석
         - 이론적 성능 vs 실제 성능 차이
         - 오버헤드 요인 분석
      6. 인사이트 및 결론
      7. 추천사항 (상황별 파서 선택 가이드)
    - 말투: "~다", "~이다" (개발 블로그 스타일)
    - 실제 수치 기반 (JMH 결과 + Pipeline 결과)
    - 가짜/추측 내용 절대 포함 금지

  **Must NOT do**:
  - 실제 수치 없이 일반론 작성
  - 출처 불분명한 주장

  **Recommended Agent Profile**:
  - **Category**: `writing`
  - **Skills**: []

  **Parallelization**:
  - **Can Run In Parallel**: NO
  - **Blocked By**: Task 11 (테스트 결과 필요)

  **Acceptance Criteria**:
  - [ ] BENCHMARK_RESULTS.md 파일 생성
  - [ ] 모든 주장에 CSV 데이터 근거 제시
  - [ ] 6가지 파서별 상세 분석 포함

  **QA Scenarios**:
  ```
  Scenario: 보고서 내용 검증
    Tool: Bash
    Steps:
      1. BENCHMARK_RESULTS.md 파일 존재 확인
      2. 파일 내용 확인 (실제 수치 포함 여부)
      3. CSV와 데이터 일치성 확인
    Expected Result: 실제 테스트 결과 기반 보고서
    Evidence: .sisyphus/evidence/task-12-report-verification.log, BENCHMARK_RESULTS.md
  ```

  **Commit**: YES
  - Message: `docs: Add benchmark analysis report (BENCHMARK_RESULTS.md)`

---

## Final Verification Wave

- [ ] F1. Plan Compliance Audit — `oracle`
  - 모든 Task 완료 여부 확인 (Task 1~12)
  - JMH 벤치마크 구현 확인
  - 코드 구조 검증
  - Output: `Tasks [14/14] | JMH [YES/NO] | VERDICT: APPROVE/REJECT`

- [ ] F2. Code Quality Review — `unspecified-high`
  - `mvn clean package` 성공 확인
  - JMH JAR (`target/benchmarks.jar`) 생성 확인
  - 주요 클래스 컴파일 검증
  - Output: `Build [PASS/FAIL] | JMH-JAR [YES/NO] | VERDICT`

- [ ] F3. Real Manual QA — `unspecified-high`
  - Pipeline JAR 실행 테스트
  - JMH 벤치마크 실행 테스트
  - CSV 결과 생성 확인 (benchmark_results_*.csv, jmh_results.csv)
  - Output: `Pipeline [PASS/FAIL] | JMH [PASS/FAIL] | CSV [Generated/Not Found] | VERDICT`

- [ ] F4. Scope Fidelity Check — `deep`
  - 요구사항 대비 구현 검증
  - 6가지 파서 모두 구현 확인
  - 메트릭스 수집 확인
  - **JMH 마이크로 벤치마크 포함 확인**
  - Output: `Requirements [Met/Partial] | JMH [YES/NO] | VERDICT`

---

## Commit Strategy

| Task | Commit Message | Type |
|------|---------------|------|
| 1 | chore: Initialize Maven project with dependencies | chore |
| 2 | feat: Add domain models (Order, Message) | feat |
| 3 | feat: Add benchmark configuration class | feat |
| 4 | feat: Implement 6 JSON parser strategies | feat |
| 5 | feat: Add metrics collection system | feat |
| 6 | feat: Add JSON message generator with size control | feat |
| 6.5 | feat: Add JMH microbenchmark for 6 JSON parsers | feat |
| 7 | feat: Implement Producer with rate limiting | feat |
| 8 | feat: Implement ConsumerWorker with metrics integration | feat |
| 9 | feat: Implement Pipeline coordinator | feat |
| 10 | feat: Add Main entry point and CSV reporter | feat |
| 11 | test: Execute benchmark scenarios and collect results | test |
| 11.5 | test: Execute JMH benchmarks and collect microbenchmark results | test |
| 12 | docs: Add benchmark analysis report | docs |

---

## Success Criteria

### Verification Commands
```bash
# 빌드 검증
mvn clean package

# Pipeline JAR 실행 검증
java -jar target/json-parser-benchmark-1.0-SNAPSHOT.jar --parser=jackson --tps=1000 --threads=4 --size=10KB --duration=30

# JMH 벤치마크 실행 검증
java -jar target/benchmarks.jar -f 1 -wi 1 -i 2 -p jsonSize=10KB

# 결과 파일 확인
ls -la benchmark_results_*.csv jmh_results.csv BENCHMARK_RESULTS.md
```

### Final Checklist
- [x] Maven 프로젝트 구조 완성
- [x] 6가지 JSON 파싱 전략 구현
- [x] Producer-Consumer 파이프라인 동작
- [x] 메트릭스 수집 시스템 작동
- [x] **JMH 마이크로 벤치마크 구현 및 실행**
- [x] **JMH 결과 vs Pipeline 결과 비교 분석**
- [x] 실제 테스트 실행 및 결과 수집
- [x] Markdown 보고서 작성
