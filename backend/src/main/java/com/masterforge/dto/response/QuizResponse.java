package com.masterforge.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.List;

@Schema(description = "Full Quiz editing response for its class owner, including correct-answer flags.")
public record QuizResponse(
        @Schema(description = "Quiz ID.", example = "42") Long id,
        @Schema(description = "Associated Skill ID.", example = "12") Long skillId,
        @Schema(description = "Quiz title.", example = "Java Fundamentals QCM") String title,
        @Schema(description = "Optional Quiz description.", example = "Evaluate understanding of Java fundamentals.") String description,
        @Schema(description = "Questions ordered by their display order.") List<QuestionResponse> questions,
        @Schema(description = "Creation timestamp.", example = "2026-12-05T10:30:00Z") Instant createdAt,
        @Schema(description = "Last update timestamp.", example = "2026-12-05T10:30:00Z") Instant updatedAt) { }
