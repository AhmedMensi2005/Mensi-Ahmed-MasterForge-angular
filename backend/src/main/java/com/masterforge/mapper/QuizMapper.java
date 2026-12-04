package com.masterforge.mapper;

import com.masterforge.dto.request.AnswerOptionRequest;
import com.masterforge.dto.request.CreateQuizRequest;
import com.masterforge.dto.request.QuestionRequest;
import com.masterforge.dto.request.UpdateQuizRequest;
import com.masterforge.dto.response.AnswerOptionResponse;
import com.masterforge.dto.response.QuestionResponse;
import com.masterforge.dto.response.QuizResponse;
import com.masterforge.entity.AnswerOption;
import com.masterforge.entity.Question;
import com.masterforge.entity.Quiz;
import com.masterforge.entity.Skill;
import java.util.Comparator;
import org.springframework.stereotype.Component;

@Component
public class QuizMapper {

    public Quiz toEntity(Skill skill, CreateQuizRequest request) {
        return createQuiz(skill, request.title(), request.description(), request.questions());
    }

    public void replaceContent(Quiz quiz, UpdateQuizRequest request) {
        quiz.updateDetails(request.title(), request.description());
        addQuestions(quiz, request.questions());
    }

    public QuizResponse toResponse(Quiz quiz) {
        var questions = quiz.getQuestions().stream()
                .sorted(Comparator.comparingInt(Question::getPosition))
                .map(question -> new QuestionResponse(question.getId(), question.getContent(), question.getPosition(),
                        question.getOptions().stream()
                                .sorted(Comparator.comparingInt(AnswerOption::getPosition))
                                .map(this::toResponse)
                                .toList()))
                .toList();
        return new QuizResponse(quiz.getId(), quiz.getSkill().getId(), quiz.getTitle(), quiz.getDescription(),
                questions, quiz.getCreatedAt(), quiz.getUpdatedAt());
    }

    private Quiz createQuiz(Skill skill, String title, String description, java.util.List<QuestionRequest> requests) {
        Quiz quiz = new Quiz(skill, title, description);
        addQuestions(quiz, requests);
        return quiz;
    }

    private void addQuestions(Quiz quiz, java.util.List<QuestionRequest> requests) {
        for (QuestionRequest questionRequest : requests) {
            Question question = new Question(questionRequest.content(), questionRequest.order());
            for (AnswerOptionRequest optionRequest : questionRequest.options()) {
                question.addOption(new AnswerOption(optionRequest.content(), optionRequest.order(),
                        Boolean.TRUE.equals(optionRequest.isCorrect())));
            }
            quiz.addQuestion(question);
        }
    }

    private AnswerOptionResponse toResponse(AnswerOption option) {
        return new AnswerOptionResponse(option.getId(), option.getContent(), option.getPosition(), option.isCorrect());
    }
}
