# Alert System

A real-time monitoring and alerting platform for EV (Electric Vehicle) charger infrastructure. The system processes streaming charger telemetry data, evaluates user-defined alert rules, and delivers warnings through a reactive web interface.

## Architecture Overview

```
┌─────────────────┐     ┌─────────────────┐     ┌─────────────────┐
│  Log Generator  │────▶│     Kafka       │────▶│ Stream Processing│
│   (Simulator)   │     │                 │     │   (Flink)        │
└─────────────────┘     │  Topics:        │     └────────┬─────────┘
                        │  - logs         │              │
┌─────────────────┐     │  - alerts       │              │
│  Alert Manager  │────▶│  - warnings     │◀─────────────┘
│  (Spring Boot)  │◀────│  - stats        │
└────────┬────────┘     └─────────────────┘
         │
         │ REST API + SSE
         ▼
┌─────────────────┐
│    Alert UI     │
│    (React)      │
└─────────────────┘
```

## Components

| Component | Technology | Description |
|-----------|------------|-------------|
| **alert-manager** | Spring Boot 4, MongoDB, Kafka | Backend API for managing alerts, streams warnings via SSE |
| **stream-processing** | Apache Flink 2.x | Real-time log processing and alert evaluation |
| **log-generator** | Java, Kafka Producer | Simulates EV charger telemetry data |
| **alert-ui** | React 19, TypeScript, TailwindCSS | Web dashboard for monitoring and alert management |

## Data Flow

1. **Log Generator** produces simulated charger logs to Kafka `logs` topic every 400ms
2. **Alert Manager** receives user-defined alert rules and publishes them to Kafka `alerts` topic
3. **Stream Processing** (Flink):
   - Consumes logs and evaluates them against broadcast alert rules
   - Monitors charger heartbeats (detects 2-minute inactivity)
   - Aggregates log statistics per 10-second windows
   - Publishes warnings to `warnings` topic and stats to `stats` topic
4. **Alert Manager** consumes warnings/stats and streams them to clients via SSE
5. **Alert UI** displays real-time warnings and allows alert rule management

## Charger Log Attributes

| Attribute | Description | Normal Range |
|-----------|-------------|--------------|
| `temperature` | Charger temperature in °C | 30-50 |
| `voltage` | Operating voltage in V | 50-100 |
| `current` | Operating current in A | 150-200 |
| `status` | Charger status | `AVAILABLE`, `FAULTED`, `UNAVAILABLE` |
| `errorCode` | Error code (000 = OK) | 000 |

## Alert Rule Configuration

Alerts are defined with expressions consisting of:
- **Attribute**: `TEMPERATURE`, `VOLTAGE`, `CURRENT`, `STATUS`
- **Condition**: `<`, `<=`, `=`, `>`, `>=`, `!=`
- **Value**: Threshold value

Example: "Temperature > 60" triggers a warning when any charger reports temperature above 60°C.

## Getting Started

### Prerequisites

- Docker & Docker Compose
- Java 21 (for local development)
- Node.js 20+ (for UI development)

### Quick Start with Docker Compose

```bash
# Start all services
docker-compose up -d

# View logs
docker-compose logs -f

# Access the UI
open http://localhost:3000
```

### Service Endpoints

| Service | URL | Description |
|---------|-----|-------------|
| Alert UI | http://localhost:3000 | Web dashboard |
| Alert Manager API | http://localhost:8080 | REST API |
| Kafka | localhost:9092 | Message broker |
| MongoDB | localhost:27017 | Alert storage |

### API Endpoints

```
GET    /alerts              # List all active alerts
POST   /alerts              # Create new alert
POST   /alerts/batch        # Create multiple alerts
PUT    /alerts/{id}         # Update alert
DELETE /alerts/{id}         # Delete (deactivate) alert
GET    /warnings/stream     # SSE stream of warnings
GET    /stats/stream        # SSE stream of log statistics
```

## Local Development

### Running Services Individually

```bash
# Start infrastructure only
docker-compose up -d kafka mongodb

# Run Alert Manager
cd alert-manager
./mvnw spring-boot:run

# Run Stream Processing
cd stream-processing
./mvnw package
java -jar target/stream-processing-1.0-SNAPSHOT.jar

# Run Log Generator
cd log-generator
./mvnw package
java -jar target/log-generator-1.0-SNAPSHOT.jar

# Run UI in development mode
cd alert-ui
npm install
npm run dev
```

## Kafka Topics

| Topic | Producer | Consumer | Description |
|-------|----------|----------|-------------|
| `logs` | log-generator | stream-processing | Raw charger telemetry |
| `alerts` | alert-manager | stream-processing | Alert rule definitions |
| `warnings` | stream-processing | alert-manager | Triggered alert warnings |
| `stats` | stream-processing | alert-manager | Log type statistics |

## Warning Types

1. **Alert Warnings**: Triggered when log data matches user-defined alert expressions
2. **Heartbeat Warnings**: Generated when a charger hasn't sent logs for 2+ minutes

## Project Structure

```
alert-system/
├── alert-manager/          # Spring Boot backend
├── alert-ui/               # React frontend
├── log-generator/          # Charger log simulator
├── stream-processing/      # Flink stream processing
├── docker-compose.yml      # Orchestration
└── README.md
```

## Technology Stack

- **Backend**: Spring Boot 4, Spring Data MongoDB, Spring Kafka
- **Stream Processing**: Apache Flink 2.x with Kafka Connector
- **Message Broker**: Apache Kafka (KRaft mode)
- **Database**: MongoDB
- **Frontend**: React 19, TypeScript, TailwindCSS 4, React Query
- **Build Tools**: Maven, Vite
- **Runtime**: Java 21, Node.js

## License

This project is for demonstration purposes.
