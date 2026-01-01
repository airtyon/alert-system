package de.ertjon.alertmanager.service;

import de.ertjon.alertmanager.controller.CreateAlertRequest;
import de.ertjon.alertmanager.model.Alert;
import de.ertjon.alertmanager.repo.AlertRepo;
import de.ertjon.alertmanager.to.AlertCreatedEvent;
import de.ertjon.alertmanager.to.AlertTO;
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
        applicationEventPublisher.publishEvent(createdEvent(alert));
    }

    public void createAlerts(List<CreateAlertRequest> alerts) {
        String user = getUser();

        List<Alert> list = alerts.stream()
                .map(CreateAlertRequest::toAlert)
                .toList();
        list.forEach(alert -> alert.setUser(user));
        List<Alert> persistedAlerts = alertRepo.saveAll(list);
        persistedAlerts.forEach(alert -> applicationEventPublisher.publishEvent(createdEvent(alert)));
    }

    public List<AlertTO> getAlerts() {
        return mapAlerts(alertRepo.findAll());
    }

    private String getUser() {
        return USERS.get(RANDOM.nextInt(USERS.size()));
    }

    private AlertCreatedEvent createdEvent(Alert alert) {
        return new AlertCreatedEvent(alert.getUser(), alert.getId(), alert.getExpression().toTO(), alert.isActive());
    }

    private List<AlertTO> mapAlerts(List<Alert> alerts) {
        return alerts.stream()
                .map(alert -> new AlertTO(alert.getId(), alert.getUser(), alert.getExpression().toTO(), alert.isActive()))
                .toList();
    }
}
