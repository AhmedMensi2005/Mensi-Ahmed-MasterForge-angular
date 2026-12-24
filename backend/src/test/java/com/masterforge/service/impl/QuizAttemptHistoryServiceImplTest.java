package com.masterforge.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.masterforge.entity.LearningClass;
import com.masterforge.entity.MasterTree;
import com.masterforge.entity.Quiz;
import com.masterforge.entity.QuizAttempt;
import com.masterforge.entity.Skill;
import com.masterforge.entity.User;
import com.masterforge.enums.Difficulty;
import com.masterforge.enums.Visibility;
import com.masterforge.repository.QuizAttemptRepository;
import com.masterforge.repository.QuizRepository;
import com.masterforge.repository.SkillRepository;
import com.masterforge.repository.UserRepository;
import com.masterforge.service.RoadmapAccessService;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class QuizAttemptHistoryServiceImplTest {

    @Mock private UserRepository userRepository;
    @Mock private SkillRepository skillRepository;
    @Mock private QuizRepository quizRepository;
    @Mock private RoadmapAccessService roadmapAccessService;
    @Mock private QuizAttemptRepository attemptRepository;

    private QuizAttemptHistoryServiceImpl service;
    private User member;
    private Quiz quiz;
    private Skill skill;

    @BeforeEach
    void setUp() {
        service = new QuizAttemptHistoryServiceImpl(userRepository, skillRepository,
                quizRepository, roadmapAccessService, attemptRepository);
        User owner = new User("Class", "Owner", "owner", "owner@example.com", "hash");
        ReflectionTestUtils.setField(owner, "id", 1L);
        member = new User("Test", "Member", "member", "member@example.com", "hash");
        ReflectionTestUtils.setField(member, "id", 2L);
        LearningClass learningClass = new LearningClass(owner, "Algorithms", null, Visibility.PRIVATE, "MF7K9P2X");
        ReflectionTestUtils.setField(learningClass, "id", 10L);
        MasterTree tree = new MasterTree(learningClass, owner, "Algorithms Roadmap", null, null, Visibility.PRIVATE);
        ReflectionTestUtils.setField(tree, "id", 20L);
        skill = new Skill(tree, "Sorting", null, Difficulty.BEGINNER, 10, 1, false);
        ReflectionTestUtils.setField(skill, "id", 30L);
        quiz = new Quiz(skill, "Sorting QCM", "Check sorting fundamentals.");
        ReflectionTestUtils.setField(quiz, "id", 40L);
    }

    @Test
    void listsOnlyAuthenticatedLearnersAttemptsIncludingFailuresNewestFirst() {
        PageRequest page = PageRequest.of(0, 20);
        QuizAttempt failed = attempt(62L, new BigDecimal("90.00"), false,
                Instant.parse("2026-12-05T11:00:00Z"));
        QuizAttempt passed = attempt(61L, new BigDecimal("100.00"), true,
                Instant.parse("2026-12-05T10:00:00Z"));
        when(userRepository.findByEmailIgnoreCase(member.getEmail())).thenReturn(Optional.of(member));
        when(quizRepository.findById(40L)).thenReturn(Optional.of(quiz));
        when(attemptRepository.findAllByUserIdAndQuizIdOrderBySubmittedAtDescIdDesc(2L, 40L, page))
                .thenReturn(new PageImpl<>(List.of(failed, passed), page, 2));

        var history = service.listForQuiz(40L, member.getEmail(), page);

        assertEquals(2, history.getTotalElements());
        assertEquals(62L, history.getContent().get(0).attemptId());
        assertFalse(history.getContent().get(0).passed());
        assertTrue(history.getContent().get(1).passed());
        assertEquals("Sorting", history.getContent().get(0).skillTitle());
        verify(attemptRepository).findAllByUserIdAndQuizIdOrderBySubmittedAtDescIdDesc(2L, 40L, page);
    }

    @Test
    void listsSkillHistoryAfterCheckingRoadmapAccess() {
        PageRequest page = PageRequest.of(0, 20);
        when(userRepository.findByEmailIgnoreCase(member.getEmail())).thenReturn(Optional.of(member));
        when(skillRepository.findById(30L)).thenReturn(Optional.of(skill));
        when(quizRepository.findBySkillId(30L)).thenReturn(Optional.of(quiz));
        when(attemptRepository.findAllByUserIdAndQuizIdOrderBySubmittedAtDescIdDesc(2L, 40L, page))
                .thenReturn(new PageImpl<>(List.of(), page, 0));

        var history = service.listForSkill(30L, member.getEmail(), page);

        assertTrue(history.isEmpty());
        verify(attemptRepository).findAllByUserIdAndQuizIdOrderBySubmittedAtDescIdDesc(2L, 40L, page);
    }

    @Test
    void rejectsLearnersWithoutRoadmapAccessBeforeQueryingAttemptHistory() {
        PageRequest page = PageRequest.of(0, 20);
        when(userRepository.findByEmailIgnoreCase(member.getEmail())).thenReturn(Optional.of(member));
        when(quizRepository.findById(40L)).thenReturn(Optional.of(quiz));
        doThrow(new ResponseStatusException(HttpStatus.FORBIDDEN, "Denied."))
                .when(roadmapAccessService)
                .requireLearnerAccess(eq(member), eq(skill.getMasterTree()), anyString());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.listForQuiz(40L, member.getEmail(), page));

        assertEquals(403, exception.getStatusCode().value());
        verify(attemptRepository, never())
                .findAllByUserIdAndQuizIdOrderBySubmittedAtDescIdDesc(2L, 40L, page);
    }

    private QuizAttempt attempt(Long id, BigDecimal score, boolean passed, Instant submittedAt) {
        QuizAttempt attempt = new QuizAttempt(member, quiz, score, passed);
        ReflectionTestUtils.setField(attempt, "id", id);
        ReflectionTestUtils.setField(attempt, "submittedAt", submittedAt);
        return attempt;
    }
}
