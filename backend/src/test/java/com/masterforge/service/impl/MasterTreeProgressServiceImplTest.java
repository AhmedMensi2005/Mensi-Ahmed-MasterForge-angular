package com.masterforge.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.masterforge.entity.LearningClass;
import com.masterforge.entity.MasterTree;
import com.masterforge.entity.Skill;
import com.masterforge.entity.SkillPrerequisite;
import com.masterforge.entity.User;
import com.masterforge.enums.Difficulty;
import com.masterforge.enums.SkillProgressStatus;
import com.masterforge.enums.Visibility;
import com.masterforge.repository.MasterTreeRepository;
import com.masterforge.repository.SkillPrerequisiteRepository;
import com.masterforge.repository.SkillRepository;
import com.masterforge.repository.UserRepository;
import com.masterforge.repository.UserSkillRepository;
import com.masterforge.service.RoadmapAccessService;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class MasterTreeProgressServiceImplTest {

    @Mock private MasterTreeRepository masterTreeRepository;
    @Mock private UserRepository userRepository;
    @Mock private RoadmapAccessService roadmapAccessService;
    @Mock private SkillRepository skillRepository;
    @Mock private SkillPrerequisiteRepository prerequisiteRepository;
    @Mock private UserSkillRepository userSkillRepository;

    private MasterTreeProgressServiceImpl service;
    private User member;
    private MasterTree tree;

    @BeforeEach
    void setUp() {
        service = new MasterTreeProgressServiceImpl(masterTreeRepository, userRepository, roadmapAccessService,
                skillRepository, prerequisiteRepository, userSkillRepository);
        User owner = new User("Class", "Owner", "owner", "owner@example.com", "hash");
        ReflectionTestUtils.setField(owner, "id", 1L);
        member = new User("Test", "Member", "member", "member@example.com", "hash");
        ReflectionTestUtils.setField(member, "id", 2L);
        LearningClass learningClass = new LearningClass(owner, "Algorithms", null, Visibility.PRIVATE, "MF7K9P2X");
        ReflectionTestUtils.setField(learningClass, "id", 10L);
        tree = new MasterTree(learningClass, owner, "Algorithms Roadmap", null, null, Visibility.PRIVATE);
        ReflectionTestUtils.setField(tree, "id", 20L);
    }

    @Test
    void calculatesBranchingAndMultiplePrerequisiteStatesFromPersistedSkills() {
        Skill foundation = skill(30L, "Foundations", 1, false);
        Skill leftBranch = skill(31L, "Left branch", 2, false);
        Skill rightBranch = skill(32L, "Right branch", 3, false);
        Skill finalSkill = skill(33L, "Mastery", 4, true);
        List<Skill> skills = List.of(foundation, leftBranch, rightBranch, finalSkill);
        List<SkillPrerequisite> links = List.of(
                new SkillPrerequisite(leftBranch, foundation),
                new SkillPrerequisite(rightBranch, foundation),
                new SkillPrerequisite(finalSkill, leftBranch),
                new SkillPrerequisite(finalSkill, rightBranch));
        givenEnrolledMember(skills, links, Set.of(30L, 31L));

        var progress = service.getProgress(20L, member.getEmail());

        assertEquals(4, progress.totalSkills());
        assertEquals(2, progress.earnedSkillCount());
        assertEquals(new BigDecimal("50.00"), progress.progressPercentage());
        assertEquals(List.of(30L, 31L), progress.earnedSkillIds());
        assertEquals(List.of(32L), progress.availableSkillIds());
        assertEquals(List.of(33L), progress.lockedSkillIds());
        assertEquals(33L, progress.finalMasterSkillId());
        assertEquals(SkillProgressStatus.LOCKED, progress.finalMasterSkillStatus());
        assertEquals(List.of(31L, 32L), progress.skills().get(3).prerequisiteSkillIds());
        assertTrue(progress.skills().get(0).dependentSkillIds().containsAll(List.of(31L, 32L)));
        verify(userSkillRepository).findEarnedSkillIds(member.getId(), 20L);
    }

    @Test
    void makesFinalSkillAvailableWhenAllPrerequisitesAreEarned() {
        Skill foundation = skill(30L, "Foundations", 1, false);
        Skill finalSkill = skill(31L, "Mastery", 2, true);
        List<Skill> skills = List.of(foundation, finalSkill);
        List<SkillPrerequisite> links = List.of(new SkillPrerequisite(finalSkill, foundation));
        givenEnrolledMember(skills, links, Set.of(30L));

        var progress = service.getProgress(20L, member.getEmail());

        assertEquals(List.of(30L), progress.earnedSkillIds());
        assertEquals(List.of(31L), progress.availableSkillIds());
        assertEquals(SkillProgressStatus.AVAILABLE, progress.finalMasterSkillStatus());
        assertEquals(new BigDecimal("50.00"), progress.progressPercentage());
    }

    @Test
    void returnsZeroProgressForAnEmptyTree() {
        givenEnrolledMember(List.of(), List.of(), Set.of());

        var progress = service.getProgress(20L, member.getEmail());

        assertEquals(0, progress.totalSkills());
        assertEquals(0, progress.earnedSkillCount());
        assertEquals(new BigDecimal("0.00"), progress.progressPercentage());
        assertTrue(progress.skills().isEmpty());
        assertNull(progress.finalMasterSkillStatus());
    }

    @Test
    void makesAStartingSkillAvailableWhenItHasNoPrerequisites() {
        Skill startingSkill = skill(30L, "Getting started", 1, false);
        givenEnrolledMember(List.of(startingSkill), List.of(), Set.of());

        var progress = service.getProgress(20L, member.getEmail());

        assertEquals(List.of(30L), progress.availableSkillIds());
        assertEquals(new BigDecimal("0.00"), progress.progressPercentage());
    }

    @Test
    void keepsASkillLockedUntilItsPrerequisitesAreEarned() {
        Skill foundation = skill(30L, "Foundations", 1, false);
        Skill dependent = skill(31L, "Dependent", 2, false);
        givenEnrolledMember(List.of(foundation, dependent),
                List.of(new SkillPrerequisite(dependent, foundation)), Set.of());

        var progress = service.getProgress(20L, member.getEmail());

        assertEquals(List.of(30L), progress.availableSkillIds());
        assertEquals(List.of(31L), progress.lockedSkillIds());
    }

    @Test
    void preventsUsersWithoutLearnerAccessFromReadingProgress() {
        when(userRepository.findByEmailIgnoreCase(member.getEmail())).thenReturn(Optional.of(member));
        when(masterTreeRepository.findById(20L)).thenReturn(Optional.of(tree));
        doThrow(new ResponseStatusException(HttpStatus.FORBIDDEN, "Denied."))
                .when(roadmapAccessService).requireLearnerAccess(eq(member), eq(tree), anyString());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.getProgress(20L, member.getEmail()));

        assertEquals(403, exception.getStatusCode().value());
        verify(userSkillRepository, never()).findEarnedSkillIds(any(), any());
    }

    private void givenEnrolledMember(List<Skill> skills, List<SkillPrerequisite> links, Set<Long> earnedIds) {
        when(userRepository.findByEmailIgnoreCase(member.getEmail())).thenReturn(Optional.of(member));
        when(masterTreeRepository.findById(20L)).thenReturn(Optional.of(tree));
        when(skillRepository.findAllByMasterTreeIdOrderByPositionAsc(20L, Pageable.unpaged()))
                .thenReturn(new PageImpl<>(skills));
        when(userSkillRepository.findEarnedSkillIds(member.getId(), 20L)).thenReturn(earnedIds);
        when(prerequisiteRepository.findAllByMasterTreeId(20L)).thenReturn(links);
    }

    private Skill skill(Long id, String title, int position, boolean finalSkill) {
        Skill skill = new Skill(tree, title, null, Difficulty.BEGINNER, 10, position, finalSkill);
        ReflectionTestUtils.setField(skill, "id", id);
        return skill;
    }
}
