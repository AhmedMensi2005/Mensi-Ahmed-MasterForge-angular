package com.masterforge.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

@Schema(description = "Public user profile. Password data is never returned.")
public record UserResponse(
        Long id,
        String name,
        String lastName,
        String username,
        String email,
        Instant createdAt) {
}
