package com.masterforge.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.masterforge.dto.request.SubmitQuizAttemptRequest;
import com.masterforge.dto.request.SubmitQuizAttemptRequest.SubmittedQuestionAnswer;
import com.masterforge.entity.AnswerOption;
import com.masterforge.entity.AttemptAnswer;
import com.masterforge.entity.Badge;
import com.masterforge.entity.LearningClass;
import com.masterforge.entity.MasterTree;
import com.masterforge.entity.Question;
import com.masterforge.entity.Quiz;
import com.masterforge.entity.QuizAttempt;
import com.masterforge.entity.Skill;
import com.masterforge.entity.SkillPrerequisite;
import com.masterforge.entity.User;
import com.masterforge.entity.UserBadge;
import com.masterforge.entity.UserSkill;
import com.masterforge.enums.Difficulty;
import com.masterforge.enums.Visibility;
import com.masterforge.repository.AnswerOptionRepository;
import com.masterforge.repository.AttemptAnswerRepository;
import com.masterforge.repository.BadgeRepository;
import com.masterforge.repository.MasterTreeRepository;
import com.masterforge.repository.QuestionRepository;
import com.masterforge.repository.QuizAttemptRepository;
import com.masterforge.repository.QuizRepository;
import com.masterforge.repository.SkillPrerequisiteRepository;
import com.masterforge.repository.UserBadgeRepository;
import com.masterforge.repository.UserRepository;
import com.masterforge.repository.UserSkillRepository;
import com.masterforge.service.RoadmapAccessService;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class QuizAttemptServiceImplTest {

    @Mock private UserRepository userRepository;
    @Mock private QuizRepository quizRepository;
    @Mock private RoadmapAccessService roadmapAccessService;
    @Mock private MasterTreeRepository masterTreeRepository;
    @Mock private UserSkillRepository userSkillRepository;
    @Mock private SkillPrerequisiteRepository prerequisiteRepository;
    @Mock private QuestionRepository questionRepository;
    @Mock private AnswerOptionRepository answerOptionRepository;
    @Mock private QuizAttemptRepository attemptRepository;
    @Mock private AttemptAnswerRepository attemptAnswerRepository;
    @Mock private BadgeRepository badgeRepository;
    @Mock private UserBadgeRepository userBadgeRepository;

    private QuizAttemptServiceImpl service;
    private User member;
    private MasterTree tree;
    private Skill skill;
    private Quiz quiz;
    private List<Question> questions;
    private List<List<AnswerOption>> optionsByQuestion;

    @BeforeEach
    void setUp() {
        service = new QuizAttemptServiceImpl(userRepository, quizRepository, roadmapAccessService,
                masterTreeRepository, userSkillRepository, prerequisiteRepository, questionRepository,
                answerOptionRepository, attemptRepository, attemptAnswerRepository, badgeRepository,
                userBadgeRepository);
        User owner = new User("Class", "Owner", "owner", "owner@example.com", "hash");
        ReflectionTestUtils.setField(owner, "id", 1L);
        member = new User("Test", "Member", "member", "member@example.com", "hash");
        ReflectionTestUtils.setField(member, "id", 2L);
        LearningClass learningClass = new LearningClass(owner, "Algorithms", null, Visibility.PRIVATE, "MF7K9P2X");
        ReflectionTestUtils.setField(learningClass, "id", 10L);
        tree = new MasterTree(learningClass, owner, "Algorithms Roadmap", null, null, Visibility.PRIVATE);
        ReflectionTestUtils.setField(tree, "id", 20L);
        skill = new Skill(tree, "Sorting", null, Difficulty.BEGINNER, 10, 1, true);
        ReflectionTestUtils.setField(skill, "id", 30L);
        quiz = new Quiz(skill, "Sorting QCM", "Check sorting fundamentals.");
        ReflectionTestUtils.setField(quiz, "id", 40L);

        questions = new ArrayList<>();
        optionsByQuestion = new ArrayList<>();
        for (int questionIndex = 0; questionIndex < 10; questionIndex++) {
            long questionId = 100L + questionIndex;
            Question question = new Question("Question " + questionIndex, questionIndex + 1);
            ReflectionTestUtils.setField(question, "id", questionId);
            questions.add(question);
            List<AnswerOption> options = List.of(
                    option(questionId * 10 + 1, 1, true),
                    option(questionId * 10 + 2, 2, true),
                    option(questionId * 10 + 3, 3, false),
                    option(questionId * 10 + 4, 4, false));
            optionsByQuestion.add(options);
        }
    }

    @Test
    void treatsExactlyNinetyPercentAsFailureAndPersistsEveryQuestionAnswer() {
        givenSubmittableQuiz();
        List<SubmittedQuestionAnswer> answers = new ArrayList<>();
        for (int i = 0; i < questions.size(); i++) {
            List<Long> selected = i == 9
                    ? List.of(optionsByQuestion.get(i).get(0).getId())
                    : correctOptionIds(i);
            answers.add(new SubmittedQuestionAnswer(questions.get(i).getId(), selected));
        }
        givenAttemptSaved();

        var result = service.submit(40L, new SubmitQuizAttemptRequest(answers), member.getEmail());

        assertEquals(new BigDecimal("90.00"), result.scorePercentage());
        assertEquals(9, result.correctQuestions());
        assertEquals(10, result.totalQuestions());
        assertFalse(result.passed());
        assertFalse(result.newSkillAwarded());
        assertFalse(result.newBadgeAwarded());
        verify(attemptAnswerRepository).saveAllAndFlush(any());
        verify(userSkillRepository, never()).saveAndFlush(any(UserSkill.class));
        verify(badgeRepository, never()).saveAndFlush(any(Badge.class));
    }

    @Test
    void calculatesScoreAndAwardsSkillAndFinalMasterSkillBadgeAboveNinetyPercent() {
        givenSubmittableQuiz();
        givenAttemptSaved();
        when(userSkillRepository.saveAndFlush(any(UserSkill.class))).thenAnswer(invocation -> {
            UserSkill saved = invocation.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", 70L);
            ReflectionTestUtils.setField(saved, "earnedAt", Instant.parse("2026-12-05T10:00:00Z"));
            return saved;
        });
        when(badgeRepository.findByMasterSkillId(30L)).thenReturn(Optional.empty());
        when(badgeRepository.saveAndFlush(any(Badge.class))).thenAnswer(invocation -> {
            Badge saved = invocation.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", 80L);
            return saved;
        });
        when(userBadgeRepository.findByUserIdAndBadgeId(2L, 80L)).thenReturn(Optional.empty());
        when(userBadgeRepository.saveAndFlush(any(UserBadge.class))).thenAnswer(invocation -> {
            UserBadge saved = invocation.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", 90L);
            ReflectionTestUtils.setField(saved, "earnedAt", Instant.parse("2026-12-05T10:00:00Z"));
            return saved;
        });

        var result = service.submit(40L, correctSubmission(), member.getEmail());

        assertEquals(new BigDecimal("100.00"), result.scorePercentage());
        assertEquals(10, result.correctQuestions());
        assertTrue(result.passed());
        assertTrue(result.newSkillAwarded());
        assertEquals(30L, result.earnedSkillId());
        assertTrue(result.newBadgeAwarded());
        assertEquals(80L, result.awardedBadgeId());
        verify(userSkillRepository).saveAndFlush(any(UserSkill.class));
        verify(userBadgeRepository).saveAndFlush(any(UserBadge.class));
    }

    @Test
    void rejectsUnrelatedOrDuplicateOptionIdsBeforeSavingAnAttempt() {
        givenSubmittableQuiz();
        List<SubmittedQuestionAnswer> answers = List.of(new SubmittedQuestionAnswer(
                questions.get(0).getId(), List.of(optionsByQuestion.get(1).get(0).getId())));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.submit(40L, new SubmitQuizAttemptRequest(answers), member.getEmail()));

        assertEquals(400, exception.getStatusCode().value());
        verify(attemptRepository, never()).saveAndFlush(any(QuizAttempt.class));
    }

    @Test
    void rejectsDuplicateQuestionAndOptionIdentifiers() {
        givenSubmittableQuiz();
        long questionId = questions.get(0).getId();
        long optionId = optionsByQuestion.get(0).get(0).getId();
        SubmitQuizAttemptRequest duplicateQuestionRequest = new SubmitQuizAttemptRequest(List.of(
                new SubmittedQuestionAnswer(questionId, List.of(optionId)),
                new SubmittedQuestionAnswer(questionId, List.of(optionId))));

        ResponseStatusException questionException = assertThrows(ResponseStatusException.class,
                () -> service.submit(40L, duplicateQuestionRequest, member.getEmail()));

        assertEquals(400, questionException.getStatusCode().value());
        SubmitQuizAttemptRequest duplicateOptionRequest = new SubmitQuizAttemptRequest(List.of(
                new SubmittedQuestionAnswer(questionId, List.of(optionId, optionId))));
        ResponseStatusException optionException = assertThrows(ResponseStatusException.class,
                () -> service.submit(40L, duplicateOptionRequest, member.getEmail()));

        assertEquals(400, optionException.getStatusCode().value());
        verify(attemptRepository, never()).saveAndFlush(any(QuizAttempt.class));
    }

    @Test
    void rejectsSubmissionWithoutRoadmapAccessBeforeSavingAnAttempt() {
        when(userRepository.findByEmailIgnoreCaseForUpdate(member.getEmail())).thenReturn(Optional.of(member));
        when(quizRepository.findById(40L)).thenReturn(Optional.of(quiz));
        doThrow(new ResponseStatusException(HttpStatus.FORBIDDEN, "Denied."))
                .when(roadmapAccessService).requireLearnerAccess(eq(member), eq(tree), anyString());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.submit(40L, correctSubmission(), member.getEmail()));

        assertEquals(403, exception.getStatusCode().value());
        verify(attemptRepository, never()).saveAndFlush(any(QuizAttempt.class));
    }

    @Test
    void rejectsSubmissionForALockedSkill() {
        Skill prerequisite = new Skill(tree, "Foundations", null, Difficulty.BEGINNER, 5, 1, false);
        ReflectionTestUtils.setField(prerequisite, "id", 29L);
        when(userRepository.findByEmailIgnoreCaseForUpdate(member.getEmail())).thenReturn(Optional.of(member));
        when(quizRepository.findById(40L)).thenReturn(Optional.of(quiz));
        when(masterTreeRepository.findByIdForUpdate(20L)).thenReturn(Optional.of(tree));
        when(userSkillRepository.findByUserIdAndSkillId(2L, 30L)).thenReturn(Optional.empty());
        when(prerequisiteRepository.findAllByMasterTreeId(20L))
                .thenReturn(List.of(new SkillPrerequisite(skill, prerequisite)));
        when(userSkillRepository.findEarnedSkillIds(2L, 20L)).thenReturn(Set.of());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.submit(40L, correctSubmission(), member.getEmail()));

        assertEquals(403, exception.getStatusCode().value());
        verify(attemptRepository, never()).saveAndFlush(any(QuizAttempt.class));
    }

    @Test
    void retakeDoesNotAwardAnAlreadyEarnedSkillOrBadgeAgain() {
        givenQuizAccessAndQuestions();
        UserSkill existingSkill = new UserSkill(member, skill, new QuizAttempt(member, quiz, new BigDecimal("100.00"), true));
        ReflectionTestUtils.setField(existingSkill, "id", 70L);
        ReflectionTestUtils.setField(existingSkill, "earnedAt", Instant.parse("2026-12-04T10:00:00Z"));
        givenAttemptSaved();
        when(userSkillRepository.findByUserIdAndSkillId(2L, 30L)).thenReturn(Optional.of(existingSkill));
        Badge badge = new Badge(skill, "Sorting", null);
        ReflectionTestUtils.setField(badge, "id", 80L);
        when(badgeRepository.findByMasterSkillId(30L)).thenReturn(Optional.of(badge));
        UserBadge existingBadge = new UserBadge(member, badge);
        ReflectionTestUtils.setField(existingBadge, "id", 90L);
        ReflectionTestUtils.setField(existingBadge, "earnedAt", Instant.parse("2026-12-04T10:00:00Z"));
        when(userBadgeRepository.findByUserIdAndBadgeId(2L, 80L)).thenReturn(Optional.of(existingBadge));

        var result = service.submit(40L, correctSubmission(), member.getEmail());

        assertTrue(result.passed());
        assertFalse(result.newSkillAwarded());
        assertEquals(30L, result.earnedSkillId());
        assertFalse(result.newBadgeAwarded());
        assertEquals(80L, result.awardedBadgeId());
        verify(userSkillRepository, never()).saveAndFlush(any(UserSkill.class));
        verify(userBadgeRepository, never()).saveAndFlush(any(UserBadge.class));
    }

    private void givenSubmittableQuiz() {
        givenQuizAccessAndQuestions();
        when(userSkillRepository.findByUserIdAndSkillId(2L, 30L)).thenReturn(Optional.empty());
        when(prerequisiteRepository.findAllByMasterTreeId(20L)).thenReturn(List.of());
        when(userSkillRepository.findEarnedSkillIds(2L, 20L)).thenReturn(Set.of());
    }

    private void givenQuizAccessAndQuestions() {
        when(userRepository.findByEmailIgnoreCaseForUpdate(member.getEmail())).thenReturn(Optional.of(member));
        when(quizRepository.findById(40L)).thenReturn(Optional.of(quiz));
        when(masterTreeRepository.findByIdForUpdate(20L)).thenReturn(Optional.of(tree));
        when(questionRepository.findAllByQuizIdOrderByPositionAsc(40L)).thenReturn(questions);
        for (int i = 0; i < questions.size(); i++) {
            when(answerOptionRepository.findAllByQuestionIdOrderByPositionAsc(questions.get(i).getId()))
                    .thenReturn(optionsByQuestion.get(i));
        }
    }

    private void givenAttemptSaved() {
        when(attemptRepository.saveAndFlush(any(QuizAttempt.class))).thenAnswer(invocation -> {
            QuizAttempt saved = invocation.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", 60L);
            ReflectionTestUtils.setField(saved, "submittedAt", Instant.parse("2026-12-05T10:00:00Z"));
            return saved;
        });
    }

    private SubmitQuizAttemptRequest correctSubmission() {
        List<SubmittedQuestionAnswer> answers = new ArrayList<>();
        for (int i = 0; i < questions.size(); i++) {
            answers.add(new SubmittedQuestionAnswer(questions.get(i).getId(), correctOptionIds(i)));
        }
        return new SubmitQuizAttemptRequest(answers);
    }

    private List<Long> correctOptionIds(int questionIndex) {
        return optionsByQuestion.get(questionIndex).stream().filter(AnswerOption::isCorrect)
                .map(AnswerOption::getId).toList();
    }

    private static AnswerOption option(Long id, int position, boolean correct) {
        AnswerOption option = new AnswerOption("Option " + id, position, correct);
        ReflectionTestUtils.setField(option, "id", id);
        return option;
    }
}
