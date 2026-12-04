package com.masterforge.dto.request;

import com.masterforge.validation.AtLeastOneCorrectOption;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

@AtLeastOneCorrectOption
@Schema(description = "One ordered question with exactly four answer options and at least one correct option.")
public record QuestionRequest(
        @NotBlank @Size(max = 5000) @Schema(description = "Required question text (maximum 5000 characters).", example = "Which are Java primitive types?") String content,
        @Min(1) @Schema(description = "Positive display order, unique within the Quiz.", example = "1", minimum = "1") int order,
        @NotNull @Size(min = 4, max = 4) @Schema(description = "Exactly four options, with at least one marked correct.") List<@NotNull @Valid AnswerOptionRequest> options) { }
