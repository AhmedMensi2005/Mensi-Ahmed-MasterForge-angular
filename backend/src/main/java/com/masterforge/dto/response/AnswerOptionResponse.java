package com.masterforge.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "An answer option in the owner-facing Quiz editor.")
public record AnswerOptionResponse(
        @Schema(description = "Answer option ID.", example = "101") Long id,
        @Schema(description = "Option text.", example = "int") String content,
        @Schema(description = "Display order within the question.", example = "1", minimum = "1") int order,
        @Schema(description = "Correctness flag for the class owner's management view. Learner responses must omit this field.", example = "true") boolean isCorrect) { }
