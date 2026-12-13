package com.example.thresholdalert.dto.auth;

import com.example.thresholdalert.model.enums.Role;

/** Safe user details included in AuthResponse without passwordHash. */
public record UserResponse(
        String id,
        String name,
        String email,
        Role role
) {
}
