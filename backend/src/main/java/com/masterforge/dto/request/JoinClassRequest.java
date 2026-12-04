package com.masterforge.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "The class code shared by its owner. User identity comes from the access token.")
public record JoinClassRequest(
        @NotBlank @Size(max = 32) @Schema(example = "MF7K9P2X") String joinCode) {
}
