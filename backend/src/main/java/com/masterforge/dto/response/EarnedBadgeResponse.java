package com.masterforge.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

@Schema(description = "A badge actually earned by the authenticated user.")
public record EarnedBadgeResponse(
        Long badgeId,
        String name,
        String description,
        Long masterSkillId,
        String masterSkillTitle,
        Instant earnedAt) { }
