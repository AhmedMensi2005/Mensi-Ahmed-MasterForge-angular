package com.masterforge.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.Instant;

@Schema(description = "A learner's historical result for one Quiz attempt.")
public record QuizAttemptHistoryResponse(
        Long attemptId,
        Long quizId,
        String quizTitle,
        Long skillId,
        String skillTitle,
        BigDecimal scorePercentage,
        boolean passed,
        Instant submittedAt) { }
