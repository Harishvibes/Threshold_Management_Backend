package com.example.thresholdalert.dto.auth;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** Body of POST /api/auth/login. */
public record LoginRequest(
        @Schema(description = "Registered email address", example = "ravi@alertsystem.test")
        @NotBlank(message = "Email is required")
        @Email(message = "Enter a valid email")
        String email,

        @Schema(description = "Account password", example = "Ravi@12345")
        @NotBlank(message = "Password is required")
        String password
) {
}
