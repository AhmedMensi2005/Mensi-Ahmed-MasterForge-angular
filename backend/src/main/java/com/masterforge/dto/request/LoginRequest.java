package com.masterforge.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Credentials used to sign in.")
public record LoginRequest(
        @NotBlank @Email @Size(max = 254) @Schema(example = "alex@example.com") String email,
        @NotBlank @Schema(writeOnly = true) String password) {
}
