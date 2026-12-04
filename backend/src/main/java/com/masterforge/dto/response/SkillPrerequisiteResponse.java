package com.masterforge.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

@Schema(description = "A prerequisite link: the skill requires the prerequisite skill.")
public record SkillPrerequisiteResponse(Long skillId, Long prerequisiteSkillId, Instant createdAt) { }
