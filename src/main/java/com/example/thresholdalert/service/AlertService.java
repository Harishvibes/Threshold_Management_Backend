package com.example.thresholdalert.service;

import com.example.thresholdalert.dto.alert.AlertResponse;
import com.example.thresholdalert.mapper.DtoMapper;
import com.example.thresholdalert.model.Alert;
import com.example.thresholdalert.model.enums.AlertType;
import com.example.thresholdalert.repository.AlertRepository;
import com.example.thresholdalert.security.CustomUserDetailsService;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

@Service
public class AlertService {

    private final AlertRepository alertRepository;

    public AlertService(AlertRepository alertRepository) {
        this.alertRepository = alertRepository;
    }

    public List<AlertResponse> getMyAlerts(CustomUserDetailsService.UserPrincipal operator, AlertType alertType) {
        List<Alert> alerts = alertType == null
                ? alertRepository.findBySubmittedByUserIdOrderByCreatedAtDesc(operator.getId())
                : alertRepository.findBySubmittedByUserIdAndAlertTypeOrderByCreatedAtDesc(operator.getId(), alertType);
        return alerts.stream().map(DtoMapper::alert).toList();
    }

    public List<AlertResponse> getAllAlerts(AlertType alertType, String metricName) {
        List<Alert> alerts = alertType == null
                ? alertRepository.findAllByOrderByCreatedAtDesc()
                : alertRepository.findByAlertTypeOrderByCreatedAtDesc(alertType);

        if (metricName != null && !metricName.isBlank()) {
            String normalizedMetric = metricName.trim().toUpperCase(Locale.ROOT);
            alerts = alerts.stream()
                    .filter(a -> normalizedMetric.equals(a.getMetricName()))
                    .toList();
        }
        return alerts.stream().map(DtoMapper::alert).toList();
    }
}
