package com.masterforge.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.masterforge.dto.request.MasterTreeRequest;
import com.masterforge.entity.LearningClass;
import com.masterforge.entity.MasterTree;
import com.masterforge.entity.User;
import com.masterforge.enums.Visibility;
import com.masterforge.mapper.MasterTreeMapper;
import com.masterforge.repository.ClassEnrollmentRepository;
import com.masterforge.repository.LearningClassRepository;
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
class MasterTreeServiceImplTest {
    @Mock private MasterTreeRepository treeRepository;
    @Mock private LearningClassRepository classRepository;
    @Mock private ClassEnrollmentRepository enrollmentRepository;
    @Mock private UserRepository userRepository;
    @Mock private SkillRepository skillRepository;

    private MasterTreeServiceImpl service;
    private User owner;
    private User other;
    private LearningClass learningClass;

    @BeforeEach
    void setUp() {
        service = new MasterTreeServiceImpl(treeRepository, classRepository, enrollmentRepository,
                userRepository, skillRepository, new MasterTreeMapper());
        owner = user(1L, "owner@example.com");
        other = user(2L, "other@example.com");
        learningClass = new LearningClass(owner, "Angular", null, Visibility.PRIVATE, "MF7K9P2X");
        ReflectionTestUtils.setField(learningClass, "id", 10L);
    }

    @Test
    void createsTreeWithinOwnedClass() {
        MasterTreeRequest request = request();
        when(userRepository.findByEmailIgnoreCase(owner.getEmail())).thenReturn(Optional.of(owner));
        when(classRepository.findById(10L)).thenReturn(Optional.of(learningClass));
        when(treeRepository.save(any(MasterTree.class))).thenAnswer(invocation -> {
            MasterTree saved = invocation.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", 42L);
            return saved;
        });

        var response = service.create(10L, request, owner.getEmail());

        assertEquals(42L, response.id());
        assertEquals(10L, response.classId());
        assertEquals("Angular Basics", response.title());
    }

    @Test
    void rejectsCreationByNonOwner() {
        when(userRepository.findByEmailIgnoreCase(other.getEmail())).thenReturn(Optional.of(other));
        when(classRepository.findById(10L)).thenReturn(Optional.of(learningClass));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.create(10L, request(), other.getEmail()));

        assertEquals(403, exception.getStatusCode().value());
        verify(treeRepository, never()).save(any());
    }

    @Test
    void rejectsUpdateByNonOwner() {
        MasterTree tree = new MasterTree(learningClass, owner, "Angular Basics", null, null, Visibility.PRIVATE);
        when(userRepository.findByEmailIgnoreCase(other.getEmail())).thenReturn(Optional.of(other));
        when(treeRepository.findById(42L)).thenReturn(Optional.of(tree));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.update(42L, request(), other.getEmail()));

        assertEquals(403, exception.getStatusCode().value());
        verify(treeRepository, never()).save(any());
    }

    @Test
    void rejectsReadingPrivateTreeWhenNotAClassMember() {
        when(userRepository.findByEmailIgnoreCase(other.getEmail())).thenReturn(Optional.of(other));
        when(treeRepository.findAccessibleById(42L, other.getId())).thenReturn(Optional.empty());
        when(treeRepository.existsById(42L)).thenReturn(true);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.getById(42L, other.getEmail()));

        assertEquals(403, exception.getStatusCode().value());
    }

    private static MasterTreeRequest request() {
        return new MasterTreeRequest(" Angular Basics ", " basics ", null, Visibility.PRIVATE);
    }

    private static User user(Long id, String email) {
        User user = new User("Test", "User", "user" + id, email, "hash");
        ReflectionTestUtils.setField(user, "id", id);
        return user;
    }
}
