package com.example.thresholdalert.repository;

import com.example.thresholdalert.model.Alert;
import com.example.thresholdalert.model.enums.AlertType;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface AlertRepository extends MongoRepository<Alert, String> {

    List<Alert> findBySubmittedByUserIdOrderByCreatedAtDesc(String userId);

    List<Alert> findBySubmittedByUserIdAndAlertTypeOrderByCreatedAtDesc(String userId, AlertType alertType);

    List<Alert> findAllByOrderByCreatedAtDesc();

    List<Alert> findByAlertTypeOrderByCreatedAtDesc(AlertType alertType);
}
