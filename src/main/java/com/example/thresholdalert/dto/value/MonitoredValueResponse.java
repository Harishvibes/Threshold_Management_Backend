package com.example.thresholdalert.dto.value;

import com.example.thresholdalert.dto.common.UserRefDto;
import com.example.thresholdalert.model.enums.ValueStatus;

import java.time.Instant;

/** Monitored value view returned by value endpoints. */
public record MonitoredValueResponse(
        String id,
        String metricName,
        Double value,
        String thresholdId,
        UserRefDto submittedBy,
        ValueStatus status,
        Instant submittedAt
) {
}
