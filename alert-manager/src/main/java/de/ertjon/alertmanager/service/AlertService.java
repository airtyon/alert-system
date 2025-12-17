package de.ertjon.alertmanager.service;

import de.ertjon.alertmanager.controller.CreateAlertRequest;
import de.ertjon.alertmanager.model.Alert;
import de.ertjon.alertmanager.repo.AlertRepo;
import de.ertjon.alertmanager.to.AlertCreatedEvent;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Random;

@Service
public class AlertService {
    private static final List<String> USERS = List.of("user1", "user2", "user3");
    private static final Random RANDOM = new Random();

    private final AlertRepo alertRepo;
    private final ApplicationEventPublisher applicationEventPublisher;

    public AlertService(AlertRepo alertRepo, ApplicationEventPublisher applicationEventPublisher) {
        this.alertRepo = alertRepo;
        this.applicationEventPublisher = applicationEventPublisher;
    }

    public void createAlert(CreateAlertRequest alertRequest) {
        Alert alert = alertRequest.toAlert();
        alert.setUser(getUser());
        alertRepo.save(alert);
        createdEvent(alert).forEach(applicationEventPublisher::publishEvent);
    }

    private String getUser() {
        return USERS.get(RANDOM.nextInt(USERS.size()));
    }

    private List<AlertCreatedEvent> createdEvent(Alert alert) {
        return alert.getExpressions().stream()
                .map(expression -> new AlertCreatedEvent(alert.getUser(), expression.toTO()))
                .toList();
    }
}
