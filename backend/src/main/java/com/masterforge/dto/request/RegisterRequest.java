package com.masterforge.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Information required to create a user account.")
public record RegisterRequest(
        @NotBlank @Size(max = 100) @Schema(example = "Alex") String name,
        @NotBlank @Size(max = 100) @Schema(example = "Morgan") String lastName,
        @NotBlank @Size(min = 3, max = 50) @Pattern(regexp = "^[A-Za-z0-9._-]+$")
                @Schema(example = "alexmorgan") String username,
        @NotBlank @Email @Size(max = 254) @Schema(example = "alex@example.com") String email,
        @NotBlank @Size(min = 8, max = 72) @Schema(writeOnly = true) String password) {
}
