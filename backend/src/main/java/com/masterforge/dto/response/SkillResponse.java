package com.masterforge.dto.response;

import com.masterforge.enums.Difficulty;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

@Schema(description = "Skill details in a MasterTree roadmap.")
public record SkillResponse(
        Long id,
        Long masterTreeId,
        String title,
        String description,
        Difficulty difficulty,
        int xpReward,
        int position,
        boolean finalMasterSkill,
        Instant createdAt,
        Instant updatedAt) { }
