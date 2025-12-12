package de.ertjon.alertmanager.service;

import de.ertjon.alertmanager.controller.CreateAlertRequest;
import de.ertjon.alertmanager.model.Alert;
import de.ertjon.alertmanager.repo.AlertRepo;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Random;

@Service
public class AlertService {
    private static final List<String> USERS = List.of("user1", "user2", "user3");
    private static final Random RANDOM = new Random();

    private final AlertRepo alertRepo;

    public AlertService(AlertRepo alertRepo) {
        this.alertRepo = alertRepo;
    }

    public void createAlert(CreateAlertRequest alertRequest) {
        Alert alert = alertRequest.toAlert();
        alert.setUser(getUser());
        alertRepo.save(alert);
    }

    private String getUser() {
        return USERS.get(RANDOM.nextInt(USERS.size()));
    }
}
