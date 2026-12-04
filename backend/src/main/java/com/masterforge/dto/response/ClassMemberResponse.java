package com.masterforge.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

@Schema(description = "A class member's public profile and enrollment time.")
public record ClassMemberResponse(
        Long userId,
        String name,
        String lastName,
        String username,
        Instant joinedAt) {
}
