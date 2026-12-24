package com.masterforge.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Schema(description = "Updated public profile details for the authenticated user.")
public record UpdateProfileRequest(
        @NotBlank @Size(max = 100) @Schema(example = "Alex") String name,
        @NotBlank @Size(max = 100) @Schema(example = "Morgan") String lastName,
        @NotBlank @Size(min = 3, max = 50) @Pattern(regexp = "^[A-Za-z0-9._-]+$")
                @Schema(example = "alexmorgan") String username) { }
