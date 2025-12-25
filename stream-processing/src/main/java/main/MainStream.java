package main;

import deserializer.AlertDeserializer;
import deserializer.LogDeserializer;
import model.AlertCreatedEvent;
import model.ChargerLog;
import org.apache.flink.api.common.eventtime.WatermarkStrategy;
import org.apache.flink.connector.kafka.source.KafkaSource;
import org.apache.flink.connector.kafka.source.enumerator.initializer.OffsetsInitializer;
import org.apache.flink.streaming.api.datastream.DataStreamSource;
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
        logsStream.print();

        KafkaSource<AlertCreatedEvent> alertsSource = KafkaSource.<AlertCreatedEvent>builder()
                .setBootstrapServers("localhost:9092")
                .setTopics("alerts")
                .setGroupId("flink")
                .setStartingOffsets(OffsetsInitializer.earliest())
                .setValueOnlyDeserializer(new AlertDeserializer())
                .build();

        DataStreamSource<AlertCreatedEvent> alertsStream = env.fromSource(alertsSource, WatermarkStrategy.noWatermarks(), "Kafka alerts");
        alertsStream.print();
        env.execute("Kafka Stream Job");
    }
}
