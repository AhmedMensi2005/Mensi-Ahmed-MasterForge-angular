package com.masterforge.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Bearer access token and the signed-in user's public profile.")
public record AuthResponse(
        String accessToken,
        String tokenType,
        long expiresIn,
        UserResponse user) {
}
