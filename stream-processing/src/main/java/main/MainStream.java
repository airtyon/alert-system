package main;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import deserializer.AlertDeserializer;
import deserializer.LogDeserializer;
import model.AlertCreatedEvent;
import model.ChargerLog;
import model.HeartbeatWarning;
import model.Warning;
import org.apache.flink.api.common.serialization.SimpleStringSchema;
import org.apache.flink.api.common.state.MapStateDescriptor;
import org.apache.flink.api.common.state.StateTtlConfig;
import org.apache.flink.connector.kafka.sink.KafkaRecordSerializationSchema;
import org.apache.flink.connector.kafka.sink.KafkaSink;
import org.apache.flink.connector.kafka.source.KafkaSource;
import org.apache.flink.connector.kafka.source.enumerator.initializer.OffsetsInitializer;
import org.apache.flink.streaming.api.datastream.BroadcastStream;
import org.apache.flink.streaming.api.datastream.DataStreamSource;
import org.apache.flink.streaming.api.datastream.SingleOutputStreamOperator;
import org.apache.flink.streaming.api.environment.StreamExecutionEnvironment;

import java.time.Duration;

import static java.time.temporal.ChronoUnit.DAYS;
import static org.apache.flink.api.common.eventtime.WatermarkStrategy.noWatermarks;
import static org.apache.flink.core.execution.CheckpointingMode.EXACTLY_ONCE;

public class MainStream {
    private static final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule());

    public static void main(String[] args) throws Exception {
        StreamExecutionEnvironment env = StreamExecutionEnvironment.getExecutionEnvironment();
        env.enableCheckpointing(10_000, EXACTLY_ONCE);

        String bootstrapServers = System.getenv().getOrDefault("KAFKA_BOOTSTRAP_SERVERS", "localhost:9092");

        KafkaSource<ChargerLog> logsSource = KafkaSource.<ChargerLog>builder()
                .setBootstrapServers(bootstrapServers)
                .setTopics("logs")
                .setGroupId("flink-logs")
                .setStartingOffsets(OffsetsInitializer.earliest())
                .setValueOnlyDeserializer(new LogDeserializer())
                .build();

        DataStreamSource<ChargerLog> logsStream = env.fromSource(logsSource, noWatermarks(), "Kafka logs");

        KafkaSource<AlertCreatedEvent> alertsSource = KafkaSource.<AlertCreatedEvent>builder()
                .setBootstrapServers(bootstrapServers)
                .setTopics("alerts")
                .setGroupId("flink-alerts")
                .setStartingOffsets(OffsetsInitializer.earliest())
                .setValueOnlyDeserializer(new AlertDeserializer())
                .build();

        DataStreamSource<AlertCreatedEvent> alertsStream = env.fromSource(alertsSource, noWatermarks(), "Kafka alerts");

        MapStateDescriptor<String, AlertCreatedEvent> alertRules = new MapStateDescriptor<>("alerts", String.class, AlertCreatedEvent.class);
        StateTtlConfig ttlConfig = StateTtlConfig
                .newBuilder(Duration.of(1, DAYS))
                .build();
        alertRules.enableTimeToLive(ttlConfig);


        BroadcastStream<AlertCreatedEvent> broadcast = alertsStream.broadcast(alertRules);

        KafkaSink<String> sink = KafkaSink.<String>builder()
                .setBootstrapServers(bootstrapServers)
                .setRecordSerializer(KafkaRecordSerializationSchema.builder()
                        .setTopic("warnings")
                        .setValueSerializationSchema(new SimpleStringSchema())
                        .build())
                .build();

        SingleOutputStreamOperator<String> alertWarnings = logsStream
                .connect(broadcast)
                .process(new LogProcessor(alertRules))
                .map(MainStream::toJson)
                .returns(String.class);

        SingleOutputStreamOperator<String> heartbeatWarnings = logsStream
                .keyBy(ChargerLog::getChargerId)
                .process(new HeartbeatProcessor())
                .map(MainStream::toJson)
                .returns(String.class);

        alertWarnings.union(heartbeatWarnings).sinkTo(sink);

        env.execute("Kafka Stream Job");
    }

    private static String toJson(Warning warning) {
        try {
            return objectMapper.writeValueAsString(warning);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }

    private static String toJson(HeartbeatWarning warning) {
        try {
            return objectMapper.writeValueAsString(warning);
        } catch (JsonProcessingException e) {
            throw new RuntimeException(e);
        }
    }
}
