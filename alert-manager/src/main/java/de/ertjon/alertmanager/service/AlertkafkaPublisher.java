package de.ertjon.alertmanager.service;

import de.ertjon.alertmanager.to.AlertCreatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.event.EventListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class AlertkafkaPublisher {
    Logger logger = LoggerFactory.getLogger(AlertkafkaPublisher.class);
    private final KafkaTemplate<String, AlertCreatedEvent> kafkaTemplate;

    public AlertkafkaPublisher(KafkaTemplate<String, AlertCreatedEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @EventListener
    @Async
    public void handleAlertCreatedEvent(AlertCreatedEvent alertCreatedEvent) {
        logger.info("Alert created event received: {}", alertCreatedEvent);
        kafkaTemplate.send("alerts", alertCreatedEvent);
    }
}
