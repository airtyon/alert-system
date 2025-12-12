package de.ertjon.alertmanager.service;

import de.ertjon.alertmanager.controller.CreateAlertRequest;
import de.ertjon.alertmanager.repo.AlertRepo;
import org.springframework.stereotype.Service;

@Service
public class AlertService {
    private final AlertRepo alertRepo;

    public AlertService(AlertRepo alertRepo) {
        this.alertRepo = alertRepo;
    }

    public void createAlert(CreateAlertRequest alert) {
        alertRepo.save(alert.toAlert());
    }
}
