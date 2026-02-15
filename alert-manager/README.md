# Alert Manager

Backend service for the Alert System, built with Spring Boot 4. Manages alert rules, persists them to MongoDB, publishes changes to Kafka, and streams real-time warnings to clients via Server-Sent Events (SSE).

## Overview

The Alert Manager serves as the central API gateway and state manager for the alerting platform:

- **REST API** for CRUD operations on alert rules
- **Kafka Producer** publishes alert rule changes to the `alerts` topic
- **Kafka Consumer** receives warnings and stats from the stream processor
- **SSE Endpoints** stream real-time data to connected web clients

## Architecture

```
                                  ┌──────────────────┐
                                  │    MongoDB       │
                                  │  (Alert Storage) │
                                  └────────▲─────────┘
                                           │
┌──────────────┐    REST API     ┌─────────┴─────────┐
│   Alert UI   │◀───────────────▶│   Alert Manager   │
└──────────────┘                 │                   │
       ▲                         │  ┌─────────────┐  │
       │         SSE             │  │AlertService │  │
       └─────────────────────────┤  └─────────────┘  │
                                 │                   │
                                 │  ┌─────────────┐  │     ┌─────────┐
                                 │  │ Kafka Pub   │──┼────▶│ alerts  │
                                 │  └─────────────┘  │     │  topic  │
                                 │                   │     └─────────┘
                                 │  ┌─────────────┐  │     ┌─────────┐
                                 │  │ Kafka Sub   │◀─┼─────│warnings │
                                 │  │ (SSE relay) │  │     │ + stats │
                                 │  └─────────────┘  │     └─────────┘
                                 └───────────────────┘
```

## Technology Stack

- **Java 21**
- **Spring Boot 4.0**
- **Spring Data MongoDB** - Alert persistence
- **Spring Kafka** - Message publishing and consumption
- **Spring WebMVC** - REST API and SSE support

## Project Structure

```
src/main/java/de/ertjon/alertmanager/
├── AlertManagerApplication.java    # Application entry point
├── config/
│   └── MongoConfig.java           # MongoDB configuration
├── controller/
│   ├── AlertController.java       # REST endpoints for alerts
│   ├── CreateAlertRequest.java    # DTO for alert creation
│   ├── UpdateAlertRequest.java    # DTO for alert updates
│   ├── WarningStreamController.java  # SSE endpoint for warnings
│   └── StatsStreamController.java    # SSE endpoint for stats
├── model/
│   ├── Alert.java                 # Alert entity
│   ├── Expression.java            # Alert rule expression
│   ├── Attribute.java             # Monitored attributes enum
│   └── Condition.java             # Comparison operators enum
├── repo/
│   └── AlertRepo.java             # MongoDB repository
├── service/
│   ├── AlertService.java          # Business logic
│   ├── AlertKafkaPublisher.java   # Publishes to Kafka
│   ├── WarningStreamService.java  # SSE for warnings
│   └── StatsStreamService.java    # SSE for statistics
└── to/
    ├── AlertTO.java               # Alert transfer object
    ├── AlertCreatedEvent.java     # Event published to Kafka
    └── ExpressionTO.java          # Expression transfer object
```

## API Reference

### Alerts

#### List All Active Alerts
```http
GET /alerts
```

**Response:**
```json
[
  {
    "id": "65abc123...",
    "user": "user1",
    "expression": {
      "attribute": "TEMPERATURE",
      "condition": "GREATER",
      "value": 60
    },
    "active": true
  }
]
```

#### Create Alert
```http
POST /alerts
Content-Type: application/json

{
  "expression": {
    "attribute": "TEMPERATURE",
    "condition": "GREATER",
    "value": 60
  }
}
```

#### Create Multiple Alerts (Batch)
```http
POST /alerts/batch
Content-Type: application/json

[
  {
    "expression": {
      "attribute": "VOLTAGE",
      "condition": "LESS",
      "value": 40
    }
  },
  {
    "expression": {
      "attribute": "CURRENT",
      "condition": "GREATER",
      "value": 250
    }
  }
]
```

#### Update Alert
```http
PUT /alerts/{id}
Content-Type: application/json

{
  "expression": {
    "attribute": "TEMPERATURE",
    "condition": "GREATER_OR_EQUAL",
    "value": 55
  }
}
```

#### Delete Alert
```http
DELETE /alerts/{id}
```

Note: Alerts are soft-deleted (marked as `active: false`).

### SSE Streams

#### Warning Stream
```http
GET /warnings/stream
Accept: text/event-stream
```

Streams real-time warnings when alert conditions are triggered.

**Event Format:**
```
event: warning
data: {"user":"user1","chargerId":"ABC1234","timestamp":"2024-01-15T10:30:00","temperature":75,"voltage":85,"current":180,"errorCode":"000","status":"AVAILABLE"}
```

#### Stats Stream
```http
GET /stats/stream
Accept: text/event-stream
```

Streams log type statistics aggregated per 10-second window.

**Event Format:**
```
event: stat
data: {"logType":"HEALTHY","count":42}
```

## Data Models

### Alert
| Field | Type | Description |
|-------|------|-------------|
| `id` | String | MongoDB document ID |
| `user` | String | Randomly assigned user (user1-3) |
| `expression` | Expression | Alert rule definition |
| `active` | boolean | Whether alert is active |

### Expression
| Field | Type | Description |
|-------|------|-------------|
| `attribute` | Attribute | `TEMPERATURE`, `VOLTAGE`, `CURRENT`, `STATUS` |
| `condition` | Condition | `LESS`, `LESS_OR_EQUAL`, `EQUAL`, `GREATER`, `GREATER_OR_EQUAL`, `NOT_EQUAL` |
| `value` | Object | Threshold value |

## Kafka Integration

### Publishing (Producer)

When alerts are created, updated, or deleted, an `AlertCreatedEvent` is published to the `alerts` topic:

```java
@EventListener
@Async
public void handleAlertCreatedEvent(AlertCreatedEvent event) {
    kafkaTemplate.send("alerts", event);
}
```

### Consuming (Consumer)

Two Kafka listeners consume from stream processing output:

```java
@KafkaListener(topics = "warnings", groupId = "alert-manager-sse")
public void consumeWarning(String warningJson) {
    // Broadcast to all connected SSE clients
}

@KafkaListener(topics = "stats", groupId = "alert-manager-stats-sse")
public void consumeStat(String statJson) {
    // Broadcast to all connected SSE clients
}
```

## Configuration

### application.properties
```properties
spring.data.mongodb.uri=mongodb://localhost:27017/alertdb
spring.kafka.bootstrap-servers=localhost:9092
spring.kafka.producer.key-serializer=org.apache.kafka.common.serialization.StringSerializer
spring.kafka.producer.value-serializer=org.springframework.kafka.support.serializer.JsonSerializer
```

### Environment Variables

| Variable | Default | Description |
|----------|---------|-------------|
| `SPRING_DATA_MONGODB_URI` | `mongodb://localhost:27017/alertdb` | MongoDB connection string |
| `SPRING_KAFKA_BOOTSTRAP_SERVERS` | `localhost:9092` | Kafka broker address |

## Building & Running

### Prerequisites
- Java 21
- Maven
- MongoDB (running)
- Kafka (running)

### Build
```bash
./mvnw clean package
```

### Run
```bash
./mvnw spring-boot:run
```

Or with JAR:
```bash
java -jar target/alert-manager-0.0.1-SNAPSHOT.jar
```

### Docker
```bash
docker build -t alert-manager .
docker run -p 8080:8080 \
  -e SPRING_DATA_MONGODB_URI=mongodb://host.docker.internal:27017/alertdb \
  -e SPRING_KAFKA_BOOTSTRAP_SERVERS=host.docker.internal:9092 \
  alert-manager
```

## Testing

```bash
./mvnw test
```

Tests use embedded MongoDB (`@DataMongoTest`).
