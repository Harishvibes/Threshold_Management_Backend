package com.example.thresholdalert.dto.alert;

/** Snapshot of threshold limits at the time an alert was generated. */
public record ThresholdSnapshotDto(
        Double minValue,
        Double maxValue,
        String unit
) {
}
