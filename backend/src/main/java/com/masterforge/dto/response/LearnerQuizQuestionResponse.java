package com.masterforge.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "A learner-visible question with its ordered options.")
public record LearnerQuizQuestionResponse(Long id, String content, int order,
        List<LearnerQuizOptionResponse> options) { }
