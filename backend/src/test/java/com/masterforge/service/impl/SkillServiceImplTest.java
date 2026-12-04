package com.masterforge.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.masterforge.dto.request.SkillRequest;
import com.masterforge.entity.LearningClass;
import com.masterforge.entity.MasterTree;
import com.masterforge.entity.Skill;
import com.masterforge.entity.User;
import com.masterforge.enums.Difficulty;
import com.masterforge.enums.Visibility;
import com.masterforge.mapper.SkillMapper;
import com.masterforge.repository.ClassEnrollmentRepository;
import com.masterforge.repository.MasterTreeRepository;
import com.masterforge.repository.SkillRepository;
import com.masterforge.repository.UserRepository;
import java.util.Optional;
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
                new SkillMapper());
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
        Skill skill = new Skill(tree, "Components", null, Difficulty.BEGINNER, 50, 1, false);
        ReflectionTestUtils.setField(skill, "id", 30L);
        when(userRepository.findByEmailIgnoreCase(member.getEmail())).thenReturn(Optional.of(member));
        when(skillRepository.findById(30L)).thenReturn(Optional.of(skill));
        when(enrollmentRepository.existsByUserIdAndLearningClassId(member.getId(), 10L)).thenReturn(true);

        var response = service.getById(30L, member.getEmail());

        assertEquals("Components", response.title());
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

        service.delete(30L, owner.getEmail());

        verify(skillRepository).delete(skill);
        verify(skillRepository).flush();
    }

    private static SkillRequest request(String title, int position, boolean isFinal) {
        return new SkillRequest(title, "Description", Difficulty.BEGINNER, 50, position, isFinal);
    }

    private static User user(Long id, String email) {
        User user = new User("Test", "User", "user" + id, email, "hash");
        ReflectionTestUtils.setField(user, "id", id);
        return user;
    }
}
