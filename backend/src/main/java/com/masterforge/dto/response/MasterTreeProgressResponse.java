package com.masterforge.dto.response;

import com.masterforge.enums.SkillProgressStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.util.List;

@Schema(description = "Progress calculated by the backend for the authenticated member.")
public record MasterTreeProgressResponse(
        Long masterTreeId,
        int totalSkills,
        int earnedSkillCount,
        BigDecimal progressPercentage,
        List<Long> earnedSkillIds,
        List<Long> availableSkillIds,
        List<Long> lockedSkillIds,
        Long finalMasterSkillId,
        SkillProgressStatus finalMasterSkillStatus,
        List<SkillProgressItemResponse> skills) { }
