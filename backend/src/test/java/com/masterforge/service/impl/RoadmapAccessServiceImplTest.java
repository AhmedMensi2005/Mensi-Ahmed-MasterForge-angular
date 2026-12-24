package com.masterforge.service.impl;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import com.masterforge.entity.LearningClass;
import com.masterforge.entity.MasterTree;
import com.masterforge.entity.User;
import com.masterforge.enums.Visibility;
import com.masterforge.repository.ClassEnrollmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class RoadmapAccessServiceImplTest {

    @Mock private ClassEnrollmentRepository enrollmentRepository;

    private RoadmapAccessServiceImpl service;
    private User owner;
    private User learner;
    private MasterTree publicTreeInPublicClass;
    private MasterTree privateTreeInPublicClass;
    private MasterTree publicTreeInPrivateClass;
    private MasterTree privateTreeInPrivateClass;

    @BeforeEach
    void setUp() {
        service = new RoadmapAccessServiceImpl(enrollmentRepository);
        owner = new User("Class", "Owner", "owner", "owner@example.com", "hash");
        ReflectionTestUtils.setField(owner, "id", 1L);
        learner = new User("Test", "Learner", "learner", "learner@example.com", "hash");
        ReflectionTestUtils.setField(learner, "id", 2L);

        LearningClass publicClass = new LearningClass(owner, "MasterForge Library", null, Visibility.PUBLIC, "MFQ7K2X9");
        ReflectionTestUtils.setField(publicClass, "id", 10L);
        LearningClass privateClass = new LearningClass(owner, "Private Class", null, Visibility.PRIVATE, "MF7K9P2X");
        ReflectionTestUtils.setField(privateClass, "id", 11L);

        publicTreeInPublicClass = tree(publicClass, "Public path", Visibility.PUBLIC, 20L);
        privateTreeInPublicClass = tree(publicClass, "Private path", Visibility.PRIVATE, 21L);
        publicTreeInPrivateClass = tree(privateClass, "Owned public path", Visibility.PUBLIC, 22L);
        privateTreeInPrivateClass = tree(privateClass, "Private class path", Visibility.PRIVATE, 23L);
    }

    @Test
    void allowsEnrolledMembersOnPrivateClassRoadmaps() {
        when(enrollmentRepository.existsByUserIdAndLearningClassId(learner.getId(), 11L)).thenReturn(true);

        assertDoesNotThrow(() -> service.requireLearnerAccess(learner, privateTreeInPrivateClass, "Denied."));
    }

    @Test
    void allowsPublicRoadmapInPublicClassWithoutEnrollment() {
        when(enrollmentRepository.existsByUserIdAndLearningClassId(learner.getId(), 10L)).thenReturn(false);

        assertDoesNotThrow(() -> service.requireLearnerAccess(learner, publicTreeInPublicClass, "Denied."));
    }

    @Test
    void allowsPublicRoadmapInTheUsersOwnedClass() {
        when(enrollmentRepository.existsByUserIdAndLearningClassId(owner.getId(), 11L)).thenReturn(false);

        assertDoesNotThrow(() -> service.requireLearnerAccess(owner, publicTreeInPrivateClass, "Denied."));
    }

    @Test
    void deniesPrivateRoadmapInPublicClassWithoutEnrollment() {
        when(enrollmentRepository.existsByUserIdAndLearningClassId(learner.getId(), 10L)).thenReturn(false);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.requireLearnerAccess(learner, privateTreeInPublicClass, "Denied."));

        assertEquals(403, exception.getStatusCode().value());
        assertEquals("Denied.", exception.getReason());
    }

    @Test
    void deniesPublicRoadmapInAnotherUsersPrivateClass() {
        when(enrollmentRepository.existsByUserIdAndLearningClassId(learner.getId(), 11L)).thenReturn(false);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.requireLearnerAccess(learner, publicTreeInPrivateClass, "Denied."));

        assertEquals(403, exception.getStatusCode().value());
    }

    private static MasterTree tree(LearningClass learningClass, String title, Visibility visibility, Long id) {
        MasterTree tree = new MasterTree(learningClass, learningClass.getOwner(), title, null, null, visibility);
        ReflectionTestUtils.setField(tree, "id", id);
        return tree;
    }
}
