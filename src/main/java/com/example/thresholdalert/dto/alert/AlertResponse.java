package com.example.thresholdalert.dto.alert;

import com.example.thresholdalert.dto.common.UserRefDto;
import com.example.thresholdalert.model.enums.AlertType;

import java.time.Instant;

/** Alert view returned by GET /api/alerts and GET /api/alerts/my. */
public record AlertResponse(
        String id,
        String monitoredValueId,
        String thresholdId,
        String metricName,
        Double submittedValue,
        AlertType alertType,
        Double breachedLimit,
        ThresholdSnapshotDto thresholdSnapshot,
        String message,
        UserRefDto submittedBy,
        Instant createdAt
) {
}
