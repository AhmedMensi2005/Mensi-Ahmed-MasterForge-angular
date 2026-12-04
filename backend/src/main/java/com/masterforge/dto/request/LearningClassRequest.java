package com.masterforge.dto.request;

import com.masterforge.enums.Visibility;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Class details. Ownership and join code are assigned by the server.")
public record LearningClassRequest(
        @NotBlank @Size(max = 150) @Schema(example = "Advanced Angular") String name,
        @Size(max = 2000) @Schema(example = "Learn Angular step by step") String description,
        @NotNull @Schema(example = "PRIVATE") Visibility visibility) {
}
