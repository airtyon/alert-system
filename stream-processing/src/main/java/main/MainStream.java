package main;

import deserializer.AlertDeserializer;
import deserializer.LogDeserializer;
import model.AlertCreatedEvent;
import model.ChargerLog;
import model.Warning;
import org.apache.flink.api.common.eventtime.WatermarkStrategy;
import org.apache.flink.api.common.serialization.SimpleStringSchema;
import org.apache.flink.api.common.state.MapStateDescriptor;
import org.apache.flink.connector.kafka.sink.KafkaRecordSerializationSchema;
import org.apache.flink.connector.kafka.sink.KafkaSink;
import org.apache.flink.connector.kafka.source.KafkaSource;
import org.apache.flink.connector.kafka.source.enumerator.initializer.OffsetsInitializer;
import org.apache.flink.streaming.api.datastream.BroadcastStream;
import org.apache.flink.streaming.api.datastream.DataStreamSource;
import org.apache.flink.streaming.api.datastream.SingleOutputStreamOperator;
import org.apache.flink.streaming.api.environment.StreamExecutionEnvironment;

public class MainStream {
    public static void main(String[] args) throws Exception {
        StreamExecutionEnvironment env = StreamExecutionEnvironment.getExecutionEnvironment();

        KafkaSource<ChargerLog> logsSource = KafkaSource.<ChargerLog>builder()
                .setBootstrapServers("localhost:9092")
                .setTopics("logs")
                .setGroupId("flink")
                .setStartingOffsets(OffsetsInitializer.earliest())
                .setValueOnlyDeserializer(new LogDeserializer())
                .build();

        DataStreamSource<ChargerLog> logsStream = env.fromSource(logsSource, WatermarkStrategy.noWatermarks(), "Kafka logs");

        KafkaSource<AlertCreatedEvent> alertsSource = KafkaSource.<AlertCreatedEvent>builder()
                .setBootstrapServers("localhost:9092")
                .setTopics("alerts")
                .setGroupId("flink")
                .setStartingOffsets(OffsetsInitializer.earliest())
                .setValueOnlyDeserializer(new AlertDeserializer())
                .build();

        DataStreamSource<AlertCreatedEvent> alertsStream = env.fromSource(alertsSource, WatermarkStrategy.noWatermarks(), "Kafka alerts");

        MapStateDescriptor<String, AlertCreatedEvent> alertRules = new MapStateDescriptor<>("alerts", String.class, AlertCreatedEvent.class);
        BroadcastStream<AlertCreatedEvent> broadcast = alertsStream.broadcast(alertRules);

        SingleOutputStreamOperator<Warning> warnings = logsStream.connect(broadcast).process(new LogProcessor(alertRules));

        KafkaSink<String> sink = KafkaSink.<String>builder()
                .setBootstrapServers("localhost:9092")
                .setRecordSerializer(KafkaRecordSerializationSchema.builder()
                        .setTopic("warnings")
                        .setValueSerializationSchema(new SimpleStringSchema())
                        .build())
                .build();

        warnings.map(Warning::toString).sinkTo(sink);
        env.execute("Kafka Stream Job");
    }
}
