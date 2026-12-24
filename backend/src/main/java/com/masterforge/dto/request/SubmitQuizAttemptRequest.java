package com.masterforge.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.List;

@Schema(description = "Submitted answers. User identity, score, and rewards are derived by the backend.")
public record SubmitQuizAttemptRequest(
        @NotNull List<@NotNull @Valid SubmittedQuestionAnswer> answers) {

    @Schema(description = "Selected options for one question. Omitted questions are recorded as unanswered.")
    public record SubmittedQuestionAnswer(
            @NotNull Long questionId,
            @NotNull List<@NotNull Long> selectedOptionIds) { }
}
