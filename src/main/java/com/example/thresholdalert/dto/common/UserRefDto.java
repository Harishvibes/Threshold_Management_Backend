package com.example.thresholdalert.dto.common;

/** Safe user reference returned inside threshold, value, and alert responses. */
public record UserRefDto(
        String userId,
        String name
) {
}
