package com.masterforge.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Experience summary derived from the XP rewards of earned skills.")
public record ProfileXpResponse(
        @Schema(description = "Total XP earned from all completed skills.", example = "250")
        long totalXp,
        @Schema(description = "Current level, starting at 1. Every 100 XP increases the level by one.", example = "3")
        int level,
        @Schema(description = "XP earned inside the current level.", example = "50")
        int xpIntoLevel,
        @Schema(description = "XP required to reach the next level.", example = "100")
        int xpForNextLevel,
        @Schema(description = "Progress inside the current level as a percentage.", example = "50")
        int levelProgressPercentage) { }
