package com.masterforge.controller;

import com.masterforge.dto.request.SubmitQuizAttemptRequest;
import com.masterforge.dto.response.QuizAttemptResultResponse;
import com.masterforge.service.QuizAttemptService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.Authentication;

@RestController
@RequestMapping("/api/quizzes")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Quiz Attempts", description = "Submit answers and receive backend-calculated results and rewards.")
public class QuizAttemptController {

    private static final String SUBMISSION_EXAMPLE = """
            {"answers":[{"questionId":81,"selectedOptionIds":[101,103]},{"questionId":82,"selectedOptionIds":[108]}]}
            """;

    private final QuizAttemptService attemptService;

    public QuizAttemptController(QuizAttemptService attemptService) {
        this.attemptService = attemptService;
    }

    @PostMapping("/{quizId}/attempts")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Submit a Quiz attempt", description = "The backend validates roadmap access, question and option ownership, compares exact option sets, calculates the score, and awards a skill only when the score is strictly greater than 90%. Enrolled class members and learners on PUBLIC General Master roadmaps in PUBLIC or owned classes may submit.")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Selected option IDs grouped by question. Do not include user, score, pass/fail, skill, or badge IDs. Omitted questions count as unanswered.",
            required = true,
            content = @io.swagger.v3.oas.annotations.media.Content(mediaType = "application/json",
                    schema = @Schema(implementation = SubmitQuizAttemptRequest.class),
                    examples = @ExampleObject(name = "Submit selected answers", value = SUBMISSION_EXAMPLE)))
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Attempt stored and result calculated.",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = QuizAttemptResultResponse.class))),
        @ApiResponse(responseCode = "400", description = "A question or option is duplicated or does not belong to this Quiz."),
        @ApiResponse(responseCode = "401", description = "Authentication is required."),
        @ApiResponse(responseCode = "403", description = "The user cannot access this roadmap, or the skill is locked."),
        @ApiResponse(responseCode = "404", description = "Quiz not found."),
        @ApiResponse(responseCode = "409", description = "Quiz content is invalid for learner attempts.")
    })
    public QuizAttemptResultResponse submit(
            @Parameter(description = "ID of the Quiz to answer.") @PathVariable Long quizId,
            @Valid @RequestBody SubmitQuizAttemptRequest request,
            Authentication authentication) {
        return attemptService.submit(quizId, request, authentication.getName());
    }
}
