package com.masterforge.service;

import com.masterforge.dto.response.LearnerQuizResponse;

public interface LearnerQuizService {
    LearnerQuizResponse getForSkill(Long skillId, String authenticatedEmail);
}
