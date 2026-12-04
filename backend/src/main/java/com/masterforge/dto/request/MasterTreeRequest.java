package com.masterforge.dto.request;

import com.masterforge.enums.Visibility;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "MasterTree details. Its class and creator are assigned by the server.")
public record MasterTreeRequest(
        @NotBlank @Size(max = 150) @Schema(example = "Angular Fundamentals") String title,
        @Size(max = 5000) @Schema(example = "A learning path from components to routing.") String description,
        @Size(max = 2048) @Schema(example = "https://example.com/angular.svg") String iconUrl,
        @NotNull @Schema(example = "PRIVATE") Visibility visibility) { }
