package com.example.thresholdalert.service;

import com.example.thresholdalert.dto.value.MonitoredValueResponse;
import com.example.thresholdalert.dto.value.SubmitValueRequest;
import com.example.thresholdalert.exception.BadRequestException;
import com.example.thresholdalert.mapper.DtoMapper;
import com.example.thresholdalert.model.Alert;
import com.example.thresholdalert.model.MonitoredValue;
import com.example.thresholdalert.model.Threshold;
import com.example.thresholdalert.model.UserRef;
import com.example.thresholdalert.model.enums.AlertType;
import com.example.thresholdalert.model.enums.ValueStatus;
import com.example.thresholdalert.repository.AlertRepository;
import com.example.thresholdalert.repository.MonitoredValueRepository;
import com.example.thresholdalert.repository.ThresholdRepository;
import com.example.thresholdalert.security.CustomUserDetailsService;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Locale;

@Service
public class ValueService {

    private final ThresholdRepository thresholdRepository;
    private final MonitoredValueRepository monitoredValueRepository;
    private final AlertRepository alertRepository;

    public ValueService(ThresholdRepository thresholdRepository,
                        MonitoredValueRepository monitoredValueRepository,
                        AlertRepository alertRepository) {
        this.thresholdRepository = thresholdRepository;
        this.monitoredValueRepository = monitoredValueRepository;
        this.alertRepository = alertRepository;
    }

    public MonitoredValueResponse submitValue(SubmitValueRequest request,
                                            CustomUserDetailsService.UserPrincipal operator) {
        if (!Double.isFinite(request.value())) {
            throw new BadRequestException("Submitted value must be a finite number");
        }

        String metricName = request.metricName().trim().toUpperCase(Locale.ROOT);

        // Always load the active threshold rule from MongoDB; reject with 400 and save nothing if absent.
        Threshold threshold = thresholdRepository.findByMetricNameAndActiveTrue(metricName)
                .orElseThrow(() -> new BadRequestException(
                        "No active threshold rule found for metric: " + metricName));

        double submitted = request.value();
        AlertType breachType = evaluateBreach(submitted, threshold.getMinValue(), threshold.getMaxValue());
        ValueStatus status = breachType == null ? ValueStatus.NORMAL : ValueStatus.ALERT;

        Instant now = Instant.now();
        UserRef submitter = new UserRef(operator.getId(), operator.getName());

        MonitoredValue mv = new MonitoredValue();
        mv.setMetricName(threshold.getMetricName());
        mv.setValue(submitted);
        mv.setThresholdId(threshold.getId());
        mv.setSubmittedBy(submitter);
        mv.setStatus(status);
        mv.setSubmittedAt(now);

        MonitoredValue savedValue = monitoredValueRepository.save(mv);

        if (breachType != null) {
            Alert alert = buildAlert(savedValue, threshold, breachType, submitter, now);
            alertRepository.save(alert);
        }

        return DtoMapper.monitoredValue(savedValue);
    }

    public List<MonitoredValueResponse> getMyValues(CustomUserDetailsService.UserPrincipal operator) {
        return monitoredValueRepository.findBySubmittedByUserIdOrderBySubmittedAtDesc(operator.getId())
                .stream()
                .map(DtoMapper::monitoredValue)
                .toList();
    }

    private AlertType evaluateBreach(double value, double minValue, double maxValue) {
        if (value < minValue) {
            return AlertType.BELOW_MIN;
        }
        if (value > maxValue) {
            return AlertType.ABOVE_MAX;
        }
        return null;
    }

    private Alert buildAlert(MonitoredValue savedValue,
                             Threshold threshold,
                             AlertType breachType,
                             UserRef submitter,
                             Instant createdAt) {
        double breachedLimit = breachType == AlertType.BELOW_MIN
                ? threshold.getMinValue()
                : threshold.getMaxValue();

        String comparison = breachType == AlertType.BELOW_MIN ? "below the minimum" : "above the maximum";
        String message = String.format(
                Locale.ROOT,
                "%s %s %s is %s of %s %s",
                threshold.getMetricName(),
                savedValue.getValue(),
                threshold.getUnit(),
                comparison,
                breachedLimit,
                threshold.getUnit()
        );

        Alert alert = new Alert();
        alert.setMonitoredValueId(savedValue.getId());
        alert.setThresholdId(threshold.getId());
        alert.setMetricName(threshold.getMetricName());
        alert.setSubmittedValue(savedValue.getValue());
        alert.setAlertType(breachType);
        alert.setBreachedLimit(breachedLimit);
        alert.setThresholdSnapshot(new Alert.ThresholdSnapshot(
                threshold.getMinValue(),
                threshold.getMaxValue(),
                threshold.getUnit()
        ));
        alert.setMessage(message);
        alert.setSubmittedBy(submitter);
        alert.setCreatedAt(createdAt);
        return alert;
    }
}
