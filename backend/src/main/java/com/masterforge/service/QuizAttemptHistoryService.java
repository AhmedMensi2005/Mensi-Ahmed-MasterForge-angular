package com.masterforge.service;

import com.masterforge.dto.response.QuizAttemptHistoryResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface QuizAttemptHistoryService {
    Page<QuizAttemptHistoryResponse> listForSkill(Long skillId, String authenticatedEmail, Pageable pageable);

    Page<QuizAttemptHistoryResponse> listForQuiz(Long quizId, String authenticatedEmail, Pageable pageable);
}
