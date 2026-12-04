package com.masterforge.dto.request;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.util.List;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class QuizRequestValidationTest {

    private static Validator validator;
    private static jakarta.validation.ValidatorFactory validatorFactory;

    @BeforeAll
    static void createValidator() {
        validatorFactory = Validation.buildDefaultValidatorFactory();
        validator = validatorFactory.getValidator();
    }

    @AfterAll
    static void closeValidator() {
        validatorFactory.close();
    }

    @Test
    void acceptsExactlyFourOptionsAndMultipleCorrectAnswers() {
        CreateQuizRequest request = new CreateQuizRequest("Java Basics", null, List.of(
                question(List.of(option("int", 1, true), option("boolean", 2, true),
                        option("String", 3, false), option("List", 4, false)))));

        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void rejectsQuestionWithFewerThanFourOptions() {
        QuestionRequest question = question(List.of(option("int", 1, true), option("String", 2, false),
                option("List", 3, false)));

        assertFalse(validator.validate(question).isEmpty());
    }

    @Test
    void rejectsQuestionWithoutCorrectOption() {
        QuestionRequest question = question(List.of(option("int", 1, false), option("boolean", 2, false),
                option("String", 3, false), option("List", 4, false)));

        assertTrue(validator.validate(question).stream()
                .anyMatch(violation -> violation.getMessage().contains("At least one answer option")));
    }

    @Test
    void rejectsInvalidQuestionAndOptionOrders() {
        QuestionRequest question = new QuestionRequest("Question?", 0,
                List.of(option("int", 0, true), option("boolean", 2, false),
                        option("String", 3, false), option("List", 4, false)));

        assertFalse(validator.validate(question).isEmpty());
    }

    private static QuestionRequest question(List<AnswerOptionRequest> options) {
        return new QuestionRequest("Which types are primitive?", 1, options);
    }

    private static AnswerOptionRequest option(String content, int order, boolean correct) {
        return new AnswerOptionRequest(content, order, correct);
    }
}
