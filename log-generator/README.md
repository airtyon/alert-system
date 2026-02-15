# Log Generator

Simulates EV charger telemetry data by producing realistic log messages to Kafka. Generates a mix of healthy logs and various fault conditions to test the alerting system.

## Overview

The Log Generator simulates a fleet of 100 EV chargers, each producing telemetry data with various operational states:

- **Healthy logs** (59%): Normal operating conditions
- **Faulted chargers** (10%): Hardware or software faults
- **Wrong current** (10%): Current outside normal range
- **Wrong temperature** (10%): Temperature outside normal range
- **Wrong voltage** (10%): Voltage outside normal range
- **No heartbeat** (1%): Simulates charger going offline

## Architecture

```
┌─────────────────────────────────────────────────────────┐
│                    Log Generator                        │
│                                                         │
│  ┌─────────────┐      ┌──────────────┐                  │
│  │ChargerStore │      │ LogProducer  │                  │
│  │             │─────▶│              │                  │
│  │ 100 chargers│      │ Generates    │                  │
│  │ with state  │      │ log variants │                  │
│  └─────────────┘      └──────┬───────┘                  │
│                              │                          │
│                       ┌──────▼───────┐                  │
│                       │ LogPublisher │                  │
│                       │              │────────────────────────▶ Kafka "logs" topic
│                       │ JSON + Kafka │       (every 400ms)
│                       └──────────────┘                  │
└─────────────────────────────────────────────────────────┘
```

## Technology Stack

- **Java 21**
- **Apache Kafka Clients 3.9.1** - Message publishing
- **Jackson** - JSON serialization

## Log Types & Probability Distribution

| Log Type | Probability | Description | Telemetry Characteristics |
|----------|-------------|-------------|---------------------------|
| `HEALTHY` | 59% | Normal operation | temp: 30-50°C, voltage: 50-100V, current: 150-200A |
| `FAULTED` | 10% | Hardware/software fault | status: `FAULTED` |
| `WRONG_CURRENT` | 10% | Abnormal current | current: varies |
| `WRONG_TEMPERATURE` | 10% | Overheating | temp: 50-100°C |
| `WRONG_VOLTAGE` | 10% | Voltage anomaly | voltage: varies |
| `UNAVAILABLE` | 1% | No heartbeat | Charger stops reporting |

## Project Structure

```
src/main/java/
├── main/
│   └── MainProducer.java         # Application entry point
├── producer/
│   └── LogProducer.java          # Log generation logic with probability
├── publisher/
│   └── LogPublisher.java         # Kafka producer wrapper
├── store/
│   └── ChargerStore.java         # In-memory charger fleet state
├── model/
│   ├── ChargerLog.java           # Base log model
│   ├── FaultedLog.java           # Faulted charger log
│   ├── WrongCurrentLog.java      # Abnormal current log
│   ├── WrongTemperatureLog.java  # Overheating log
│   ├── WrongVoltageLog.java      # Voltage anomaly log
│   └── UnavailableLog.java       # No heartbeat log
└── enums/
    └── ChargerStatus.java        # AVAILABLE, FAULTED, UNAVAILABLE
```

## Key Components

### ChargerStore

Manages a simulated fleet of 100 chargers:

```java
public class ChargerStore {
    private static final int CAPACITY = 100;
    private static final Map<String, ChargerState> CHARGERS = new ConcurrentHashMap<>();
    
    // Round-robin charger selection
    // Tracks per-charger state (healthy, faulted, no-heartbeat, etc.)
    // Enforces 2-minute minimum for NO_HEARTBEAT state
}
```

### LogProducer

Generates logs based on probability distribution:

```java
private static final List<RangeMapping> RANGES = List.of(
    new RangeMapping(0, 1, () -> new UnavailableLog(...)),      // 1%
    new RangeMapping(1, 11, () -> new FaultedLog(...)),         // 10%
    new RangeMapping(11, 21, () -> new WrongCurrentLog(...)),   // 10%
    new RangeMapping(21, 31, () -> new WrongTemperatureLog(...)),// 10%
    new RangeMapping(31, 41, () -> new WrongVoltageLog(...))    // 10%
    // 41-100: HEALTHY (59%)
);
```

### LogPublisher

Publishes logs to Kafka:

```java
public void publishLog() {
    ChargerLog log = LogProducer.produce();
    String json = mapper.writeValueAsString(log);
    
    ProducerRecord<String, String> record = 
        new ProducerRecord<>(TOPIC, log.getChargerId(), json);
    producer.send(record);
}
```

## Data Model

### ChargerLog

```json
{
  "chargerId": "A1B2C3D",
  "timestamp": "2024-01-15T10:30:00.123",
  "temperature": 45,
  "voltage": 85,
  "current": 175,
  "errorCode": "000",
  "status": "AVAILABLE",
  "logStatus": "HEALTHY"
}
```

### Log Type Variants

| Log Type | Status | Temperature | Voltage | Current | Error Code |
|----------|--------|-------------|---------|---------|------------|
| HEALTHY | AVAILABLE | 30-50 | 50-100 | 150-200 | 000 |
| FAULTED | FAULTED | 30-50 | 50-100 | 150-200 | 000 |
| WRONG_TEMPERATURE | AVAILABLE | 50-100 | 50-100 | 150-200 | 000 |
| WRONG_VOLTAGE | AVAILABLE | 30-50 | varies | 150-200 | 000 |
| WRONG_CURRENT | AVAILABLE | 30-50 | 50-100 | varies | 000 |
| UNAVAILABLE | UNAVAILABLE | 30-50 | 50-100 | 150-200 | 000 |

## Charger ID Generation

Charger IDs are 7-character alphanumeric strings:
- Characters: `A-Z`, `0-9`
- Example: `ABC1234`, `XY7Z9K2`

## Heartbeat Simulation

The generator simulates charger inactivity:

1. When `UNAVAILABLE` is selected, the charger enters "no heartbeat" state
2. The charger remains in this state for at least 2 minutes
3. After 2 minutes, it can return to normal operation
4. This triggers heartbeat warnings in the stream processor

## Configuration

### Kafka Producer Settings

```java
props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
props.put(ProducerConfig.ACKS_CONFIG, "all");  // Wait for all replicas
```

### Environment Variables

| Variable | Default | Description |
|----------|---------|-------------|
| `KAFKA_BOOTSTRAP_SERVERS` | `localhost:9092` | Kafka broker address |

## Message Rate

- **Frequency**: Every 400ms (2.5 messages/second)
- **Estimated throughput**: ~150 messages/minute
- **Charger coverage**: Cycles through all 100 chargers via round-robin

## Building & Running

### Prerequisites
- Java 21
- Maven
- Kafka broker running with `logs` topic created

### Build

```bash
./mvnw clean package
```

Creates a fat JAR using maven-shade-plugin.

### Run

```bash
java -jar target/log-generator-1.0-SNAPSHOT.jar
```

With custom Kafka:

```bash
KAFKA_BOOTSTRAP_SERVERS=kafka:29092 java -jar target/log-generator-1.0-SNAPSHOT.jar
```

### Docker

```bash
docker build -t log-generator .
docker run \
  -e KAFKA_BOOTSTRAP_SERVERS=kafka:29092 \
  log-generator
```

## Output Example

```
Starting log generator...
Publishing log [ HEALTHY -> ChargerLog{chargerId='ABC1234', timestamp=2024-01-15T10:30:00, temperature=42, voltage=87, current=165, errorCode='000', status=AVAILABLE} ]
OK: topic=logs partition=0 offset=1234
Publishing log [ WRONG TEMPERATURE -> ChargerLog{chargerId='XYZ5678', timestamp=2024-01-15T10:30:00, temperature=78, voltage=85, current=170, errorCode='000', status=AVAILABLE} ]
OK: topic=logs partition=0 offset=1235
```

## Graceful Shutdown

The generator handles SIGTERM gracefully:

```java
Runtime.getRuntime().addShutdownHook(new Thread(() -> {
    scheduler.shutdown();
    publisher.close();
    shutdownLatch.countDown();
}));
```

## Testing Alert Rules

Example alerts to test with the generator:

| Alert | Expected Trigger Rate |
|-------|----------------------|
| `TEMPERATURE > 50` | ~10% of logs |
| `STATUS = FAULTED` | ~10% of logs |
| `VOLTAGE < 50` | Depends on WrongVoltageLog implementation |
| `TEMPERATURE > 30` | ~70% of logs (HEALTHY + WRONG_TEMP) |
