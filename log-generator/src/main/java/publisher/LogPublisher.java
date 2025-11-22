package publisher;

import model.ChargerLog;


import static producer.LogProducer.produce;

public class LogPublisher {
    public static void publishLog() {
        final ChargerLog log = produce();

        System.out.printf("Publishing log [ %s ]%n", log);
    }
}
