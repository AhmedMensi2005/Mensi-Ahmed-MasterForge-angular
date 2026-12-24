package com.masterforge.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Aggregated learning counts for the authenticated user's profile.")
public record ProfileStatsResponse(
        @Schema(description = "Number of skills earned by passing QCM attempts.", example = "2")
        long earnedSkills,
        @Schema(description = "Number of badges earned by the user.", example = "1")
        long badgesEarned,
        @Schema(description = "Number of classes the user has joined as a member.", example = "2")
        long classesJoined) { }
