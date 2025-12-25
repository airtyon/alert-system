package deserializer;

import model.AlertCreatedEvent;
import org.apache.flink.api.common.serialization.DeserializationSchema;
import org.apache.flink.api.common.typeinfo.TypeInformation;
import org.apache.flink.shaded.jackson2.com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.flink.shaded.jackson2.com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;

public class AlertDeserializer implements DeserializationSchema<AlertCreatedEvent> {
    private transient ObjectMapper objectMapper;

    @Override
    public AlertCreatedEvent deserialize(byte[] bytes) throws IOException {
        if (objectMapper == null) {
            objectMapper = new ObjectMapper();
            objectMapper.registerModule(new JavaTimeModule());
        }
        return objectMapper.readValue(bytes, AlertCreatedEvent.class);
    }

    @Override
    public boolean isEndOfStream(AlertCreatedEvent event) {
        return false;
    }

    @Override
    public TypeInformation<AlertCreatedEvent> getProducedType() {
        return TypeInformation.of(AlertCreatedEvent.class);
    }
}
