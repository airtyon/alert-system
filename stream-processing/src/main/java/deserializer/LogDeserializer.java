package deserializer;

import model.ChargerLog;
import org.apache.flink.api.common.serialization.DeserializationSchema;
import org.apache.flink.api.common.typeinfo.TypeInformation;
import org.apache.flink.shaded.jackson2.com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.flink.shaded.jackson2.com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;

public class LogDeserializer implements DeserializationSchema<ChargerLog> {
    private transient ObjectMapper objectMapper;

    @Override
    public ChargerLog deserialize(byte[] bytes) throws IOException {
        if (objectMapper == null) {
            objectMapper = new ObjectMapper();
            objectMapper.registerModule(new JavaTimeModule());
        }
        return objectMapper.readValue(bytes, ChargerLog.class);
    }

    @Override
    public boolean isEndOfStream(ChargerLog chargerLog) {
        return false;
    }

    @Override
    public TypeInformation<ChargerLog> getProducedType() {
        return TypeInformation.of(ChargerLog.class);
    }
}
