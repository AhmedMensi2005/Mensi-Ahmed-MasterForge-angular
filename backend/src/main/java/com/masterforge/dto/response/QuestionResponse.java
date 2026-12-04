package com.masterforge.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "A Quiz question and its ordered options for management.")
public record QuestionResponse(
        @Schema(description = "Question ID.", example = "81") Long id,
        @Schema(description = "Question text.", example = "Which of the following are Java primitive types?") String content,
        @Schema(description = "Display order within the Quiz.", example = "1", minimum = "1") int order,
        @Schema(description = "Options ordered by their display order.") List<AnswerOptionResponse> options) { }
