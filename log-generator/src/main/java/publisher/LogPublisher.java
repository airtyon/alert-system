package publisher;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import model.ChargerLog;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringSerializer;


import java.util.Properties;

import static producer.LogProducer.produce;

public class LogPublisher {
    private final KafkaProducer<String, String> producer;
    private static final String TOPIC = "logs";

    private final ObjectMapper mapper;

    public LogPublisher() {
        mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        Properties props = new Properties();
        String bootstrapServers = System.getenv().getOrDefault("KAFKA_BOOTSTRAP_SERVERS", "localhost:9092");
        props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrapServers);
        props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        props.put(ProducerConfig.ACKS_CONFIG, "all");

        this.producer = new KafkaProducer<>(props);
    }

    public void publishLog() throws JsonProcessingException {
        final ChargerLog log = produce();
        System.out.printf("Publishing log [ %s ]%n", log);

        String json = mapper.writeValueAsString(log);

        ProducerRecord<String, String> kafkaRecord = new ProducerRecord<>(TOPIC, log.getChargerId(), json);
        producer.send(kafkaRecord, (metadata, exception) -> {
            if (exception == null) {
                System.out.printf("OK: topic=%s partition=%d offset=%d%n",
                        metadata.topic(), metadata.partition(), metadata.offset());
            } else {
                System.err.println("FAILED: " + exception.getMessage());
            }
        });
    }

    public void close() {
        producer.close();
    }
}
