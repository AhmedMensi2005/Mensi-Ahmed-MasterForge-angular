package com.masterforge.controller;

import com.masterforge.dto.request.ChangePasswordRequest;
import com.masterforge.dto.request.UpdateProfileRequest;
import com.masterforge.dto.response.ProfileOverviewResponse;
import com.masterforge.dto.response.UserResponse;
import com.masterforge.service.ProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/profile")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Profile", description = "Profile overview, learning KPIs, settings and password management.")
public class ProfileController {

    private final ProfileService profileService;

    public ProfileController(ProfileService profileService) {
        this.profileService = profileService;
    }

    @GetMapping("/me")
    @Operation(summary = "Get my profile overview",
            description = "Returns the authenticated user's profile, real learning KPIs, XP level progression derived from earned skills, and earned badges.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Profile overview with stats, XP progression and badges."),
        @ApiResponse(responseCode = "401", description = "Authentication is required.")
    })
    public ProfileOverviewResponse getMyProfile(Authentication authentication) {
        return profileService.getMyProfile(authentication.getName());
    }

    @PatchMapping("/me")
    @Operation(summary = "Update my profile details",
            description = "Updates the authenticated user's first name, last name and username. Email remains the sign-in address.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Profile details updated."),
        @ApiResponse(responseCode = "400", description = "Request fields failed validation."),
        @ApiResponse(responseCode = "401", description = "Authentication is required."),
        @ApiResponse(responseCode = "409", description = "Username is already taken.")
    })
    public UserResponse updateMyProfile(Authentication authentication,
            @Valid @RequestBody UpdateProfileRequest request) {
        return profileService.updateMyProfile(authentication.getName(), request);
    }

    @PatchMapping("/me/password")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Change my password",
            description = "Verifies the current password and replaces it with a new password. The new password must be different from the current one.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Password updated."),
        @ApiResponse(responseCode = "400", description = "Current password is incorrect, new password is invalid or unchanged."),
        @ApiResponse(responseCode = "401", description = "Authentication is required.")
    })
    public void changeMyPassword(Authentication authentication,
            @Valid @RequestBody ChangePasswordRequest request) {
        profileService.changeMyPassword(authentication.getName(), request);
    }
}
