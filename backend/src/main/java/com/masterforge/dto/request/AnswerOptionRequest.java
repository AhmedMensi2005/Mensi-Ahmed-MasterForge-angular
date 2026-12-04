package com.masterforge.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "An ordered answer option and whether it is correct for the owner-facing editor.")
public record AnswerOptionRequest(
        @NotBlank @Size(max = 1000) @Schema(description = "Required option text (maximum 1000 characters).", example = "int") String content,
        @Min(1) @Schema(description = "Positive display order, unique within the question.", example = "1", minimum = "1") int order,
        @NotNull @Schema(description = "Whether the option is correct. Multiple options may be correct.", example = "true") Boolean isCorrect) { }
