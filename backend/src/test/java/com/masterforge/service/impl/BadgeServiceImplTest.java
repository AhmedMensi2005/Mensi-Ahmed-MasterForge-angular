package com.masterforge.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.masterforge.entity.Badge;
import com.masterforge.entity.LearningClass;
import com.masterforge.entity.MasterTree;
import com.masterforge.entity.Skill;
import com.masterforge.entity.User;
import com.masterforge.entity.UserBadge;
import com.masterforge.enums.Difficulty;
import com.masterforge.enums.Visibility;
import com.masterforge.repository.UserBadgeRepository;
import com.masterforge.repository.UserRepository;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class BadgeServiceImplTest {

    @Mock private UserRepository userRepository;
    @Mock private UserBadgeRepository userBadgeRepository;

    private BadgeServiceImpl service;
    private User member;

    @BeforeEach
    void setUp() {
        service = new BadgeServiceImpl(userRepository, userBadgeRepository);
        member = new User("Test", "Member", "member", "member@example.com", "hash");
        ReflectionTestUtils.setField(member, "id", 2L);
    }

    @Test
    void returnsOnlyBadgesEarnedByTheAuthenticatedUser() {
        Badge badge = badge(80L);
        UserBadge earned = new UserBadge(member, badge);
        ReflectionTestUtils.setField(earned, "id", 90L);
        ReflectionTestUtils.setField(earned, "earnedAt", Instant.parse("2026-12-05T10:00:00Z"));
        when(userRepository.findByEmailIgnoreCase(member.getEmail())).thenReturn(Optional.of(member));
        when(userBadgeRepository.findAllByUserIdOrderByEarnedAtDescIdDesc(2L)).thenReturn(List.of(earned));

        var results = service.listMyBadges(member.getEmail());

        assertEquals(1, results.size());
        var result = results.get(0);
        assertEquals(80L, result.badgeId());
        assertEquals("Algorithms Master", result.name());
        assertEquals(30L, result.masterSkillId());
        assertEquals("Algorithms", result.masterSkillTitle());
        assertEquals(Instant.parse("2026-12-05T10:00:00Z"), result.earnedAt());
        verify(userBadgeRepository).findAllByUserIdOrderByEarnedAtDescIdDesc(2L);
    }

    @Test
    void returnsAnEmptyListWhenTheUserHasNoEarnedBadges() {
        when(userRepository.findByEmailIgnoreCase(member.getEmail())).thenReturn(Optional.of(member));
        when(userBadgeRepository.findAllByUserIdOrderByEarnedAtDescIdDesc(2L)).thenReturn(List.of());

        assertEquals(List.of(), service.listMyBadges(member.getEmail()));
    }

    @Test
    void doesNotQueryBadgeAwardsWhenTheAuthenticatedUserCannotBeResolved() {
        when(userRepository.findByEmailIgnoreCase(member.getEmail())).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.listMyBadges(member.getEmail()));

        assertEquals(401, exception.getStatusCode().value());
        verify(userBadgeRepository, never()).findAllByUserIdOrderByEarnedAtDescIdDesc(2L);
    }

    private Badge badge(Long badgeId) {
        User owner = new User("Class", "Owner", "owner", "owner@example.com", "hash");
        LearningClass learningClass = new LearningClass(owner, "Algorithms", null,
                Visibility.PRIVATE, "MF7K9P2X");
        MasterTree tree = new MasterTree(learningClass, owner, "Algorithms Roadmap", null,
                null, Visibility.PRIVATE);
        Skill finalSkill = new Skill(tree, "Algorithms", "Master algorithms", Difficulty.ADVANCED,
                100, 5, true);
        ReflectionTestUtils.setField(finalSkill, "id", 30L);
        Badge badge = new Badge(finalSkill, "Algorithms Master", "Completed the roadmap.");
        ReflectionTestUtils.setField(badge, "id", badgeId);
        return badge;
    }
}
