package com.masterforge.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

@Schema(description = "Quiz content. The Skill is selected by the route and assigned by the server.")
public record CreateQuizRequest(
        @NotBlank @Size(max = 150) @Schema(description = "Required Quiz title (maximum 150 characters).", example = "Java Fundamentals QCM") String title,
        @Size(max = 5000) @Schema(description = "Optional Quiz description (maximum 5000 characters).", example = "Evaluate understanding of Java fundamentals.") String description,
        @NotNull @Size(min = 1) @Schema(description = "At least one question; each question contains exactly four options and at least one correct option.") List<@NotNull @Valid QuestionRequest> questions) { }
