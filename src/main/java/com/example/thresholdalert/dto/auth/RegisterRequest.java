package com.example.thresholdalert.dto.auth;

import com.example.thresholdalert.model.enums.Role;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Body of POST /api/auth/register. Defaults role to OPERATOR when omitted. */
public record RegisterRequest(
        @Schema(description = "Full display name", example = "Ravi Kumar")
        @NotBlank(message = "Name is required")
        @Size(max = 80, message = "Name must not exceed 80 characters")
        String name,

        @Schema(description = "Unique email address used to log in", example = "ravi@alertsystem.test")
        @NotBlank(message = "Email is required")
        @Email(message = "Enter a valid email")
        String email,

        @Schema(description = "Password (8 to 72 characters)", example = "Ravi@12345")
        @NotBlank(message = "Password is required")
        @Size(min = 8, max = 72, message = "Password must contain 8 to 72 characters")
        String password,

        @Schema(description = "User role (defaults to OPERATOR if omitted)", example = "OPERATOR", nullable = true)
        Role role,

        @Schema(description = "Required only when registering as ADMIN; must match ADMIN_REGISTRATION_KEY", example = "", nullable = true)
        String adminKey
) {
}
