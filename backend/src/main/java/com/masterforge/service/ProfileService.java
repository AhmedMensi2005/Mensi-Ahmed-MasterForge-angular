package com.masterforge.service;

import com.masterforge.dto.request.ChangePasswordRequest;
import com.masterforge.dto.request.UpdateProfileRequest;
import com.masterforge.dto.response.ProfileOverviewResponse;
import com.masterforge.dto.response.UserResponse;

public interface ProfileService {
    ProfileOverviewResponse getMyProfile(String authenticatedEmail);

    UserResponse updateMyProfile(String authenticatedEmail, UpdateProfileRequest request);

    void changeMyPassword(String authenticatedEmail, ChangePasswordRequest request);
}
