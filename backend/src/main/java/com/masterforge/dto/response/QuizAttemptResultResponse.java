package com.masterforge.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.Instant;

@Schema(description = "Backend-calculated Quiz result and any newly or previously earned rewards.")
public record QuizAttemptResultResponse(
        Long attemptId,
        BigDecimal scorePercentage,
        int correctQuestions,
        int totalQuestions,
        boolean passed,
        boolean newSkillAwarded,
        Long earnedSkillId,
        Instant skillEarnedAt,
        boolean newBadgeAwarded,
        Long awardedBadgeId,
        Instant badgeEarnedAt) { }
