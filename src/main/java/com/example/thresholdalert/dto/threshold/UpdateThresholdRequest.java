package com.example.thresholdalert.dto.threshold;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Body of PUT /api/thresholds/{id} (ADMIN only). */
public record UpdateThresholdRequest(
        @Schema(description = "Monitored metric identifier (normalized to uppercase)", example = "TEMPERATURE")
        @NotBlank(message = "Metric name is required")
        @Size(max = 60, message = "Metric name must not exceed 60 characters")
        String metricName,

        @Schema(description = "Display unit for the metric", example = "°C")
        @NotBlank(message = "Unit is required")
        @Size(max = 20, message = "Unit must not exceed 20 characters")
        String unit,

        @Schema(description = "Minimum allowed value (must be strictly less than maxValue)", example = "15.0")
        @NotNull(message = "Minimum value is required")
        Double minValue,

        @Schema(description = "Maximum allowed value (must be strictly greater than minValue)", example = "75.0")
        @NotNull(message = "Maximum value is required")
        Double maxValue,

        @Schema(description = "Optional active flag; if omitted, keeps existing state", example = "true", nullable = true)
        Boolean active
) {
}
