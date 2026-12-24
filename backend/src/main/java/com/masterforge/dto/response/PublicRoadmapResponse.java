package com.masterforge.dto.response;

import com.masterforge.enums.RoadmapCompletionStatus;
import com.masterforge.enums.Visibility;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

@Schema(description = "Summary of a public learning path shown in the General Master catalog.")
public record PublicRoadmapResponse(
        @Schema(description = "MasterTree ID.", example = "8")
        Long id,
        @Schema(description = "Class that owns the roadmap.", example = "5")
        Long classId,
        @Schema(description = "Roadmap title.", example = "Modern Frontend Development")
        String title,
        @Schema(description = "Roadmap description.", example = "Build accessible, responsive web interfaces.")
        String description,
        @Schema(description = "Optional icon URL.", nullable = true)
        String iconUrl,
        @Schema(description = "Roadmap visibility.", example = "PUBLIC")
        Visibility visibility,
        @Schema(description = "Number of skills in the roadmap.", example = "5")
        long skillCount,
        @Schema(description = "Number of skills earned by the authenticated user.", example = "2")
        long earnedSkillCount,
        @Schema(description = "Completion percentage for the authenticated user.", example = "40.00")
        BigDecimal progressPercentage,
        @Schema(description = "Completion status for the authenticated user.", example = "IN_PROGRESS")
        RoadmapCompletionStatus progressStatus) { }
