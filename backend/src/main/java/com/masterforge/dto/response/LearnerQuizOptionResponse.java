package com.masterforge.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "A learner-visible answer option. Correctness is intentionally omitted.")
public record LearnerQuizOptionResponse(Long id, String content, int order) { }
