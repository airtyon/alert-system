# Alert System

A side project for learning [Apache Flink](https://flink.apache.org/) by building something small but complete.

It simulates 100 EV chargers that constantly send logs. You create rules in a web UI, such as *temperature greater than 60*, and Flink checks every log against them. Matches show up live in the browser.

It's still rough around the edges, so some things might break ^^

## Getting started

All you need is Docker, with ports 3000, 8080, 9092 and 27017 free.

```bash
docker compose up -d --build
```

The first build takes several minutes. Then:

1. Open <http://localhost:3000>. On the **Warnings** page, log counts start to appear after a few seconds.
2. Go to **Alerts** and create a rule: *Temperature*, *Greater than*, `60`.
3. Go back to **Warnings** and watch the matches arrive.

Leave it running for a few minutes and you will also see warnings for chargers that went silent. These have no temperature, voltage or current readings.

To stop and reset everything:

```bash
docker compose down -v
```

> [!TIP]
> Use whole numbers with Temperature, Voltage or Current. *Status* rules and decimals are not supported yet and stop the Flink job until the rule is deleted.

## How it works

```mermaid
flowchart LR
    GEN[log-generator] -->|logs| FLINK[stream-processing<br/>Flink]
    AM[alert-manager<br/>Spring Boot] -->|alerts| FLINK
    FLINK -->|warnings, stats| AM
    AM <--> DB[(MongoDB)]
    UI[alert-ui<br/>React] -->|REST| AM
    AM -->|live events| UI
```

`logs`, `alerts`, `warnings` and `stats` are Kafka topics.

| Folder | What it does |
|---|---|
| `log-generator` | Sends a charger log every 400 ms. About 4 in 10 are abnormal, such as a high temperature or a fault |
| `stream-processing` | The Flink job, and the heart of the project |
| `alert-manager` | Stores the rules, sends them to Flink and forwards the results to the browser |
| `alert-ui` | Web UI for managing rules and watching warnings |

## The Flink part

The job is defined in [`MainStream.java`](stream-processing/src/main/java/main/MainStream.java). It reads the charger logs and does three things with them, each showing a different Flink concept:

| Feature | Flink concept | Code |
|---|---|---|
| **Check logs against rules** that can change while the job runs | Broadcast state: every rule is sent to all parallel instances of the operator | [`LogProcessor`](stream-processing/src/main/java/main/LogProcessor.java) |
| **Detect silent chargers** after 2 minutes without a log | Keyed state and timers: each charger has its own timer, reset by every log | [`HeartbeatProcessor`](stream-processing/src/main/java/main/HeartbeatProcessor.java) |
| **Count logs by type** every 10 seconds | Tumbling windows with an aggregate function | [`MainStream`](stream-processing/src/main/java/main/MainStream.java) |

A good reading order is `MainStream`, then `LogProcessor`, then `HeartbeatProcessor`.

Flink runs embedded in a plain Java process here, so there is no cluster to set up.

## Changing the code

After editing a service, rebuild just that one:

```bash
docker compose up -d --build stream-processing
```

## Built with

Java 21, Apache Flink 2.1, Apache Kafka, Spring Boot 4, MongoDB, React 19 and TypeScript.
