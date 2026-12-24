package com.masterforge.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Password change request for the authenticated user.")
public record ChangePasswordRequest(
        @NotBlank @Schema(writeOnly = true, description = "Current password for verification.") String currentPassword,
        @NotBlank @Size(min = 8, max = 72)
                @Schema(writeOnly = true, description = "New password, between 8 and 72 characters.") String newPassword) { }
