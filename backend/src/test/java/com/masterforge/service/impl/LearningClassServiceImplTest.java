package com.masterforge.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.masterforge.dto.request.JoinClassRequest;
import com.masterforge.dto.request.LearningClassRequest;
import com.masterforge.dto.response.JoinCodeResponse;
import com.masterforge.dto.response.LearningClassResponse;
import com.masterforge.entity.ClassEnrollment;
import com.masterforge.entity.LearningClass;
import com.masterforge.entity.User;
import com.masterforge.enums.Visibility;
import com.masterforge.mapper.LearningClassMapper;
import com.masterforge.repository.ClassEnrollmentRepository;
import com.masterforge.repository.LearningClassRepository;
import com.masterforge.repository.UserRepository;
import com.masterforge.service.ClassJoinCodeGenerator;
import org.hibernate.exception.ConstraintViolationException;
import java.util.List;
import java.util.Optional;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class LearningClassServiceImplTest {

    @Mock
    private LearningClassRepository learningClassRepository;

    @Mock
    private ClassEnrollmentRepository classEnrollmentRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ClassJoinCodeGenerator joinCodeGenerator;

    @Mock
    private LearningClassWriteTransactions writeTransactions;

    private LearningClassServiceImpl learningClassService;
    private User owner;
    private User member;
    private LearningClass learningClass;

    @BeforeEach
    void setUp() {
        learningClassService = new LearningClassServiceImpl(
                learningClassRepository,
                classEnrollmentRepository,
                userRepository,
                new LearningClassMapper(),
                joinCodeGenerator,
                writeTransactions);
        owner = user(1L, "owner@example.com");
        member = user(2L, "member@example.com");
        learningClass = new LearningClass(owner, "Angular", "Learn Angular", Visibility.PRIVATE, "MF7K9P2X");
        ReflectionTestUtils.setField(learningClass, "id", 10L);
    }

    @Test
    void createsOnlyOneOwnedClassAndReturnsTheGeneratedCode() {
        LearningClassRequest request = new LearningClassRequest("Angular", "Learn Angular", Visibility.PRIVATE);
        when(userRepository.findByEmailIgnoreCase(owner.getEmail())).thenReturn(Optional.of(owner));
        when(learningClassRepository.existsByOwnerId(owner.getId())).thenReturn(false);
        when(joinCodeGenerator.generate()).thenReturn("MF7K9P2X");
        when(writeTransactions.create(owner.getId(), request, "MF7K9P2X")).thenReturn(learningClass);

        LearningClassResponse response = learningClassService.create(request, owner.getEmail());

        assertEquals("MF7K9P2X", response.joinCode());
        assertEquals(owner.getId(), response.ownerId());
    }

    @Test
    void rejectsCreatingASecondOwnedClass() {
        LearningClassRequest request = new LearningClassRequest("Second", null, Visibility.PUBLIC);
        when(userRepository.findByEmailIgnoreCase(owner.getEmail())).thenReturn(Optional.of(owner));
        when(learningClassRepository.existsByOwnerId(owner.getId())).thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> learningClassService.create(request, owner.getEmail()));

        assertEquals(409, exception.getStatusCode().value());
        verify(writeTransactions, never()).create(any(), any(), any());
    }

    @Test
    void joinsWithTrimmedAndUppercasedCodeWithoutReturningTheCodeToTheMember() {
        when(userRepository.findByEmailIgnoreCase(member.getEmail())).thenReturn(Optional.of(member));
        when(learningClassRepository.findByJoinCodeIgnoreCase("MF7K9P2X")).thenReturn(Optional.of(learningClass));
        when(classEnrollmentRepository.existsByUserIdAndLearningClassId(member.getId(), learningClass.getId()))
                .thenReturn(false);

        LearningClassResponse response = learningClassService.join(
                new JoinClassRequest("  mf7k9p2x  "), member.getEmail());

        assertNull(response.joinCode());
        verify(classEnrollmentRepository).saveAndFlush(any(ClassEnrollment.class));
    }

    @Test
    void rejectsInvalidJoinCodeWithNotFound() {
        when(userRepository.findByEmailIgnoreCase(member.getEmail())).thenReturn(Optional.of(member));
        when(learningClassRepository.findByJoinCodeIgnoreCase("ABCDEFGH")).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> learningClassService.join(new JoinClassRequest("abcdefgh"), member.getEmail()));

        assertEquals(404, exception.getStatusCode().value());
    }

    @Test
    void rejectsMalformedJoinCodeBeforeLookingUpAClass() {
        when(userRepository.findByEmailIgnoreCase(member.getEmail())).thenReturn(Optional.of(member));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> learningClassService.join(new JoinClassRequest("MF-INVALID"), member.getEmail()));

        assertEquals(400, exception.getStatusCode().value());
        verify(learningClassRepository, never()).findByJoinCodeIgnoreCase(any());
    }

    @Test
    void preventsOwnerFromJoiningTheirOwnClass() {
        when(userRepository.findByEmailIgnoreCase(owner.getEmail())).thenReturn(Optional.of(owner));
        when(learningClassRepository.findByJoinCodeIgnoreCase("MF7K9P2X")).thenReturn(Optional.of(learningClass));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> learningClassService.join(new JoinClassRequest("MF7K9P2X"), owner.getEmail()));

        assertEquals(409, exception.getStatusCode().value());
        verify(classEnrollmentRepository, never()).saveAndFlush(any());
    }

    @Test
    void preventsDuplicateEnrollment() {
        when(userRepository.findByEmailIgnoreCase(member.getEmail())).thenReturn(Optional.of(member));
        when(learningClassRepository.findByJoinCodeIgnoreCase("MF7K9P2X")).thenReturn(Optional.of(learningClass));
        when(classEnrollmentRepository.existsByUserIdAndLearningClassId(member.getId(), learningClass.getId()))
                .thenReturn(true);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> learningClassService.join(new JoinClassRequest("MF7K9P2X"), member.getEmail()));

        assertEquals(409, exception.getStatusCode().value());
        verify(classEnrollmentRepository, never()).saveAndFlush(any());
    }

    @Test
    void mapsConcurrentDuplicateEnrollmentConstraintToConflict() {
        when(userRepository.findByEmailIgnoreCase(member.getEmail())).thenReturn(Optional.of(member));
        when(learningClassRepository.findByJoinCodeIgnoreCase("MF7K9P2X")).thenReturn(Optional.of(learningClass));
        when(classEnrollmentRepository.existsByUserIdAndLearningClassId(member.getId(), learningClass.getId()))
                .thenReturn(false);
        var databaseViolation = new ConstraintViolationException(
                "duplicate membership", null, "uk_class_enrollments_user_class");
        org.mockito.Mockito.doThrow(new DataIntegrityViolationException("duplicate membership", databaseViolation))
                .when(classEnrollmentRepository).saveAndFlush(any(ClassEnrollment.class));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> learningClassService.join(new JoinClassRequest("MF7K9P2X"), member.getEmail()));

        assertEquals(409, exception.getStatusCode().value());
    }

    @Test
    void listsOnlyClassesJoinedByTheAuthenticatedUserAndOmitsTheirJoinCodes() {
        when(userRepository.findByEmailIgnoreCase(member.getEmail())).thenReturn(Optional.of(member));
        when(learningClassRepository.findJoinedByUser(member.getId(), PageRequest.of(0, 20)))
                .thenReturn(new PageImpl<>(List.of(learningClass), PageRequest.of(0, 20), 1));

        var response = learningClassService.listJoined(member.getEmail(), PageRequest.of(0, 20));

        assertEquals(1, response.getTotalElements());
        assertEquals(learningClass.getId(), response.getContent().get(0).id());
        assertNull(response.getContent().get(0).joinCode());
    }

    @Test
    void allowsAnEnrolledMemberToViewJoinedClassDetailsWithoutTheJoinCode() {
        when(userRepository.findByEmailIgnoreCase(member.getEmail())).thenReturn(Optional.of(member));
        when(learningClassRepository.findById(learningClass.getId())).thenReturn(Optional.of(learningClass));
        when(classEnrollmentRepository.existsByUserIdAndLearningClassId(member.getId(), learningClass.getId()))
                .thenReturn(true);

        LearningClassResponse response = learningClassService.getById(learningClass.getId(), member.getEmail());

        assertEquals(learningClass.getId(), response.id());
        assertNull(response.joinCode());
    }

    @Test
    void blocksNonMembersFromPrivateClassDetails() {
        when(userRepository.findByEmailIgnoreCase(member.getEmail())).thenReturn(Optional.of(member));
        when(learningClassRepository.findById(learningClass.getId())).thenReturn(Optional.of(learningClass));
        when(classEnrollmentRepository.existsByUserIdAndLearningClassId(member.getId(), learningClass.getId()))
                .thenReturn(false);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> learningClassService.getById(learningClass.getId(), member.getEmail()));

        assertEquals(403, exception.getStatusCode().value());
    }

    @Test
    void letsAnEnrolledMemberViewClassMembers() {
        when(userRepository.findByEmailIgnoreCase(member.getEmail())).thenReturn(Optional.of(member));
        when(learningClassRepository.findById(learningClass.getId())).thenReturn(Optional.of(learningClass));
        when(classEnrollmentRepository.existsByUserIdAndLearningClassId(member.getId(), learningClass.getId()))
                .thenReturn(true);
        when(classEnrollmentRepository.findAllByLearningClassId(learningClass.getId(), PageRequest.of(0, 20)))
                .thenReturn(new PageImpl<>(List.of(new ClassEnrollment(member, learningClass)),
                        PageRequest.of(0, 20), 1));

        var response = learningClassService.listMembers(
                learningClass.getId(), member.getEmail(), PageRequest.of(0, 20));

        assertEquals(1, response.getTotalElements());
        assertEquals(member.getUsername(), response.getContent().get(0).username());
    }

    @Test
    void blocksNonMembersFromViewingClassMembersEvenWhenClassIsPublic() {
        learningClass.updateDetails("Angular", "Learn Angular", Visibility.PUBLIC);
        when(userRepository.findByEmailIgnoreCase(member.getEmail())).thenReturn(Optional.of(member));
        when(learningClassRepository.findById(learningClass.getId())).thenReturn(Optional.of(learningClass));
        when(classEnrollmentRepository.existsByUserIdAndLearningClassId(member.getId(), learningClass.getId()))
                .thenReturn(false);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> learningClassService.listMembers(
                        learningClass.getId(), member.getEmail(), PageRequest.of(0, 20)));

        assertEquals(403, exception.getStatusCode().value());
        verify(classEnrollmentRepository, never()).findAllByLearningClassId(any(), any());
    }

    @Test
    void allowsAMemberToLeaveAndReturnsNotFoundWhenTheyAreNotEnrolled() {
        when(userRepository.findByEmailIgnoreCase(member.getEmail())).thenReturn(Optional.of(member));
        when(learningClassRepository.findById(learningClass.getId())).thenReturn(Optional.of(learningClass));
        when(classEnrollmentRepository.deleteByUserIdAndLearningClassId(member.getId(), learningClass.getId()))
                .thenReturn(1L);

        learningClassService.leave(learningClass.getId(), member.getEmail());

        verify(classEnrollmentRepository).deleteByUserIdAndLearningClassId(member.getId(), learningClass.getId());
    }

    @Test
    void returnsNotFoundWhenLeavingAClassWithoutMembership() {
        when(userRepository.findByEmailIgnoreCase(member.getEmail())).thenReturn(Optional.of(member));
        when(learningClassRepository.findById(learningClass.getId())).thenReturn(Optional.of(learningClass));
        when(classEnrollmentRepository.deleteByUserIdAndLearningClassId(member.getId(), learningClass.getId()))
                .thenReturn(0L);

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> learningClassService.leave(learningClass.getId(), member.getEmail()));

        assertEquals(404, exception.getStatusCode().value());
    }

    @Test
    void onlyOwnerCanViewJoinCode() {
        when(userRepository.findByEmailIgnoreCase(member.getEmail())).thenReturn(Optional.of(member));
        when(learningClassRepository.findById(learningClass.getId())).thenReturn(Optional.of(learningClass));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> learningClassService.getJoinCode(learningClass.getId(), member.getEmail()));

        assertEquals(403, exception.getStatusCode().value());
    }

    @Test
    void ownerCanViewJoinCode() {
        when(userRepository.findByEmailIgnoreCase(owner.getEmail())).thenReturn(Optional.of(owner));
        when(learningClassRepository.findById(learningClass.getId())).thenReturn(Optional.of(learningClass));

        JoinCodeResponse response = learningClassService.getJoinCode(learningClass.getId(), owner.getEmail());

        assertEquals("MF7K9P2X", response.joinCode());
    }

    @Test
    void onlyOwnerCanRegenerateJoinCode() {
        when(userRepository.findByEmailIgnoreCase(member.getEmail())).thenReturn(Optional.of(member));
        when(learningClassRepository.findById(learningClass.getId())).thenReturn(Optional.of(learningClass));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> learningClassService.regenerateJoinCode(learningClass.getId(), member.getEmail()));

        assertEquals(403, exception.getStatusCode().value());
        verify(writeTransactions, never()).regenerateJoinCode(any(), any(), any());
    }

    @Test
    void regeneratingCodeDoesNotDeleteExistingMemberships() {
        when(userRepository.findByEmailIgnoreCase(owner.getEmail())).thenReturn(Optional.of(owner));
        when(learningClassRepository.findById(learningClass.getId())).thenReturn(Optional.of(learningClass));
        when(joinCodeGenerator.generate()).thenReturn("ABCDEFGH");
        LearningClass regenerated = new LearningClass(owner, "Angular", "Learn Angular", Visibility.PRIVATE, "ABCDEFGH");
        ReflectionTestUtils.setField(regenerated, "id", learningClass.getId());
        when(writeTransactions.regenerateJoinCode(learningClass.getId(), owner.getId(), "ABCDEFGH"))
                .thenReturn(regenerated);

        JoinCodeResponse response = learningClassService.regenerateJoinCode(learningClass.getId(), owner.getEmail());

        assertEquals("ABCDEFGH", response.joinCode());
        verify(classEnrollmentRepository, never()).deleteByUserIdAndLearningClassId(any(), any());
    }

    @Test
    void rejectsClassUpdateByNonOwner() {
        when(userRepository.findByEmailIgnoreCase(member.getEmail())).thenReturn(Optional.of(member));
        when(learningClassRepository.findById(learningClass.getId())).thenReturn(Optional.of(learningClass));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> learningClassService.update(learningClass.getId(),
                        new LearningClassRequest("Hacked", null, Visibility.PUBLIC), member.getEmail()));

        assertEquals(403, exception.getStatusCode().value());
        verify(writeTransactions, never()).update(any(), any(), any());
    }

    @Test
    void rejectsClassDeleteByNonOwner() {
        when(userRepository.findByEmailIgnoreCase(member.getEmail())).thenReturn(Optional.of(member));
        when(learningClassRepository.findById(learningClass.getId())).thenReturn(Optional.of(learningClass));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> learningClassService.delete(learningClass.getId(), member.getEmail()));

        assertEquals(403, exception.getStatusCode().value());
        verify(writeTransactions, never()).delete(any(), any());
    }

    private static User user(Long id, String email) {
        User user = new User("Test", "User", email.substring(0, email.indexOf('@')), email, "hash");
        ReflectionTestUtils.setField(user, "id", id);
        return user;
    }
}
