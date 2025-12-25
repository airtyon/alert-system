package main;

import org.apache.flink.api.common.eventtime.WatermarkStrategy;
import org.apache.flink.api.common.serialization.SimpleStringSchema;
import org.apache.flink.connector.kafka.source.KafkaSource;
import org.apache.flink.connector.kafka.source.enumerator.initializer.OffsetsInitializer;
import org.apache.flink.streaming.api.datastream.DataStreamSource;
import org.apache.flink.streaming.api.environment.StreamExecutionEnvironment;

public class MainStream {
    public static void main(String[] args) throws Exception {
        StreamExecutionEnvironment env = StreamExecutionEnvironment.getExecutionEnvironment();

        KafkaSource<String> logsSource = KafkaSource.<String>builder()
                .setBootstrapServers("localhost:9092")
                .setTopics("logs")
                .setGroupId("flink")
                .setStartingOffsets(OffsetsInitializer.earliest())
                .setValueOnlyDeserializer(new SimpleStringSchema())
                .build();

        DataStreamSource<String> logsStream = env.fromSource(logsSource, WatermarkStrategy.noWatermarks(), "Kafka Source");
        logsStream.print();

        KafkaSource<String> alertsSource = KafkaSource.<String>builder()
                .setBootstrapServers("localhost:9092")
                .setTopics("alerts")
                .setGroupId("flink")
                .setStartingOffsets(OffsetsInitializer.earliest())
                .setValueOnlyDeserializer(new SimpleStringSchema())
                .build();

        DataStreamSource<String> alertsStream = env.fromSource(alertsSource, WatermarkStrategy.noWatermarks(), "Kafka Source");
        alertsStream.print();
        env.execute("Kafka Stream Job");
    }
}
