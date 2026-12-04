package com.masterforge.validation;

import com.masterforge.dto.request.QuestionRequest;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class AtLeastOneCorrectOptionValidator
        implements ConstraintValidator<AtLeastOneCorrectOption, QuestionRequest> {

    @Override
    public boolean isValid(QuestionRequest question, ConstraintValidatorContext context) {
        return question != null && question.options() != null
                && question.options().stream().anyMatch(option -> option != null && Boolean.TRUE.equals(option.isCorrect()));
    }
}
