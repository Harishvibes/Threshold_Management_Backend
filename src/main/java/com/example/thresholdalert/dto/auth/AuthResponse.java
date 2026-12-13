package com.example.thresholdalert.dto.auth;

/** Response returned by register, login, and refresh endpoints. */
public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long accessTokenExpiresInSeconds,
        UserResponse user
) {
}
