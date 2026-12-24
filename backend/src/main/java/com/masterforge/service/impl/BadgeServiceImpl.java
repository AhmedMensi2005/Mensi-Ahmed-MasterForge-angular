package com.masterforge.service.impl;

import com.masterforge.dto.response.EarnedBadgeResponse;
import com.masterforge.entity.Badge;
import com.masterforge.entity.Skill;
import com.masterforge.entity.User;
import com.masterforge.entity.UserBadge;
import com.masterforge.repository.UserBadgeRepository;
import com.masterforge.repository.UserRepository;
import com.masterforge.service.BadgeService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class BadgeServiceImpl implements BadgeService {

    private final UserRepository userRepository;
    private final UserBadgeRepository userBadgeRepository;

    public BadgeServiceImpl(UserRepository userRepository, UserBadgeRepository userBadgeRepository) {
        this.userRepository = userRepository;
        this.userBadgeRepository = userBadgeRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public List<EarnedBadgeResponse> listMyBadges(String authenticatedEmail) {
        User user = userRepository.findByEmailIgnoreCase(authenticatedEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authenticated user not found."));
        return userBadgeRepository.findAllByUserIdOrderByEarnedAtDescIdDesc(user.getId()).stream()
                .map(BadgeServiceImpl::toResponse)
                .toList();
    }

    private static EarnedBadgeResponse toResponse(UserBadge userBadge) {
        Badge badge = userBadge.getBadge();
        Skill masterSkill = badge.getMasterSkill();
        return new EarnedBadgeResponse(badge.getId(), badge.getName(), badge.getDescription(),
                masterSkill.getId(), masterSkill.getTitle(), userBadge.getEarnedAt());
    }
}
