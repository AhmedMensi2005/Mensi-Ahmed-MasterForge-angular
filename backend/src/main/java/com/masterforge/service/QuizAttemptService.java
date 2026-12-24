package com.masterforge.service;

import com.masterforge.dto.request.SubmitQuizAttemptRequest;
import com.masterforge.dto.response.QuizAttemptResultResponse;

public interface QuizAttemptService {
    QuizAttemptResultResponse submit(Long quizId, SubmitQuizAttemptRequest request, String authenticatedEmail);
}
