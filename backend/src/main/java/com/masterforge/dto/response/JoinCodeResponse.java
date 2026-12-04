package com.masterforge.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "The active invitation code for a class owned by the authenticated user.")
public record JoinCodeResponse(@Schema(example = "MF7K9P2X") String joinCode) {
}
