package de.ertjon.alertmanager.repo;

import de.ertjon.alertmanager.model.Alert;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface AlertRepo extends MongoRepository<Alert, String> {
    List<Alert> findByActiveTrue();
}
