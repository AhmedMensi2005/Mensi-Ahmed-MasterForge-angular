package com.masterforge.service;

import com.masterforge.dto.request.CreateQuizRequest;
import com.masterforge.dto.request.UpdateQuizRequest;
import com.masterforge.dto.response.QuizResponse;
import java.util.List;

public interface QuizService {
    QuizResponse create(Long skillId, CreateQuizRequest request, String authenticatedEmail);
    QuizResponse update(Long quizId, UpdateQuizRequest request, String authenticatedEmail);
    QuizResponse getById(Long quizId, String authenticatedEmail);
    List<QuizResponse> listBySkill(Long skillId, String authenticatedEmail);
    void delete(Long quizId, String authenticatedEmail);
}
