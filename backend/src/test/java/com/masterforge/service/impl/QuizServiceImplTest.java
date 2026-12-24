package com.masterforge.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.masterforge.dto.request.AnswerOptionRequest;
import com.masterforge.dto.request.CreateQuizRequest;
import com.masterforge.dto.request.QuestionRequest;
import com.masterforge.dto.request.UpdateQuizRequest;
import com.masterforge.entity.LearningClass;
import com.masterforge.entity.MasterTree;
import com.masterforge.entity.AnswerOption;
import com.masterforge.entity.Question;
import com.masterforge.entity.Quiz;
import com.masterforge.entity.Skill;
import com.masterforge.entity.User;
import com.masterforge.enums.Difficulty;
import com.masterforge.enums.Visibility;
import com.masterforge.mapper.QuizMapper;
import com.masterforge.repository.MasterTreeRepository;
import com.masterforge.repository.QuizAttemptRepository;
import com.masterforge.repository.QuizRepository;
import com.masterforge.repository.SkillRepository;
import com.masterforge.repository.UserRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;

@ExtendWith(MockitoExtension.class)
class QuizServiceImplTest {
    @Mock private QuizRepository quizRepository;
    @Mock private QuizAttemptRepository attemptRepository;
    @Mock private MasterTreeRepository masterTreeRepository;
    @Mock private SkillRepository skillRepository;
    @Mock private UserRepository userRepository;

    private QuizServiceImpl service;
    private User owner;
    private User member;
    private Skill skill;
    private MasterTree tree;

    @BeforeEach
    void setUp() {
        service = new QuizServiceImpl(quizRepository, attemptRepository, masterTreeRepository,
                skillRepository, userRepository, new QuizMapper());
        owner = user(1L, "owner@example.com");
        member = user(2L, "member@example.com");
        LearningClass learningClass = new LearningClass(owner, "Java", null, Visibility.PRIVATE, "MF7K9P2X");
        tree = new MasterTree(learningClass, owner, "Java Roadmap", null, null, Visibility.PRIVATE);
        ReflectionTestUtils.setField(tree, "id", 20L);
        skill = new Skill(tree, "Java Basics", null, Difficulty.BEGINNER, 10, 1, false);
        ReflectionTestUtils.setField(skill, "id", 30L);
    }

    @Test
    void createsQuizAndNestedQuestionsAndOptionsForClassOwner() {
        when(userRepository.findByEmailIgnoreCase(owner.getEmail())).thenReturn(Optional.of(owner));
        when(skillRepository.findById(30L)).thenReturn(Optional.of(skill));
        when(quizRepository.findBySkillId(30L)).thenReturn(Optional.empty());
        when(quizRepository.saveAndFlush(any(Quiz.class))).thenAnswer(invocation -> {
            Quiz saved = invocation.getArgument(0);
            ReflectionTestUtils.setField(saved, "id", 80L);
            return saved;
        });

        var response = service.create(30L, request(), owner.getEmail());

        assertEquals(80L, response.id());
        assertEquals(30L, response.skillId());
        assertEquals(1, response.questions().size());
        assertEquals(4, response.questions().get(0).options().size());
        assertTrue(response.questions().get(0).options().get(0).isCorrect());
        assertTrue(response.questions().get(0).options().get(1).isCorrect());
    }

    @Test
    void rejectsCreationByNonOwner() {
        when(userRepository.findByEmailIgnoreCase(member.getEmail())).thenReturn(Optional.of(member));
        when(skillRepository.findById(30L)).thenReturn(Optional.of(skill));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.create(30L, request(), member.getEmail()));

        assertEquals(403, exception.getStatusCode().value());
        verify(quizRepository, never()).saveAndFlush(any());
    }

    @Test
    void rejectsCreationWhenSkillAlreadyHasQuiz() {
        when(userRepository.findByEmailIgnoreCase(owner.getEmail())).thenReturn(Optional.of(owner));
        when(skillRepository.findById(30L)).thenReturn(Optional.of(skill));
        when(quizRepository.findBySkillId(30L)).thenReturn(Optional.of(new Quiz(skill, "Existing", null)));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.create(30L, request(), owner.getEmail()));

        assertEquals(409, exception.getStatusCode().value());
        verify(quizRepository, never()).saveAndFlush(any());
    }

    @Test
    void rejectsDuplicateQuestionOrdersBeforeSaving() {
        CreateQuizRequest invalid = new CreateQuizRequest("Java Quiz", null,
                List.of(question(1), question(1)));
        when(userRepository.findByEmailIgnoreCase(owner.getEmail())).thenReturn(Optional.of(owner));
        when(skillRepository.findById(30L)).thenReturn(Optional.of(skill));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.create(30L, invalid, owner.getEmail()));

        assertEquals(400, exception.getStatusCode().value());
        verify(quizRepository, never()).saveAndFlush(any());
    }

    @Test
    void retrievesQuizWithOrderedOptionsForOwner() {
        Quiz quiz = new Quiz(skill, "Java Quiz", null);
        ReflectionTestUtils.setField(quiz, "id", 80L);
        Question question = new Question("Primitive types?", 1);
        question.addOption(new AnswerOption("first", 2, false));
        question.addOption(new AnswerOption("second", 1, true));
        question.addOption(new AnswerOption("third", 3, false));
        question.addOption(new AnswerOption("fourth", 4, false));
        quiz.addQuestion(question);
        when(userRepository.findByEmailIgnoreCase(owner.getEmail())).thenReturn(Optional.of(owner));
        when(quizRepository.findById(80L)).thenReturn(Optional.of(quiz));

        var response = service.getById(80L, owner.getEmail());

        assertEquals("second", response.questions().get(0).options().get(0).content());
        assertTrue(response.questions().get(0).options().get(0).isCorrect());
    }

    @Test
    void rejectsClassMemberFromReadingQuizManagementData() {
        Quiz quiz = new Quiz(skill, "Java Quiz", null);
        ReflectionTestUtils.setField(quiz, "id", 80L);
        when(userRepository.findByEmailIgnoreCase(member.getEmail())).thenReturn(Optional.of(member));
        when(quizRepository.findById(80L)).thenReturn(Optional.of(quiz));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.getById(80L, member.getEmail()));

        assertEquals(403, exception.getStatusCode().value());
    }

    @Test
    void listsQuizzesForSkillOwner() {
        Quiz quiz = new Quiz(skill, "Java Quiz", null);
        ReflectionTestUtils.setField(quiz, "id", 80L);
        when(userRepository.findByEmailIgnoreCase(owner.getEmail())).thenReturn(Optional.of(owner));
        when(skillRepository.findById(30L)).thenReturn(Optional.of(skill));
        when(quizRepository.findAllBySkillId(30L)).thenReturn(List.of(quiz));

        var response = service.listBySkill(30L, owner.getEmail());

        assertEquals(1, response.size());
        assertEquals("Java Quiz", response.get(0).title());
    }

    @Test
    void rejectsQuizListForUserFromAnotherClass() {
        User otherClassOwner = user(3L, "other-owner@example.com");
        when(userRepository.findByEmailIgnoreCase(otherClassOwner.getEmail())).thenReturn(Optional.of(otherClassOwner));
        when(skillRepository.findById(30L)).thenReturn(Optional.of(skill));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.listBySkill(30L, otherClassOwner.getEmail()));

        assertEquals(403, exception.getStatusCode().value());
        verify(quizRepository, never()).findAllBySkillId(30L);
    }

    @Test
    void replacesQuizQuestionsAndOptionsForOwner() {
        Quiz quiz = new Quiz(skill, "Old title", "Old description");
        ReflectionTestUtils.setField(quiz, "id", 80L);
        Question oldQuestion = new Question("Old question", 1);
        oldQuestion.addOption(new AnswerOption("old 1", 1, true));
        oldQuestion.addOption(new AnswerOption("old 2", 2, false));
        oldQuestion.addOption(new AnswerOption("old 3", 3, false));
        oldQuestion.addOption(new AnswerOption("old 4", 4, false));
        quiz.addQuestion(oldQuestion);
        when(userRepository.findByEmailIgnoreCase(owner.getEmail())).thenReturn(Optional.of(owner));
        when(quizRepository.findById(80L)).thenReturn(Optional.of(quiz));
        givenQuizHasNoAttempts();
        when(quizRepository.saveAndFlush(any(Quiz.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.update(80L, updateRequest(), owner.getEmail());

        assertEquals("Updated Java Quiz", response.title());
        assertEquals("Replacement question", response.questions().get(0).content());
        assertEquals(4, response.questions().get(0).options().size());
        assertEquals("int", response.questions().get(0).options().get(0).content());
        verify(quizRepository).flush();
    }

    @Test
    void rejectsUpdateByNonOwnerWithoutChangingQuiz() {
        Quiz quiz = new Quiz(skill, "Old title", "Old description");
        ReflectionTestUtils.setField(quiz, "id", 80L);
        when(userRepository.findByEmailIgnoreCase(member.getEmail())).thenReturn(Optional.of(member));
        when(quizRepository.findById(80L)).thenReturn(Optional.of(quiz));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.update(80L, updateRequest(), member.getEmail()));

        assertEquals(403, exception.getStatusCode().value());
        assertEquals("Old title", quiz.getTitle());
        verify(quizRepository, never()).flush();
        verify(quizRepository, never()).saveAndFlush(any());
    }

    @Test
    void rejectsInvalidUpdateBeforeReplacingExistingQuestions() {
        Quiz quiz = new Quiz(skill, "Old title", "Old description");
        ReflectionTestUtils.setField(quiz, "id", 80L);
        Question oldQuestion = new Question("Keep me", 1);
        quiz.addQuestion(oldQuestion);
        UpdateQuizRequest invalid = new UpdateQuizRequest("Invalid", null, List.of(question(1), question(1)));
        when(userRepository.findByEmailIgnoreCase(owner.getEmail())).thenReturn(Optional.of(owner));
        when(quizRepository.findById(80L)).thenReturn(Optional.of(quiz));
        givenQuizHasNoAttempts();

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.update(80L, invalid, owner.getEmail()));

        assertEquals(400, exception.getStatusCode().value());
        assertEquals("Old title", quiz.getTitle());
        assertEquals("Keep me", quiz.getQuestions().get(0).getContent());
        verify(quizRepository, never()).flush();
    }

    @Test
    void deletesQuizAndItsNestedContentForOwner() {
        Quiz quiz = new Quiz(skill, "Java Quiz", null);
        ReflectionTestUtils.setField(quiz, "id", 80L);
        Question question = new Question("Primitive types?", 1);
        question.addOption(new AnswerOption("int", 1, true));
        question.addOption(new AnswerOption("boolean", 2, true));
        question.addOption(new AnswerOption("String", 3, false));
        question.addOption(new AnswerOption("ArrayList", 4, false));
        quiz.addQuestion(question);
        when(userRepository.findByEmailIgnoreCase(owner.getEmail())).thenReturn(Optional.of(owner));
        when(quizRepository.findById(80L)).thenReturn(Optional.of(quiz));
        givenQuizHasNoAttempts();

        service.delete(80L, owner.getEmail());

        verify(quizRepository).delete(quiz);
        verify(quizRepository).flush();
        verifyNoInteractions(skillRepository);
    }

    @Test
    void rejectsDeleteByNonOwner() {
        Quiz quiz = new Quiz(skill, "Java Quiz", null);
        ReflectionTestUtils.setField(quiz, "id", 80L);
        when(userRepository.findByEmailIgnoreCase(member.getEmail())).thenReturn(Optional.of(member));
        when(quizRepository.findById(80L)).thenReturn(Optional.of(quiz));

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.delete(80L, member.getEmail()));

        assertEquals(403, exception.getStatusCode().value());
        verify(quizRepository, never()).delete(any(Quiz.class));
        verify(quizRepository, never()).flush();
    }

    @Test
    void preventsChangingQuizContentAfterAnAttemptExists() {
        Quiz quiz = new Quiz(skill, "Old title", "Old description");
        ReflectionTestUtils.setField(quiz, "id", 80L);
        when(userRepository.findByEmailIgnoreCase(owner.getEmail())).thenReturn(Optional.of(owner));
        when(quizRepository.findById(80L)).thenReturn(Optional.of(quiz));
        when(masterTreeRepository.findByIdForUpdate(20L)).thenReturn(Optional.of(tree));
        when(attemptRepository.existsByQuizId(80L)).thenReturn(true);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.update(80L, updateRequest(), owner.getEmail()));

        assertEquals(409, exception.getStatusCode().value());
        assertEquals("Old title", quiz.getTitle());
        verify(quizRepository, never()).flush();
        verify(quizRepository, never()).saveAndFlush(any());
    }

    @Test
    void preventsDeletingQuizContentAfterAnAttemptExists() {
        Quiz quiz = new Quiz(skill, "Java Quiz", null);
        ReflectionTestUtils.setField(quiz, "id", 80L);
        when(userRepository.findByEmailIgnoreCase(owner.getEmail())).thenReturn(Optional.of(owner));
        when(quizRepository.findById(80L)).thenReturn(Optional.of(quiz));
        when(masterTreeRepository.findByIdForUpdate(20L)).thenReturn(Optional.of(tree));
        when(attemptRepository.existsByQuizId(80L)).thenReturn(true);

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.delete(80L, owner.getEmail()));

        assertEquals(409, exception.getStatusCode().value());
        verify(quizRepository, never()).delete(any(Quiz.class));
    }

    @Test
    void returnsNotFoundWhenDeletingMissingQuiz() {
        when(userRepository.findByEmailIgnoreCase(owner.getEmail())).thenReturn(Optional.of(owner));
        when(quizRepository.findById(80L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.delete(80L, owner.getEmail()));

        assertEquals(404, exception.getStatusCode().value());
        verify(quizRepository, never()).delete(any(Quiz.class));
    }

    private static CreateQuizRequest request() {
        return new CreateQuizRequest(" Java Quiz ", " Description ", List.of(question(1)));
    }

    private static UpdateQuizRequest updateRequest() {
        return new UpdateQuizRequest("Updated Java Quiz", "New description",
                List.of(new QuestionRequest("Replacement question", 2,
                        List.of(new AnswerOptionRequest("int", 1, true), new AnswerOptionRequest("boolean", 2, true),
                                new AnswerOptionRequest("String", 3, false),
                                new AnswerOptionRequest("ArrayList", 4, false)))));
    }

    private static QuestionRequest question(int order) {
        return new QuestionRequest("Which are primitive?", order,
                List.of(new AnswerOptionRequest("int", 1, true), new AnswerOptionRequest("boolean", 2, true),
                        new AnswerOptionRequest("String", 3, false), new AnswerOptionRequest("List", 4, false)));
    }

    private static User user(Long id, String email) {
        User user = new User("Test", "User", "user" + id, email, "hash");
        ReflectionTestUtils.setField(user, "id", id);
        return user;
    }

    private void givenQuizHasNoAttempts() {
        when(masterTreeRepository.findByIdForUpdate(20L)).thenReturn(Optional.of(tree));
        when(attemptRepository.existsByQuizId(80L)).thenReturn(false);
    }
}
