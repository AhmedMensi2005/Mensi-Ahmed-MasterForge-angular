package com.masterforge.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "Learner-facing Quiz content. It never contains correct-answer information.")
public record LearnerQuizResponse(Long id, String title, String description,
        List<LearnerQuizQuestionResponse> questions) { }
