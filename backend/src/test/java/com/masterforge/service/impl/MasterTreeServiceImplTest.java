package com.masterforge.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.masterforge.dto.request.MasterTreeRequest;
import com.masterforge.entity.LearningClass;
import com.masterforge.entity.MasterTree;
import com.masterforge.entity.User;
import com.masterforge.enums.RoadmapCompletionStatus;
import com.masterforge.enums.Visibility;
import com.masterforge.mapper.MasterTreeMapper;
import com.masterforge.repository.ClassEnrollmentRepository;
import com.masterforge.repository.LearningClassRepository;
import com.masterforge.repository.MasterTreeRepository;
import com.masterforge.repository.SkillRepository;
import com.masterforge.repository.UserRepository;
import com.masterforge.repository.UserSkillRepository;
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
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class MasterTreeServiceImplTest {
    @Mock private MasterTreeRepository treeRepository;
    @Mock private LearningClassRepository classRepository;
    @Mock private ClassEnrollmentRepository enrollmentRepository;
    @Mock private UserRepository userRepository;
    @Mock private SkillRepository skillRepository;
    @Mock private UserSkillRepository userSkillRepository;

    private MasterTreeServiceImpl service;
    private User owner;
    private User other;
    private LearningClass learningClass;

    @BeforeEach
    void setUp() {
        service = new MasterTreeServiceImpl(treeRepository, classRepository, enrollmentRepository,
                userRepository, skillRepository, userSkillRepository, new MasterTreeMapper());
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

    @Test
    void enrolledMemberCanListTreesInTheirPrivateClass() {
        MasterTree tree = new MasterTree(learningClass, owner, "Angular Basics", "Intro", null, Visibility.PRIVATE);
        ReflectionTestUtils.setField(tree, "id", 42L);
        var pageable = PageRequest.of(0, 20);
        when(userRepository.findByEmailIgnoreCase(other.getEmail())).thenReturn(Optional.of(other));
        when(classRepository.findById(10L)).thenReturn(Optional.of(learningClass));
        when(enrollmentRepository.existsByUserIdAndLearningClassId(other.getId(), 10L)).thenReturn(true);
        when(treeRepository.findAllByLearningClassId(10L, pageable))
                .thenReturn(new PageImpl<>(List.of(tree), pageable, 1));

        var response = service.listByClass(10L, other.getEmail(), pageable);

        assertEquals(1, response.getTotalElements());
        assertEquals("Angular Basics", response.getContent().get(0).title());
        assertEquals(10L, response.getContent().get(0).classId());
    }

    @Test
    void nonMemberCanReadTreesInAPublicClass() {
        LearningClass publicClass = new LearningClass(owner, "Public Angular", null, Visibility.PUBLIC, "MF7K9P2X");
        ReflectionTestUtils.setField(publicClass, "id", 11L);
        MasterTree tree = new MasterTree(publicClass, owner, "Open Roadmap", null, null, Visibility.PUBLIC);
        ReflectionTestUtils.setField(tree, "id", 43L);
        var pageable = PageRequest.of(0, 20);
        when(userRepository.findByEmailIgnoreCase(other.getEmail())).thenReturn(Optional.of(other));
        when(classRepository.findById(11L)).thenReturn(Optional.of(publicClass));
        when(enrollmentRepository.existsByUserIdAndLearningClassId(other.getId(), 11L)).thenReturn(false);
        when(treeRepository.findAllByLearningClassId(11L, pageable))
                .thenReturn(new PageImpl<>(List.of(tree), pageable, 1));

        var response = service.listByClass(11L, other.getEmail(), pageable);

        assertEquals(1, response.getTotalElements());
        assertEquals("Open Roadmap", response.getContent().get(0).title());
    }

    @Test
    void enrolledMemberCanReadTreeDetails() {
        MasterTree tree = new MasterTree(learningClass, owner, "Angular Basics", "Intro", null, Visibility.PRIVATE);
        ReflectionTestUtils.setField(tree, "id", 42L);
        when(userRepository.findByEmailIgnoreCase(other.getEmail())).thenReturn(Optional.of(other));
        when(treeRepository.findAccessibleById(42L, other.getId())).thenReturn(Optional.of(tree));

        var response = service.getById(42L, other.getEmail());

        assertEquals(42L, response.id());
        assertEquals(10L, response.classId());
        assertEquals("Intro", response.description());
    }

    @Test
    void rejectsNonMemberFromListingTreesInTheirPrivateClass() {
        when(userRepository.findByEmailIgnoreCase(other.getEmail())).thenReturn(Optional.of(other));
        when(classRepository.findById(10L)).thenReturn(Optional.of(learningClass));
        when(enrollmentRepository.existsByUserIdAndLearningClassId(other.getId(), 10L)).thenReturn(false);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.listByClass(10L, other.getEmail(), PageRequest.of(0, 20)));

        assertEquals(403, exception.getStatusCode().value());
        verify(treeRepository, never()).findAllByLearningClassId(any(), any());
    }

    @Test
    void listsPublicCatalogWithProgressAndDefaultsToMostCompletedFirst() {
        LearningClass publicClass = new LearningClass(owner, "MasterForge Library", null, Visibility.PUBLIC, "MFQ7K2X9");
        ReflectionTestUtils.setField(publicClass, "id", 12L);
        MasterTree starter = tree(publicClass, "Starter Path", 44L);
        MasterTree advanced = tree(publicClass, "Advanced Path", 45L);
        when(userRepository.findByEmailIgnoreCase(other.getEmail())).thenReturn(Optional.of(other));
        when(treeRepository.findPublicCatalogForUser(other.getId(), "%%", 0L, Long.MAX_VALUE))
                .thenReturn(List.of(starter, advanced));
        when(skillRepository.countByMasterTreeId(44L)).thenReturn(5L);
        when(skillRepository.countByMasterTreeId(45L)).thenReturn(4L);
        when(userSkillRepository.findEarnedSkillIds(other.getId(), 44L)).thenReturn(Set.of());
        when(userSkillRepository.findEarnedSkillIds(other.getId(), 45L)).thenReturn(Set.of(101L, 102L));

        var response = service.listPublicCatalog(other.getEmail(), null, null, null, null, PageRequest.of(0, 20));

        assertEquals(2, response.getTotalElements());
        var first = response.getContent().get(0);
        assertEquals(45L, first.id());
        assertEquals(12L, first.classId());
        assertEquals("Advanced Path", first.title());
        assertEquals(Visibility.PUBLIC, first.visibility());
        assertEquals(4L, first.skillCount());
        assertEquals(2L, first.earnedSkillCount());
        assertEquals(new BigDecimal("50.00"), first.progressPercentage());
        assertEquals(RoadmapCompletionStatus.IN_PROGRESS, first.progressStatus());
        var second = response.getContent().get(1);
        assertEquals(44L, second.id());
        assertEquals(0L, second.earnedSkillCount());
        assertEquals(new BigDecimal("0.00"), second.progressPercentage());
        assertEquals(RoadmapCompletionStatus.NOT_STARTED, second.progressStatus());
    }

    @Test
    void filtersByCompletionStatusAndSortsByRequestedField() {
        LearningClass publicClass = new LearningClass(owner, "MasterForge Library", null, Visibility.PUBLIC, "MFQ7K2X9");
        MasterTree notStarted = tree(publicClass, "Alpha", 44L);
        MasterTree completed = tree(publicClass, "Zeta", 45L);
        when(userRepository.findByEmailIgnoreCase(other.getEmail())).thenReturn(Optional.of(other));
        when(treeRepository.findPublicCatalogForUser(other.getId(), "%%", 0L, Long.MAX_VALUE))
                .thenReturn(List.of(notStarted, completed));
        when(skillRepository.countByMasterTreeId(44L)).thenReturn(3L);
        when(skillRepository.countByMasterTreeId(45L)).thenReturn(2L);
        when(userSkillRepository.findEarnedSkillIds(other.getId(), 44L)).thenReturn(Set.of());
        when(userSkillRepository.findEarnedSkillIds(other.getId(), 45L)).thenReturn(Set.of(101L, 102L));

        var completedOnly = service.listPublicCatalog(other.getEmail(), null, null, null, "completed",
                PageRequest.of(0, 20, Sort.by(Sort.Direction.ASC, "title")));

        assertEquals(1, completedOnly.getTotalElements());
        assertEquals(45L, completedOnly.getContent().get(0).id());
        assertEquals(new BigDecimal("100.00"), completedOnly.getContent().get(0).progressPercentage());
        assertEquals(RoadmapCompletionStatus.COMPLETED, completedOnly.getContent().get(0).progressStatus());

        var titleDescending = service.listPublicCatalog(other.getEmail(), null, null, null, null,
                PageRequest.of(0, 20, Sort.by(Sort.Direction.DESC, "title")));

        assertEquals(45L, titleDescending.getContent().get(0).id());
        assertEquals(44L, titleDescending.getContent().get(1).id());
    }

    @Test
    void forwardsNormalizedSearchAndSkillRangeToPublicCatalogQuery() {
        when(userRepository.findByEmailIgnoreCase(other.getEmail())).thenReturn(Optional.of(other));
        when(treeRepository.findPublicCatalogForUser(other.getId(), "%angular%", 2L, 6L))
                .thenReturn(List.of());

        var response = service.listPublicCatalog(other.getEmail(), "  Angular  ", 2, 6, null,
                PageRequest.of(0, 12, Sort.by(Sort.Direction.DESC, "createdAt")));

        assertEquals(0, response.getTotalElements());
        verify(treeRepository).findPublicCatalogForUser(other.getId(), "%angular%", 2L, 6L);
    }

    @Test
    void rejectsNegativeOrInvertedSkillCountRange() {
        when(userRepository.findByEmailIgnoreCase(other.getEmail())).thenReturn(Optional.of(other));
        var pageable = PageRequest.of(0, 20, Sort.by(Sort.Direction.ASC, "title"));

        ResponseStatusException negative = assertThrows(ResponseStatusException.class,
                () -> service.listPublicCatalog(other.getEmail(), null, -1, 6, null, pageable));
        ResponseStatusException inverted = assertThrows(ResponseStatusException.class,
                () -> service.listPublicCatalog(other.getEmail(), null, 7, 6, null, pageable));

        assertEquals(400, negative.getStatusCode().value());
        assertEquals(400, inverted.getStatusCode().value());
        verify(treeRepository, never()).findPublicCatalogForUser(any(), any(), anyLong(), anyLong());
    }

    @Test
    void rejectsUnsupportedCompletionStatus() {
        when(userRepository.findByEmailIgnoreCase(other.getEmail())).thenReturn(Optional.of(other));
        var pageable = PageRequest.of(0, 20, Sort.by(Sort.Direction.ASC, "title"));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.listPublicCatalog(other.getEmail(), null, null, null, "DONE", pageable));

        assertEquals(400, exception.getStatusCode().value());
        verify(treeRepository, never()).findPublicCatalogForUser(any(), any(), anyLong(), anyLong());
    }

    @Test
    void rejectsUnsupportedPublicCatalogSortField() {
        when(userRepository.findByEmailIgnoreCase(other.getEmail())).thenReturn(Optional.of(other));
        var pageable = PageRequest.of(0, 20, Sort.by(Sort.Direction.ASC, "skillCount"));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.listPublicCatalog(other.getEmail(), null, null, null, null, pageable));

        assertEquals(400, exception.getStatusCode().value());
        verify(treeRepository, never()).findPublicCatalogForUser(any(), any(), anyLong(), anyLong());
    }

    private static MasterTree tree(LearningClass learningClass, String title, Long id) {
        MasterTree tree = new MasterTree(learningClass, learningClass.getOwner(), title, "Path description",
                null, Visibility.PUBLIC);
        ReflectionTestUtils.setField(tree, "id", id);
        return tree;
    }

    @Test
    void rejectsDeleteByNonOwner() {
        MasterTree tree = new MasterTree(learningClass, owner, "Angular Basics", null, null, Visibility.PRIVATE);
        ReflectionTestUtils.setField(tree, "id", 42L);
        when(userRepository.findByEmailIgnoreCase(other.getEmail())).thenReturn(Optional.of(other));
        when(treeRepository.findById(42L)).thenReturn(Optional.of(tree));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.delete(42L, other.getEmail()));

        assertEquals(403, exception.getStatusCode().value());
        verify(treeRepository, never()).delete(any(MasterTree.class));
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
