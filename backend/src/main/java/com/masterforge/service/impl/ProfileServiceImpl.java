package com.masterforge.service.impl;

import com.masterforge.dto.request.ChangePasswordRequest;
import com.masterforge.dto.request.UpdateProfileRequest;
import com.masterforge.dto.response.EarnedBadgeResponse;
import com.masterforge.dto.response.ProfileOverviewResponse;
import com.masterforge.dto.response.ProfileStatsResponse;
import com.masterforge.dto.response.ProfileXpResponse;
import com.masterforge.dto.response.UserResponse;
import com.masterforge.entity.User;
import com.masterforge.repository.ClassEnrollmentRepository;
import com.masterforge.repository.UserRepository;
import com.masterforge.repository.UserSkillRepository;
import com.masterforge.service.BadgeService;
import com.masterforge.service.ProfileService;
import java.util.List;
import java.util.Locale;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class ProfileServiceImpl implements ProfileService {
    private static final int XP_PER_LEVEL = 100;

    private final UserRepository userRepository;
    private final UserSkillRepository userSkillRepository;
    private final ClassEnrollmentRepository classEnrollmentRepository;
    private final BadgeService badgeService;
    private final PasswordEncoder passwordEncoder;

    public ProfileServiceImpl(UserRepository userRepository, UserSkillRepository userSkillRepository,
            ClassEnrollmentRepository classEnrollmentRepository, BadgeService badgeService,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.userSkillRepository = userSkillRepository;
        this.classEnrollmentRepository = classEnrollmentRepository;
        this.badgeService = badgeService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional(readOnly = true)
    public ProfileOverviewResponse getMyProfile(String authenticatedEmail) {
        User user = currentUser(authenticatedEmail);
        List<EarnedBadgeResponse> badges = badgeService.listMyBadges(authenticatedEmail);
        long earnedSkills = userSkillRepository.countByUserId(user.getId());
        long totalXp = Math.max(0, userSkillRepository.sumEarnedXpByUserId(user.getId()));
        ProfileStatsResponse stats = new ProfileStatsResponse(
                earnedSkills, badges.size(), classEnrollmentRepository.countByUserId(user.getId()));
        return new ProfileOverviewResponse(toUserResponse(user), stats, toXpResponse(totalXp), badges);
    }

    @Override
    @Transactional
    public UserResponse updateMyProfile(String authenticatedEmail, UpdateProfileRequest request) {
        User user = currentUser(authenticatedEmail);
        String username = normalize(request.username());
        if (userRepository.existsByUsernameIgnoreCaseAndIdNot(username, user.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This username is already taken.");
        }
        user.updateProfile(request.name().trim(), request.lastName().trim(), username);
        return toUserResponse(userRepository.save(user));
    }

    @Override
    @Transactional
    public void changeMyPassword(String authenticatedEmail, ChangePasswordRequest request) {
        User user = currentUser(authenticatedEmail);
        if (!passwordEncoder.matches(request.currentPassword(), user.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Current password is incorrect.");
        }
        if (passwordEncoder.matches(request.newPassword(), user.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "New password must be different from the current password.");
        }
        user.updatePasswordHash(passwordEncoder.encode(request.newPassword()));
        userRepository.save(user);
    }

    private User currentUser(String authenticatedEmail) {
        return userRepository.findByEmailIgnoreCase(authenticatedEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authenticated user not found."));
    }

    private static ProfileXpResponse toXpResponse(long totalXp) {
        int level = Math.toIntExact(totalXp / XP_PER_LEVEL) + 1;
        int xpIntoLevel = (int) (totalXp % XP_PER_LEVEL);
        int progressPercentage = xpIntoLevel * 100 / XP_PER_LEVEL;
        return new ProfileXpResponse(totalXp, level, xpIntoLevel, XP_PER_LEVEL, progressPercentage);
    }

    private static UserResponse toUserResponse(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getLastName(), user.getUsername(),
                user.getEmail(), user.getCreatedAt());
    }

    private static String normalize(String value) {
        return value.trim().toLowerCase(Locale.ROOT);
    }
}
