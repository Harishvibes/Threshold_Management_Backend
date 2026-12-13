package com.example.thresholdalert.dto.value;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Body of POST /api/values (OPERATOR only). */
public record SubmitValueRequest(
        @Schema(description = "Metric name matching an active threshold rule", example = "TEMPERATURE")
        @NotBlank(message = "Metric name is required")
        @Size(max = 60, message = "Metric name must not exceed 60 characters")
        String metricName,

        @Schema(description = "Measured numeric reading", example = "95.0")
        @NotNull(message = "Value is required")
        Double value
) {
}
