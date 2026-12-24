package com.masterforge.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.masterforge.dto.request.ChangePasswordRequest;
import com.masterforge.dto.request.UpdateProfileRequest;
import com.masterforge.dto.response.EarnedBadgeResponse;
import com.masterforge.entity.User;
import com.masterforge.repository.ClassEnrollmentRepository;
import com.masterforge.repository.UserRepository;
import com.masterforge.repository.UserSkillRepository;
import com.masterforge.service.BadgeService;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class ProfileServiceImplTest {

    @Mock private UserRepository userRepository;
    @Mock private UserSkillRepository userSkillRepository;
    @Mock private ClassEnrollmentRepository classEnrollmentRepository;
    @Mock private BadgeService badgeService;
    @Mock private PasswordEncoder passwordEncoder;

    private ProfileServiceImpl service;
    private User user;

    @BeforeEach
    void setUp() {
        service = new ProfileServiceImpl(userRepository, userSkillRepository, classEnrollmentRepository,
                badgeService, passwordEncoder);
        user = new User("Alex", "Morgan", "alexmorgan", "alex@example.com", "bcrypt-hash");
        ReflectionTestUtils.setField(user, "id", 7L);
    }

    @Test
    void returnsProfileOverviewWithKpisXpLevelAndBadges() {
        List<EarnedBadgeResponse> badges = List.of(new EarnedBadgeResponse(
                3L, "Spring Boot Master", "Completed Java roadmap", 11L, "Spring Boot Master", Instant.EPOCH));
        when(userRepository.findByEmailIgnoreCase("alex@example.com")).thenReturn(Optional.of(user));
        when(badgeService.listMyBadges("alex@example.com")).thenReturn(badges);
        when(userSkillRepository.countByUserId(7L)).thenReturn(2L);
        when(userSkillRepository.sumEarnedXpByUserId(7L)).thenReturn(250L);
        when(classEnrollmentRepository.countByUserId(7L)).thenReturn(2L);

        var overview = service.getMyProfile("alex@example.com");

        assertEquals(7L, overview.user().id());
        assertEquals("Alex", overview.user().name());
        assertEquals(2L, overview.stats().earnedSkills());
        assertEquals(1L, overview.stats().badgesEarned());
        assertEquals(2L, overview.stats().classesJoined());
        assertEquals(250L, overview.xp().totalXp());
        assertEquals(3, overview.xp().level());
        assertEquals(50, overview.xp().xpIntoLevel());
        assertEquals(100, overview.xp().xpForNextLevel());
        assertEquals(50, overview.xp().levelProgressPercentage());
        assertSame(badges, overview.badges());
    }

    @Test
    void updatesProfileAndNormalizesUsername() {
        when(userRepository.findByEmailIgnoreCase("alex@example.com")).thenReturn(Optional.of(user));
        when(userRepository.existsByUsernameIgnoreCaseAndIdNot("alex.new", 7L)).thenReturn(false);
        when(userRepository.save(user)).thenReturn(user);

        var response = service.updateMyProfile("alex@example.com",
                new UpdateProfileRequest("  Alexander ", " Morgan ", "Alex.New"));

        assertEquals("Alexander", response.name());
        assertEquals("Morgan", response.lastName());
        assertEquals("alex.new", response.username());
        assertEquals("alex.new", user.getUsername());
        assertEquals("Alexander", user.getName());
    }

    @Test
    void rejectsDuplicateUsernameWhenUpdatingProfile() {
        when(userRepository.findByEmailIgnoreCase("alex@example.com")).thenReturn(Optional.of(user));
        when(userRepository.existsByUsernameIgnoreCaseAndIdNot("taken", 7L)).thenReturn(true);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.updateMyProfile("alex@example.com",
                        new UpdateProfileRequest("Alex", "Morgan", "Taken")));

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        assertEquals("alexmorgan", user.getUsername());
        verify(userRepository, never()).save(user);
    }

    @Test
    void changesPasswordAfterVerifyingCurrentPassword() {
        when(userRepository.findByEmailIgnoreCase("alex@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("current-pass", "bcrypt-hash")).thenReturn(true);
        when(passwordEncoder.matches("new-password", "bcrypt-hash")).thenReturn(false);
        when(passwordEncoder.encode("new-password")).thenReturn("new-bcrypt-hash");

        service.changeMyPassword("alex@example.com", new ChangePasswordRequest("current-pass", "new-password"));

        assertEquals("new-bcrypt-hash", user.getPasswordHash());
        verify(userRepository).save(user);
    }

    @Test
    void rejectsWrongCurrentPassword() {
        when(userRepository.findByEmailIgnoreCase("alex@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrong-pass", "bcrypt-hash")).thenReturn(false);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.changeMyPassword("alex@example.com",
                        new ChangePasswordRequest("wrong-pass", "new-password")));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("bcrypt-hash", user.getPasswordHash());
        verify(userRepository, never()).save(user);
    }

    @Test
    void rejectsReusingCurrentPassword() {
        when(userRepository.findByEmailIgnoreCase("alex@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("current-pass", "bcrypt-hash")).thenReturn(true);
        when(passwordEncoder.matches("current-pass", "bcrypt-hash")).thenReturn(true);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.changeMyPassword("alex@example.com",
                        new ChangePasswordRequest("current-pass", "current-pass")));

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        assertEquals("bcrypt-hash", user.getPasswordHash());
        verify(userRepository, never()).save(user);
    }
}
