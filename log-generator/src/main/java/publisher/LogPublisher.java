package publisher;

import model.ChargerLog;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import static producer.LogProducer.produce;

public class LogPublisher {
    private static Logger LOGGER = LoggerFactory.getLogger(LogPublisher.class);

    public static void publishLog() {
        final ChargerLog log = produce();

        LOGGER.info("Publishing log [ {} ]", log);
    }
}
