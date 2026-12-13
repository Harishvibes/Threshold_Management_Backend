package com.example.thresholdalert.dto.threshold;

import com.example.thresholdalert.dto.common.UserRefDto;

import java.time.Instant;

/** Threshold rule view returned by threshold endpoints. */
public record ThresholdResponse(
        String id,
        String metricName,
        String unit,
        Double minValue,
        Double maxValue,
        Boolean active,
        UserRefDto createdBy,
        Instant createdAt,
        Instant updatedAt
) {
}
