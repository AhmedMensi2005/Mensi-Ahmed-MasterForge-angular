package com.masterforge.dto.response;

import com.masterforge.enums.SkillProgressStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "One skill and its learner-specific state in the roadmap.")
public record SkillProgressItemResponse(
        Long skillId,
        String title,
        String description,
        int position,
        boolean finalMasterSkill,
        SkillProgressStatus status,
        List<Long> prerequisiteSkillIds,
        List<Long> dependentSkillIds) { }
