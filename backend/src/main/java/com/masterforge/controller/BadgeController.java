package com.masterforge.controller;

import com.masterforge.dto.response.EarnedBadgeResponse;
import com.masterforge.service.BadgeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/badges")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Badges", description = "Retrieve earned badges for the authenticated learner.")
public class BadgeController {

    private final BadgeService badgeService;

    public BadgeController(BadgeService badgeService) {
        this.badgeService = badgeService;
    }

    @GetMapping("/me")
    @Operation(summary = "List my earned badges", description = "Returns only badges recorded as earned by the authenticated user, newest first.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "List of earned badges, including an empty list when none have been earned."),
        @ApiResponse(responseCode = "401", description = "Authentication is required.")
    })
    public List<EarnedBadgeResponse> listMine(Authentication authentication) {
        return badgeService.listMyBadges(authentication.getName());
    }
}
