# Stream Processing

Apache Flink application for real-time processing of EV charger telemetry data. Evaluates user-defined alert rules against incoming log streams, monitors charger heartbeats, and computes log statistics.

## Overview

This module is the core stream processing engine of the Alert System:

- **Alert Evaluation**: Matches incoming charger logs against broadcast alert rules using Flink's Broadcast State Pattern
- **Heartbeat Monitoring**: Detects chargers that haven't reported for 2+ minutes using processing-time timers
- **Statistics Aggregation**: Counts log types using tumbling windows (10-second intervals)

## Architecture

```
                              ┌─────────────────────────────────────┐
                              │         Flink Job                   │
┌──────────┐                  │                                     │
│  logs    │─────────────────▶│  ┌───────────────────────────────┐  │
│  topic   │                  │  │ LogProcessor (BroadcastProcess)│  │
└──────────┘                  │  │                                │  │──────▶ warnings
                              │  │ - Evaluates logs vs alerts     │  │        topic
┌──────────┐                  │  │ - Emits Warning on match       │  │
│  alerts  │───(broadcast)───▶│  └───────────────────────────────┘  │
│  topic   │                  │                                     │
└──────────┘                  │  ┌───────────────────────────────┐  │
                              │  │ HeartbeatProcessor (Keyed)    │──┼──────▶ warnings
                              │  │                                │  │        topic
                              │  │ - Per-charger timers           │  │
                              │  │ - 2-min inactivity detection   │  │
                              │  └───────────────────────────────┘  │
                              │                                     │
                              │  ┌───────────────────────────────┐  │
                              │  │ Window Aggregation            │──┼──────▶ stats
                              │  │                                │  │        topic
                              │  │ - 10s tumbling windows         │  │
                              │  │ - Count by log type            │  │
                              │  └───────────────────────────────┘  │
                              └─────────────────────────────────────┘
```

## Technology Stack

- **Java 21**
- **Apache Flink 2.1.1** - Stream processing framework
- **Flink Kafka Connector 4.0.1** - Kafka integration
- **Jackson** - JSON serialization

## Key Components

### 1. LogProcessor (Alert Evaluation)

`BroadcastProcessFunction` that joins logs with alert rules:

```java
public class LogProcessor extends BroadcastProcessFunction<ChargerLog, AlertCreatedEvent, Warning> {
    
    // Process each log against all active alerts
    @Override
    public void processElement(ChargerLog log, ReadOnlyContext ctx, Collector<Warning> out) {
        ReadOnlyBroadcastState<String, AlertCreatedEvent> alerts = ctx.getBroadcastState(descriptor);
        
        for (AlertCreatedEvent alert : alerts.immutableEntries()) {
            if (alert.isActive() && matchesCondition(log, alert)) {
                out.collect(new Warning(...));
            }
        }
    }
    
    // Update broadcast state when alerts change
    @Override
    public void processBroadcastElement(AlertCreatedEvent alert, Context ctx, Collector<Warning> out) {
        BroadcastState<String, AlertCreatedEvent> state = ctx.getBroadcastState(descriptor);
        if (alert.isActive()) {
            state.put(alert.getId(), alert);
        } else {
            state.remove(alert.getId());
        }
    }
}
```

### 2. HeartbeatProcessor (Inactivity Detection)

`KeyedProcessFunction` that tracks per-charger activity:

```java
public class HeartbeatProcessor extends KeyedProcessFunction<String, ChargerLog, HeartbeatWarning> {
    private static final int TWO_MINUTES = 120_000;
    private ValueState<Long> timerState;
    
    @Override
    public void processElement(ChargerLog log, Context ctx, Collector<HeartbeatWarning> out) {
        // Cancel previous timer
        Long prevTimer = timerState.value();
        if (prevTimer != null) {
            ctx.timerService().deleteProcessingTimeTimer(prevTimer);
        }
        
        // Register new timer
        long newTimer = ctx.timerService().currentProcessingTime() + TWO_MINUTES;
        ctx.timerService().registerProcessingTimeTimer(newTimer);
        timerState.update(newTimer);
    }
    
    @Override
    public void onTimer(long timestamp, OnTimerContext ctx, Collector<HeartbeatWarning> out) {
        out.collect(new HeartbeatWarning(ctx.getCurrentKey(), "No Heartbeat for 2+ minutes", ...));
        timerState.clear();
    }
}
```

### 3. Statistics Aggregation

Tumbling window aggregation for log type counts:

```java
logsStream
    .keyBy(ChargerLog::getLogStatus)
    .window(TumblingProcessingTimeWindows.of(Duration.ofSeconds(10)))
    .aggregate(count(), processWindowFunction())
    .sinkTo(statsSink);
```

## Project Structure

```
src/main/java/
├── main/
│   ├── MainStream.java           # Flink job definition
│   ├── LogProcessor.java         # Alert evaluation processor
│   ├── HeartbeatProcessor.java   # Heartbeat monitoring processor
│   └── Mapper.java               # Attribute/condition mapping utilities
├── model/
│   ├── ChargerLog.java           # Input log model
│   ├── AlertCreatedEvent.java    # Alert rule model
│   ├── Expression.java           # Alert expression model
│   ├── Warning.java              # Alert warning output
│   ├── HeartbeatWarning.java     # Heartbeat warning output
│   └── LogTypeCount.java         # Statistics output
├── enums/
│   ├── Attribute.java            # TEMPERATURE, VOLTAGE, CURRENT, STATUS
│   ├── Condition.java            # Comparison operators
│   └── ChargerStatus.java        # AVAILABLE, FAULTED, UNAVAILABLE
└── deserializer/
    ├── LogDeserializer.java      # Kafka deserializer for logs
    └── AlertDeserializer.java    # Kafka deserializer for alerts
```

## Data Models

### Input: ChargerLog
```java
{
  "chargerId": "ABC1234",
  "timestamp": "2024-01-15T10:30:00",
  "temperature": 45,
  "voltage": 85,
  "current": 175,
  "errorCode": "000",
  "status": "AVAILABLE",
  "logStatus": "HEALTHY"
}
```

### Input: AlertCreatedEvent
```java
{
  "id": "65abc123",
  "user": "user1",
  "expression": {
    "attribute": "TEMPERATURE",
    "condition": "GREATER",
    "value": 60
  },
  "active": true
}
```

### Output: Warning (Alert Triggered)
```java
{
  "user": "user1",
  "chargerId": "ABC1234",
  "timestamp": "2024-01-15T10:30:00",
  "temperature": 75,
  "voltage": 85,
  "current": 180,
  "errorCode": "000",
  "status": "AVAILABLE"
}
```

### Output: HeartbeatWarning
```java
{
  "chargerId": "ABC1234",
  "message": "No Heartbeat for at least 2 minutes",
  "timestamp": 1705312200000,
  "status": "UNAVAILABLE"
}
```

### Output: LogTypeCount
```java
{
  "logType": "HEALTHY",
  "count": 42
}
```

## Condition Evaluation

The `Mapper` class defines how alert conditions are evaluated:

| Condition | Operator | Example |
|-----------|----------|---------|
| `LESS` | `<` | temperature < 30 |
| `LESS_OR_EQUAL` | `<=` | voltage <= 50 |
| `EQUAL` | `==` | current == 200 |
| `GREATER` | `>` | temperature > 60 |
| `GREATER_OR_EQUAL` | `>=` | voltage >= 100 |
| `NOT_EQUAL` | `!=` | current != 0 |

Supported attributes:
- `TEMPERATURE` → `ChargerLog::getTemperature`
- `VOLTAGE` → `ChargerLog::getVoltage`
- `CURRENT` → `ChargerLog::getCurrent`

## Flink Configuration

### Checkpointing

```java
env.enableCheckpointing(10_000, CheckpointingMode.EXACTLY_ONCE);
```

Checkpoints every 10 seconds with exactly-once semantics.

### State TTL

Broadcast alert state has a 1-day TTL:

```java
StateTtlConfig ttlConfig = StateTtlConfig
    .newBuilder(Duration.of(1, DAYS))
    .build();
alertRules.enableTimeToLive(ttlConfig);
```

## Kafka Topics

| Topic | Role | Description |
|-------|------|-------------|
| `logs` | Source | Input charger telemetry logs |
| `alerts` | Source (Broadcast) | Alert rule definitions |
| `warnings` | Sink | Triggered warnings |
| `stats` | Sink | Log type statistics |

## Configuration

### Environment Variables

| Variable | Default | Description |
|----------|---------|-------------|
| `KAFKA_BOOTSTRAP_SERVERS` | `localhost:9092` | Kafka broker address |

## Building & Running

### Prerequisites
- Java 21
- Maven
- Kafka (running with required topics)

### Build

```bash
./mvnw clean package
```

This creates a fat JAR with all dependencies using maven-shade-plugin.

### Run

```bash
java -jar target/stream-processing-1.0-SNAPSHOT.jar
```

Or with custom Kafka:

```bash
KAFKA_BOOTSTRAP_SERVERS=kafka:29092 java -jar target/stream-processing-1.0-SNAPSHOT.jar
```

### Docker

```bash
docker build -t stream-processing .
docker run \
  -e KAFKA_BOOTSTRAP_SERVERS=kafka:29092 \
  stream-processing
```

## Processing Guarantees

- **Exactly-once semantics** via Flink checkpointing
- **Broadcast state** ensures all parallel instances see the same alert rules
- **Processing-time timers** for heartbeat detection (no watermarks needed)

## Scaling

The job can be parallelized:

```java
env.setParallelism(4);
```

- `LogProcessor` scales with Kafka partition count
- `HeartbeatProcessor` is keyed by `chargerId`, enabling parallel timer management
- Window aggregation is keyed by `logStatus`

## Monitoring

Flink provides a web UI (when running in cluster mode) at `http://localhost:8081` for:
- Job status and metrics
- Checkpoint history
- Backpressure monitoring
