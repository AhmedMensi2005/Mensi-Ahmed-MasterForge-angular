package com.masterforge.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "Profile overview containing account details, learning KPIs, XP progression and earned badges.")
public record ProfileOverviewResponse(
        UserResponse user,
        ProfileStatsResponse stats,
        ProfileXpResponse xp,
        List<EarnedBadgeResponse> badges) { }
