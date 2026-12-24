package com.masterforge.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.masterforge.dto.request.SkillRequest;
import com.masterforge.entity.LearningClass;
import com.masterforge.entity.MasterTree;
import com.masterforge.entity.Skill;
import com.masterforge.entity.SkillPrerequisite;
import com.masterforge.entity.User;
import com.masterforge.enums.Difficulty;
import com.masterforge.enums.Visibility;
import com.masterforge.mapper.SkillMapper;
import com.masterforge.mapper.SkillPrerequisiteMapper;
import com.masterforge.repository.ClassEnrollmentRepository;
import com.masterforge.repository.MasterTreeRepository;
import com.masterforge.repository.SkillRepository;
import com.masterforge.repository.SkillPrerequisiteRepository;
import com.masterforge.repository.UserRepository;
import java.util.Optional;
import java.util.List;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class SkillServiceImplTest {
    @Mock private SkillRepository skillRepository;
    @Mock private SkillPrerequisiteRepository prerequisiteRepository;
    @Mock private MasterTreeRepository treeRepository;
    @Mock private ClassEnrollmentRepository enrollmentRepository;
    @Mock private UserRepository userRepository;

    private SkillServiceImpl service;
    private User owner;
    private User member;
    private LearningClass learningClass;
    private MasterTree tree;

    @BeforeEach
    void setUp() {
        service = new SkillServiceImpl(skillRepository, treeRepository, enrollmentRepository, userRepository,
                new SkillMapper(), prerequisiteRepository, new SkillPrerequisiteMapper());
        owner = user(1L, "owner@example.com");
        member = user(2L, "member@example.com");
        learningClass = new LearningClass(owner, "Angular", null, Visibility.PRIVATE, "MF7K9P2X");
        ReflectionTestUtils.setField(learningClass, "id", 10L);
        tree = new MasterTree(learningClass, owner, "Angular Roadmap", null, null, Visibility.PRIVATE);
        ReflectionTestUtils.setField(tree, "id", 20L);
    }

    @Test
    void createsASkillForTheClassOwner() {
        when(userRepository.findByEmailIgnoreCase(owner.getEmail())).thenReturn(Optional.of(owner));
        when(treeRepository.findByIdForUpdate(20L)).thenReturn(Optional.of(tree));
        when(skillRepository.findFirstByMasterTreeIdAndFinalMasterSkillTrue(20L)).thenReturn(Optional.empty());
        when(skillRepository.saveAndFlush(any(Skill.class))).thenAnswer(invocation -> {
            Skill created = invocation.getArgument(0);
            ReflectionTestUtils.setField(created, "id", 30L);
            return created;
        });

        var response = service.create(20L, request("Components", 1, false), owner.getEmail());

        assertEquals(30L, response.id());
        assertEquals(20L, response.masterTreeId());
        assertEquals(1, response.position());
    }

    @Test
    void rejectsCreatingSkillForATreeOwnedByAnotherUser() {
        when(userRepository.findByEmailIgnoreCase(member.getEmail())).thenReturn(Optional.of(member));
        when(treeRepository.findByIdForUpdate(20L)).thenReturn(Optional.of(tree));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.create(20L, request("Components", 1, false), member.getEmail()));

        assertEquals(403, exception.getStatusCode().value());
        verify(skillRepository, never()).saveAndFlush(any());
    }

    @Test
    void rejectsSecondFinalSkillInOneTree() {
        when(userRepository.findByEmailIgnoreCase(owner.getEmail())).thenReturn(Optional.of(owner));
        when(treeRepository.findByIdForUpdate(20L)).thenReturn(Optional.of(tree));
        when(skillRepository.existsByMasterTreeIdAndFinalMasterSkillTrue(20L)).thenReturn(true);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.create(20L, request("Final", 2, true), owner.getEmail()));

        assertEquals(409, exception.getStatusCode().value());
        verify(skillRepository, never()).saveAndFlush(any());
    }

    @Test
    void finalSkillMustHaveTheHighestPosition() {
        when(userRepository.findByEmailIgnoreCase(owner.getEmail())).thenReturn(Optional.of(owner));
        when(treeRepository.findByIdForUpdate(20L)).thenReturn(Optional.of(tree));
        when(skillRepository.existsByMasterTreeIdAndFinalMasterSkillTrue(20L)).thenReturn(false);
        when(skillRepository.existsByMasterTreeIdAndPositionGreaterThan(20L, 1)).thenReturn(true);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.create(20L, request("Final", 1, true), owner.getEmail()));

        assertEquals(409, exception.getStatusCode().value());
        verify(skillRepository, never()).saveAndFlush(any());
    }

    @Test
    void classMemberCanReadSkillsInTheirPrivateClass() {
        Skill skill = new Skill(tree, "Mastery", null, Difficulty.BEGINNER, 50, 1, true);
        ReflectionTestUtils.setField(skill, "id", 30L);
        when(userRepository.findByEmailIgnoreCase(member.getEmail())).thenReturn(Optional.of(member));
        when(skillRepository.findById(30L)).thenReturn(Optional.of(skill));
        when(enrollmentRepository.existsByUserIdAndLearningClassId(member.getId(), 10L)).thenReturn(true);

        var response = service.getById(30L, member.getEmail());

        assertEquals("Mastery", response.title());
        assertTrue(response.finalMasterSkill());
    }

    @Test
    void classMemberCanListTheRoadmapInPositionOrder() {
        Skill first = skill(30L, "Foundations", 1, false);
        Skill finalSkill = skill(31L, "Mastery", 2, true);
        Pageable pageable = PageRequest.of(0, 20);
        when(userRepository.findByEmailIgnoreCase(member.getEmail())).thenReturn(Optional.of(member));
        when(treeRepository.findById(20L)).thenReturn(Optional.of(tree));
        when(enrollmentRepository.existsByUserIdAndLearningClassId(member.getId(), 10L)).thenReturn(true);
        when(skillRepository.findAllByMasterTreeIdOrderByPositionAsc(20L, pageable))
                .thenReturn(new PageImpl<>(List.of(first, finalSkill), pageable, 2));

        var response = service.listByMasterTree(20L, member.getEmail(), pageable);

        assertEquals(List.of("Foundations", "Mastery"),
                response.getContent().stream().map(item -> item.title()).toList());
        assertTrue(response.getContent().get(1).finalMasterSkill());
    }

    @Test
    void classMemberCanReadPrerequisitesAndDependentsForTheRoadmap() {
        Skill target = skill(30L, "Components", 2, false);
        Skill prerequisite = skill(31L, "Foundations", 1, false);
        SkillPrerequisite link = new SkillPrerequisite(target, prerequisite);
        Pageable pageable = PageRequest.of(0, 20);
        when(userRepository.findByEmailIgnoreCase(member.getEmail())).thenReturn(Optional.of(member));
        when(skillRepository.findById(30L)).thenReturn(Optional.of(target));
        when(skillRepository.findById(31L)).thenReturn(Optional.of(prerequisite));
        when(enrollmentRepository.existsByUserIdAndLearningClassId(member.getId(), 10L)).thenReturn(true);
        when(prerequisiteRepository.findAllBySkillIdOrderByPrerequisiteSkillPositionAsc(30L, pageable))
                .thenReturn(new PageImpl<>(List.of(link), pageable, 1));
        when(prerequisiteRepository.findAllByPrerequisiteSkillIdOrderBySkillPositionAsc(31L, pageable))
                .thenReturn(new PageImpl<>(List.of(link), pageable, 1));

        var prerequisites = service.listPrerequisites(30L, member.getEmail(), pageable);
        var dependents = service.listDependents(31L, member.getEmail(), pageable);

        assertEquals("Foundations", prerequisites.getContent().get(0).title());
        assertEquals("Components", dependents.getContent().get(0).title());
    }

    @Test
    void nonMemberCannotReadPrerequisitesInAPrivateClass() {
        Skill target = skill(30L, "Components", 2, false);
        Pageable pageable = PageRequest.of(0, 20);
        when(userRepository.findByEmailIgnoreCase(member.getEmail())).thenReturn(Optional.of(member));
        when(skillRepository.findById(30L)).thenReturn(Optional.of(target));
        when(enrollmentRepository.existsByUserIdAndLearningClassId(member.getId(), 10L)).thenReturn(false);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.listPrerequisites(30L, member.getEmail(), pageable));

        assertEquals(403, exception.getStatusCode().value());
        verify(prerequisiteRepository, never())
                .findAllBySkillIdOrderByPrerequisiteSkillPositionAsc(30L, pageable);
    }

    @Test
    void updatesSkillDetailsWithoutChangingItsMasterTree() {
        Skill skill = new Skill(tree, "Old title", null, Difficulty.BEGINNER, 10, 1, false);
        ReflectionTestUtils.setField(skill, "id", 30L);
        when(userRepository.findByEmailIgnoreCase(owner.getEmail())).thenReturn(Optional.of(owner));
        when(skillRepository.findMasterTreeIdById(30L)).thenReturn(Optional.of(20L));
        when(skillRepository.findById(30L)).thenReturn(Optional.of(skill));
        when(treeRepository.findByIdForUpdate(20L)).thenReturn(Optional.of(tree));
        when(skillRepository.saveAndFlush(skill)).thenReturn(skill);

        var response = service.update(30L, request("Updated title", 1, false), owner.getEmail());

        assertEquals("Updated title", response.title());
        assertEquals(20L, response.masterTreeId());
    }

    @Test
    void deletesSkillForClassOwner() {
        Skill skill = new Skill(tree, "Components", null, Difficulty.BEGINNER, 10, 1, false);
        ReflectionTestUtils.setField(skill, "id", 30L);
        when(userRepository.findByEmailIgnoreCase(owner.getEmail())).thenReturn(Optional.of(owner));
        when(skillRepository.findMasterTreeIdById(30L)).thenReturn(Optional.of(20L));
        when(skillRepository.findById(30L)).thenReturn(Optional.of(skill));
        when(treeRepository.findByIdForUpdate(20L)).thenReturn(Optional.of(tree));
        when(prerequisiteRepository.findAllByMasterTreeId(20L)).thenReturn(List.of());

        service.delete(30L, owner.getEmail());

        verify(prerequisiteRepository).deleteAll(List.of());
        verify(prerequisiteRepository).flush();
        verify(skillRepository).delete(skill);
        verify(skillRepository).flush();
    }

    @Test
    void returnsConflictWhenSkillStillHasLearnerData() {
        Skill skill = new Skill(tree, "Components", null, Difficulty.BEGINNER, 10, 1, false);
        ReflectionTestUtils.setField(skill, "id", 30L);
        when(userRepository.findByEmailIgnoreCase(owner.getEmail())).thenReturn(Optional.of(owner));
        when(skillRepository.findMasterTreeIdById(30L)).thenReturn(Optional.of(20L));
        when(skillRepository.findById(30L)).thenReturn(Optional.of(skill));
        when(treeRepository.findByIdForUpdate(20L)).thenReturn(Optional.of(tree));
        when(prerequisiteRepository.findAllByMasterTreeId(20L)).thenReturn(List.of());
        org.mockito.Mockito.doThrow(new org.springframework.dao.DataIntegrityViolationException("fk_skill"))
                .when(skillRepository).flush();

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.delete(30L, owner.getEmail()));

        assertEquals(409, exception.getStatusCode().value());
        assertTrue(exception.getReason().contains("cannot be deleted"));
    }

    @Test
    void deletingSkillTransfersAllPrerequisitesToItsDependentsWithoutDuplicateLinks() {
        Skill foundation = skill(29L, "Foundations", 1, false);
        Skill practice = skill(28L, "Practice", 2, false);
        Skill selected = skill(30L, "Intermediate", 2, false);
        Skill firstDependent = skill(31L, "Advanced", 3, false);
        Skill finalDependent = skill(32L, "Mastery", 4, true);
        List<SkillPrerequisite> links = List.of(
                new SkillPrerequisite(selected, foundation),
                new SkillPrerequisite(selected, practice),
                new SkillPrerequisite(firstDependent, selected),
                new SkillPrerequisite(firstDependent, foundation),
                new SkillPrerequisite(finalDependent, selected));
        when(userRepository.findByEmailIgnoreCase(owner.getEmail())).thenReturn(Optional.of(owner));
        when(skillRepository.findMasterTreeIdById(30L)).thenReturn(Optional.of(20L));
        when(skillRepository.findById(30L)).thenReturn(Optional.of(selected));
        when(treeRepository.findByIdForUpdate(20L)).thenReturn(Optional.of(tree));
        when(prerequisiteRepository.findAllByMasterTreeId(20L)).thenReturn(links);

        service.delete(30L, owner.getEmail());

        verify(prerequisiteRepository).saveAllAndFlush(argThat((Iterable<SkillPrerequisite> saved) -> {
            List<String> actual = new ArrayList<>();
            saved.forEach(link -> actual.add(link.getSkill().getId() + ":" + link.getPrerequisiteSkill().getId()));
            return actual.size() == 3 && new HashSet<>(actual).equals(Set.of("31:28", "32:29", "32:28"));
        }));
        var deletionOrder = inOrder(prerequisiteRepository, skillRepository);
        deletionOrder.verify(prerequisiteRepository).deleteAll(argThat((Iterable<SkillPrerequisite> removed) -> {
            int count = 0;
            for (SkillPrerequisite link : removed) {
                if (link.getSkill().getId().equals(30L) || link.getPrerequisiteSkill().getId().equals(30L)) count++;
            }
            return count == 4;
        }));
        deletionOrder.verify(prerequisiteRepository).flush();
        deletionOrder.verify(prerequisiteRepository).saveAllAndFlush(any());
        deletionOrder.verify(skillRepository).delete(selected);
        deletionOrder.verify(skillRepository).flush();
    }

    @Test
    void addsPrerequisiteInTheSameTree() {
        Skill skill = skill(30L, "Advanced", 2, false);
        Skill prerequisite = skill(31L, "Basics", 1, false);
        stubPrerequisiteSkills(owner, skill, prerequisite);
        when(prerequisiteRepository.existsBySkillIdAndPrerequisiteSkillId(30L, 31L)).thenReturn(false);
        when(prerequisiteRepository.findAllByMasterTreeId(20L)).thenReturn(List.of());
        when(prerequisiteRepository.saveAndFlush(any(SkillPrerequisite.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.addPrerequisite(30L, 31L, owner.getEmail());

        assertEquals(30L, response.skillId());
        assertEquals(31L, response.prerequisiteSkillId());
    }

    @Test
    void rejectsCrossTreePrerequisite() {
        when(userRepository.findByEmailIgnoreCase(owner.getEmail())).thenReturn(Optional.of(owner));
        when(skillRepository.findMasterTreeIdById(30L)).thenReturn(Optional.of(20L));
        when(skillRepository.findMasterTreeIdById(40L)).thenReturn(Optional.of(21L));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.addPrerequisite(30L, 40L, owner.getEmail()));

        assertEquals(409, exception.getStatusCode().value());
        verify(prerequisiteRepository, never()).saveAndFlush(any());
    }

    @Test
    void rejectsSelfPrerequisite() {
        Skill skill = skill(30L, "Skill", 1, false);
        when(userRepository.findByEmailIgnoreCase(owner.getEmail())).thenReturn(Optional.of(owner));
        when(skillRepository.findMasterTreeIdById(30L)).thenReturn(Optional.of(20L));
        when(treeRepository.findByIdForUpdate(20L)).thenReturn(Optional.of(tree));
        when(skillRepository.findById(30L)).thenReturn(Optional.of(skill));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.addPrerequisite(30L, 30L, owner.getEmail()));

        assertEquals(409, exception.getStatusCode().value());
        verify(prerequisiteRepository, never()).saveAndFlush(any());
    }

    @Test
    void rejectsCircularDependency() {
        Skill skill = skill(30L, "Advanced", 2, false);
        Skill prerequisite = skill(31L, "Basics", 1, false);
        SkillPrerequisite reverseLink = new SkillPrerequisite(prerequisite, skill);
        stubPrerequisiteSkills(owner, skill, prerequisite);
        when(prerequisiteRepository.existsBySkillIdAndPrerequisiteSkillId(30L, 31L)).thenReturn(false);
        when(prerequisiteRepository.findAllByMasterTreeId(20L)).thenReturn(List.of(reverseLink));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.addPrerequisite(30L, 31L, owner.getEmail()));

        assertEquals(409, exception.getStatusCode().value());
        verify(prerequisiteRepository, never()).saveAndFlush(any());
    }

    @Test
    void rejectsDuplicatePrerequisite() {
        Skill skill = skill(30L, "Advanced", 2, false);
        Skill prerequisite = skill(31L, "Basics", 1, false);
        stubPrerequisiteSkills(owner, skill, prerequisite);
        when(prerequisiteRepository.existsBySkillIdAndPrerequisiteSkillId(30L, 31L)).thenReturn(true);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.addPrerequisite(30L, 31L, owner.getEmail()));

        assertEquals(409, exception.getStatusCode().value());
    }

    @Test
    void rejectsUsingFinalSkillAsAnotherSkillsPrerequisite() {
        Skill skill = skill(30L, "Advanced", 1, false);
        Skill finalSkill = skill(31L, "Mastery", 2, true);
        stubPrerequisiteSkills(owner, skill, finalSkill);
        when(prerequisiteRepository.existsBySkillIdAndPrerequisiteSkillId(30L, 31L)).thenReturn(false);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.addPrerequisite(30L, 31L, owner.getEmail()));

        assertEquals(409, exception.getStatusCode().value());
        verify(prerequisiteRepository, never()).saveAndFlush(any());
    }

    @Test
    void finalSkillMustDependOnEveryRoadmapSkill() {
        Skill foundation = skill(30L, "Foundations", 1, false);
        Skill finalSkill = skill(31L, "Mastery", 4, true);
        Skill sideSkill = skill(32L, "Side Skill", 2, false);
        Skill sidePrerequisite = skill(33L, "Side Foundation", 1, false);
        SkillPrerequisite finalLink = new SkillPrerequisite(finalSkill, foundation);
        stubPrerequisiteSkills(owner, sideSkill, sidePrerequisite);
        when(prerequisiteRepository.existsBySkillIdAndPrerequisiteSkillId(32L, 33L)).thenReturn(false);
        when(prerequisiteRepository.findAllByMasterTreeId(20L)).thenReturn(List.of(finalLink));
        when(skillRepository.findFirstByMasterTreeIdAndFinalMasterSkillTrue(20L)).thenReturn(Optional.of(finalSkill));
        when(skillRepository.findAllByMasterTreeIdOrderByPositionAsc(20L, Pageable.unpaged()))
                .thenReturn(new PageImpl<>(List.of(foundation, sideSkill, sidePrerequisite, finalSkill)));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.addPrerequisite(32L, 33L, owner.getEmail()));

        assertEquals(409, exception.getStatusCode().value());
        verify(prerequisiteRepository, never()).saveAndFlush(any());
    }

    @Test
    void allowsPrerequisiteThatConnectsEverySkillToTheFinalSkill() {
        Skill foundation = skill(30L, "Foundations", 1, false);
        Skill finalSkill = skill(31L, "Mastery", 2, true);
        stubPrerequisiteSkills(owner, finalSkill, foundation);
        when(prerequisiteRepository.existsBySkillIdAndPrerequisiteSkillId(31L, 30L)).thenReturn(false);
        when(prerequisiteRepository.findAllByMasterTreeId(20L)).thenReturn(List.of());
        when(skillRepository.findFirstByMasterTreeIdAndFinalMasterSkillTrue(20L)).thenReturn(Optional.of(finalSkill));
        when(skillRepository.findAllByMasterTreeIdOrderByPositionAsc(20L, Pageable.unpaged()))
                .thenReturn(new PageImpl<>(List.of(foundation, finalSkill)));
        when(prerequisiteRepository.saveAndFlush(any(SkillPrerequisite.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.addPrerequisite(31L, 30L, owner.getEmail());

        assertEquals(31L, response.skillId());
        assertEquals(30L, response.prerequisiteSkillId());
    }

    @Test
    void preventsRemovingALinkRequiredToReachFinalSkill() {
        Skill skill = skill(30L, "Foundations", 1, false);
        Skill finalSkill = skill(31L, "Mastery", 2, true);
        SkillPrerequisite link = new SkillPrerequisite(finalSkill, skill);
        when(userRepository.findByEmailIgnoreCase(owner.getEmail())).thenReturn(Optional.of(owner));
        when(skillRepository.findMasterTreeIdById(31L)).thenReturn(Optional.of(20L));
        when(skillRepository.findMasterTreeIdById(30L)).thenReturn(Optional.of(20L));
        when(treeRepository.findByIdForUpdate(20L)).thenReturn(Optional.of(tree));
        when(prerequisiteRepository.findBySkillIdAndPrerequisiteSkillId(31L, 30L)).thenReturn(Optional.of(link));
        when(prerequisiteRepository.findAllByMasterTreeId(20L)).thenReturn(List.of(link));
        when(skillRepository.findFirstByMasterTreeIdAndFinalMasterSkillTrue(20L)).thenReturn(Optional.of(finalSkill));
        when(skillRepository.findAllByMasterTreeIdOrderByPositionAsc(20L, Pageable.unpaged()))
                .thenReturn(new PageImpl<>(List.of(skill, finalSkill)));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.removePrerequisite(31L, 30L, owner.getEmail()));

        assertEquals(409, exception.getStatusCode().value());
        verify(prerequisiteRepository, never()).delete(link);
    }

    @Test
    void nonMemberCannotListSkillsInAPrivateClass() {
        Pageable pageable = PageRequest.of(0, 20);
        when(userRepository.findByEmailIgnoreCase(member.getEmail())).thenReturn(Optional.of(member));
        when(treeRepository.findById(20L)).thenReturn(Optional.of(tree));
        when(enrollmentRepository.existsByUserIdAndLearningClassId(member.getId(), 10L)).thenReturn(false);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.listByMasterTree(20L, member.getEmail(), pageable));

        assertEquals(403, exception.getStatusCode().value());
        verify(skillRepository, never()).findAllByMasterTreeIdOrderByPositionAsc(20L, pageable);
    }

    @Test
    void nonMemberCannotReadAPrivateSkill() {
        Skill skill = skill(30L, "Mastery", 1, true);
        when(userRepository.findByEmailIgnoreCase(member.getEmail())).thenReturn(Optional.of(member));
        when(skillRepository.findById(30L)).thenReturn(Optional.of(skill));
        when(enrollmentRepository.existsByUserIdAndLearningClassId(member.getId(), 10L)).thenReturn(false);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.getById(30L, member.getEmail()));

        assertEquals(403, exception.getStatusCode().value());
    }

    @Test
    void rejectsSkillUpdateByNonOwner() {
        Skill skill = skill(30L, "Old title", 1, false);
        when(userRepository.findByEmailIgnoreCase(member.getEmail())).thenReturn(Optional.of(member));
        when(skillRepository.findMasterTreeIdById(30L)).thenReturn(Optional.of(20L));
        when(treeRepository.findByIdForUpdate(20L)).thenReturn(Optional.of(tree));
        when(skillRepository.findById(30L)).thenReturn(Optional.of(skill));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.update(30L, request("Hacked", 1, false), member.getEmail()));

        assertEquals(403, exception.getStatusCode().value());
        verify(skillRepository, never()).saveAndFlush(any());
    }

    @Test
    void rejectsSkillDeleteByNonOwner() {
        Skill skill = skill(30L, "Components", 1, false);
        when(userRepository.findByEmailIgnoreCase(member.getEmail())).thenReturn(Optional.of(member));
        when(skillRepository.findMasterTreeIdById(30L)).thenReturn(Optional.of(20L));
        when(treeRepository.findByIdForUpdate(20L)).thenReturn(Optional.of(tree));
        when(skillRepository.findById(30L)).thenReturn(Optional.of(skill));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.delete(30L, member.getEmail()));

        assertEquals(403, exception.getStatusCode().value());
        verify(skillRepository, never()).delete(any(Skill.class));
    }

    @Test
    void rejectsAddingPrerequisiteByNonOwner() {
        Skill skill = skill(30L, "Advanced", 2, false);
        Skill prerequisite = skill(31L, "Basics", 1, false);
        stubPrerequisiteSkills(member, skill, prerequisite);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.addPrerequisite(30L, 31L, member.getEmail()));

        assertEquals(403, exception.getStatusCode().value());
        verify(prerequisiteRepository, never()).saveAndFlush(any(SkillPrerequisite.class));
    }

    @Test
    void rejectsRemovingPrerequisiteByNonOwner() {
        when(userRepository.findByEmailIgnoreCase(member.getEmail())).thenReturn(Optional.of(member));
        when(skillRepository.findMasterTreeIdById(30L)).thenReturn(Optional.of(20L));
        when(skillRepository.findMasterTreeIdById(31L)).thenReturn(Optional.of(20L));
        when(treeRepository.findByIdForUpdate(20L)).thenReturn(Optional.of(tree));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.removePrerequisite(30L, 31L, member.getEmail()));

        assertEquals(403, exception.getStatusCode().value());
        verify(prerequisiteRepository, never()).delete(any(SkillPrerequisite.class));
    }

    private static SkillRequest request(String title, int position, boolean isFinal) {
        return new SkillRequest(title, "Description", Difficulty.BEGINNER, 50, position, isFinal);
    }

    private void stubPrerequisiteSkills(User actingUser, Skill skill, Skill prerequisite) {
        when(userRepository.findByEmailIgnoreCase(actingUser.getEmail())).thenReturn(Optional.of(actingUser));
        when(skillRepository.findMasterTreeIdById(skill.getId())).thenReturn(Optional.of(20L));
        when(skillRepository.findMasterTreeIdById(prerequisite.getId())).thenReturn(Optional.of(20L));
        when(treeRepository.findByIdForUpdate(20L)).thenReturn(Optional.of(tree));
        when(skillRepository.findById(skill.getId())).thenReturn(Optional.of(skill));
        when(skillRepository.findById(prerequisite.getId())).thenReturn(Optional.of(prerequisite));
    }

    private Skill skill(Long id, String title, int position, boolean isFinal) {
        Skill skill = new Skill(tree, title, null, Difficulty.BEGINNER, 25, position, isFinal);
        ReflectionTestUtils.setField(skill, "id", id);
        return skill;
    }

    private static User user(Long id, String email) {
        User user = new User("Test", "User", "user" + id, email, "hash");
        ReflectionTestUtils.setField(user, "id", id);
        return user;
    }
}
