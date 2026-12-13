package com.example.thresholdalert.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

/** Body of POST /api/auth/refresh. */
public record RefreshRequest(
        @Schema(description = "Valid refresh JWT issued during login or registration", example = "eyJhbGciOiJIUzI1NiJ9...")
        @NotBlank(message = "Refresh token is required")
        String refreshToken
) {
}
