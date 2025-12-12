package de.ertjon.alertmanager.repo;

import de.ertjon.alertmanager.model.Alert;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface AlertRepo extends MongoRepository<Alert, String> {
}
