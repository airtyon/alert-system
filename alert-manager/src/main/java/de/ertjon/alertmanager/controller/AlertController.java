package de.ertjon.alertmanager.controller;

import de.ertjon.alertmanager.service.AlertService;
import de.ertjon.alertmanager.to.AlertTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;
import static org.springframework.http.ResponseEntity.ok;

@RestController
@RequestMapping("/alerts")
public class AlertController {

    private final AlertService alertService;

    public AlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    @PostMapping
    public ResponseEntity<String> createAlert(@RequestBody CreateAlertRequest alert) {
        try {
            alertService.createAlert(alert);
            return new ResponseEntity<>("OK", HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), INTERNAL_SERVER_ERROR);
        }
    }

    @PostMapping("batch")
    public ResponseEntity<String> createAlerts(@RequestBody List<CreateAlertRequest> alertRequests) {
        try {
            alertService.createAlerts(alertRequests);
            return new ResponseEntity<>("OK", HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), INTERNAL_SERVER_ERROR);
        }
    }

    @GetMapping
    public ResponseEntity<List<AlertTO>> getAllAlerts() {
        return ok(alertService.getAlerts());
    }

    @PutMapping("{id}")
    public ResponseEntity<AlertTO> setAlert(@PathVariable String id, @RequestBody UpdateAlertRequest updateAlertRequest) {
        return ok(alertService.updateAlert(id, updateAlertRequest));
    }

    @DeleteMapping("{id}")
    public ResponseEntity<AlertTO> deleteAlert(@PathVariable String id) {
        return ok(alertService.deleteAlert(id));
    }
}
