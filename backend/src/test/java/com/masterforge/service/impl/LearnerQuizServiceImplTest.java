package com.masterforge.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.masterforge.entity.AnswerOption;
import com.masterforge.entity.LearningClass;
import com.masterforge.entity.MasterTree;
import com.masterforge.entity.Question;
import com.masterforge.entity.Quiz;
import com.masterforge.entity.Skill;
import com.masterforge.entity.SkillPrerequisite;
import com.masterforge.entity.User;
import com.masterforge.enums.Difficulty;
import com.masterforge.enums.Visibility;
import com.masterforge.repository.AnswerOptionRepository;
import com.masterforge.repository.QuestionRepository;
import com.masterforge.repository.QuizRepository;
import com.masterforge.repository.SkillPrerequisiteRepository;
import com.masterforge.repository.SkillRepository;
import com.masterforge.repository.UserRepository;
import com.masterforge.repository.UserSkillRepository;
import com.masterforge.service.RoadmapAccessService;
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
class LearnerQuizServiceImplTest {

    @Mock private UserRepository userRepository;
    @Mock private SkillRepository skillRepository;
    @Mock private RoadmapAccessService roadmapAccessService;
    @Mock private UserSkillRepository userSkillRepository;
    @Mock private SkillPrerequisiteRepository prerequisiteRepository;
    @Mock private QuizRepository quizRepository;
    @Mock private QuestionRepository questionRepository;
    @Mock private AnswerOptionRepository answerOptionRepository;

    private LearnerQuizServiceImpl service;
    private User member;
    private Skill skill;
    private Quiz quiz;
    private Question question;
    private List<AnswerOption> options;

    @BeforeEach
    void setUp() {
        service = new LearnerQuizServiceImpl(userRepository, skillRepository, roadmapAccessService,
                userSkillRepository, prerequisiteRepository, quizRepository, questionRepository,
                answerOptionRepository);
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
        question = new Question("Which algorithm is stable?", 1);
        ReflectionTestUtils.setField(question, "id", 50L);
        options = List.of(option(61L, "Merge sort", 1), option(62L, "Heap sort", 2),
                option(63L, "Selection sort", 3), option(64L, "Quick sort", 4));
    }

    @Test
    void returnsOrderedLearnerQuizWithoutCorrectAnswerFields() throws Exception {
        givenAvailableQuiz();

        var response = service.getForSkill(30L, member.getEmail());
        JsonNode json = new ObjectMapper().valueToTree(response);

        assertEquals("Sorting QCM", response.title());
        assertEquals(1, response.questions().get(0).order());
        assertEquals(List.of(1, 2, 3, 4), response.questions().get(0).options().stream()
                .map(option -> option.order()).toList());
        assertFalse(json.at("/questions/0/options/0").has("isCorrect"));
        assertFalse(json.at("/questions/0/options/0").has("correct"));
    }

    @Test
    void allowsRetakingTheQuizForAnAlreadyEarnedSkill() {
        givenBaseAccess();
        when(userSkillRepository.existsByUserIdAndSkillId(member.getId(), 30L)).thenReturn(true);
        when(quizRepository.findBySkillId(30L)).thenReturn(Optional.of(quiz));
        when(questionRepository.findAllByQuizIdOrderByPositionAsc(40L)).thenReturn(List.of(question));
        when(answerOptionRepository.findAllByQuestionIdOrderByPositionAsc(50L)).thenReturn(options);

        var response = service.getForSkill(30L, member.getEmail());

        assertEquals(40L, response.id());
        verify(prerequisiteRepository, never()).findAllByMasterTreeId(20L);
    }

    @Test
    void rejectsAQuestionWhenItDoesNotHaveExactlyFourOptions() {
        givenBaseAccess();
        when(userSkillRepository.existsByUserIdAndSkillId(member.getId(), 30L)).thenReturn(false);
        when(prerequisiteRepository.findAllByMasterTreeId(20L)).thenReturn(List.of());
        when(userSkillRepository.findEarnedSkillIds(member.getId(), 20L)).thenReturn(Set.of());
        when(quizRepository.findBySkillId(30L)).thenReturn(Optional.of(quiz));
        when(questionRepository.findAllByQuizIdOrderByPositionAsc(40L)).thenReturn(List.of(question));
        when(answerOptionRepository.findAllByQuestionIdOrderByPositionAsc(50L)).thenReturn(options.subList(0, 3));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.getForSkill(30L, member.getEmail()));

        assertEquals(409, exception.getStatusCode().value());
    }

    @Test
    void deniesLearnersWithoutRoadmapAccessBeforeLookingUpEarnedStateOrQuizContent() {
        when(userRepository.findByEmailIgnoreCase(member.getEmail())).thenReturn(Optional.of(member));
        when(skillRepository.findById(30L)).thenReturn(Optional.of(skill));
        doThrow(new ResponseStatusException(HttpStatus.FORBIDDEN, "Denied."))
                .when(roadmapAccessService)
                .requireLearnerAccess(eq(member), eq(skill.getMasterTree()), anyString());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.getForSkill(30L, member.getEmail()));

        assertEquals(403, exception.getStatusCode().value());
        verify(userSkillRepository, never()).existsByUserIdAndSkillId(member.getId(), 30L);
        verify(quizRepository, never()).findBySkillId(30L);
    }

    @Test
    void deniesSkillsWithUnmetPrerequisites() {
        Skill prerequisite = new Skill(skill.getMasterTree(), "Foundations", null, Difficulty.BEGINNER, 5, 1, false);
        ReflectionTestUtils.setField(prerequisite, "id", 29L);
        SkillPrerequisite link = new SkillPrerequisite(skill, prerequisite);
        givenBaseAccess();
        when(userSkillRepository.existsByUserIdAndSkillId(member.getId(), 30L)).thenReturn(false);
        when(prerequisiteRepository.findAllByMasterTreeId(20L)).thenReturn(List.of(link));
        when(userSkillRepository.findEarnedSkillIds(member.getId(), 20L)).thenReturn(Set.of());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.getForSkill(30L, member.getEmail()));

        assertEquals(403, exception.getStatusCode().value());
        verify(quizRepository, never()).findBySkillId(30L);
    }

    private void givenAvailableQuiz() {
        givenBaseAccess();
        when(userSkillRepository.existsByUserIdAndSkillId(member.getId(), 30L)).thenReturn(false);
        when(prerequisiteRepository.findAllByMasterTreeId(20L)).thenReturn(List.of());
        when(userSkillRepository.findEarnedSkillIds(member.getId(), 20L)).thenReturn(Set.of());
        when(quizRepository.findBySkillId(30L)).thenReturn(Optional.of(quiz));
        when(questionRepository.findAllByQuizIdOrderByPositionAsc(40L)).thenReturn(List.of(question));
        when(answerOptionRepository.findAllByQuestionIdOrderByPositionAsc(50L)).thenReturn(options);
    }

    private void givenBaseAccess() {
        when(userRepository.findByEmailIgnoreCase(member.getEmail())).thenReturn(Optional.of(member));
        when(skillRepository.findById(30L)).thenReturn(Optional.of(skill));
    }

    private static AnswerOption option(Long id, String text, int position) {
        AnswerOption option = new AnswerOption(text, position, true);
        ReflectionTestUtils.setField(option, "id", id);
        return option;
    }
}
