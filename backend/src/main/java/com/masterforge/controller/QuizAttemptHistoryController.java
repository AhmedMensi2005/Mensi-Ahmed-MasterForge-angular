package com.masterforge.controller;

import com.masterforge.dto.response.QuizAttemptHistoryResponse;
import com.masterforge.service.QuizAttemptHistoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Quiz Attempts", description = "View the authenticated learner's own historical Quiz results.")
public class QuizAttemptHistoryController {

    private final QuizAttemptHistoryService historyService;

    public QuizAttemptHistoryController(QuizAttemptHistoryService historyService) {
        this.historyService = historyService;
    }

    @GetMapping("/skills/{skillId}/attempts")
    @Operation(summary = "List my attempts for a skill", description = "Returns only the authenticated learner's attempts for the skill's Quiz, newest first. Access is allowed for enrolled class members and for PUBLIC General Master roadmaps in PUBLIC or owned classes.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Page of the learner's attempts, including failed and passed results."),
        @ApiResponse(responseCode = "401", description = "Authentication is required."),
        @ApiResponse(responseCode = "403", description = "The learner cannot access this roadmap."),
        @ApiResponse(responseCode = "404", description = "Skill or its Quiz was not found.")
    })
    public Page<QuizAttemptHistoryResponse> listForSkill(
            @Parameter(description = "Skill ID") @PathVariable Long skillId,
            Authentication authentication,
            @ParameterObject @PageableDefault(size = 20) Pageable pageable) {
        return historyService.listForSkill(skillId, authentication.getName(), pageable);
    }

    @GetMapping("/quizzes/{quizId}/attempts/me")
    @Operation(summary = "List my attempts for a Quiz", description = "Returns only the authenticated learner's attempts for this Quiz, newest first. Access is allowed for enrolled class members and for PUBLIC General Master roadmaps in PUBLIC or owned classes.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Page of the learner's attempts, including failed and passed results."),
        @ApiResponse(responseCode = "401", description = "Authentication is required."),
        @ApiResponse(responseCode = "403", description = "The learner cannot access this roadmap."),
        @ApiResponse(responseCode = "404", description = "Quiz was not found.")
    })
    public Page<QuizAttemptHistoryResponse> listForQuiz(
            @Parameter(description = "Quiz ID") @PathVariable Long quizId,
            Authentication authentication,
            @ParameterObject @PageableDefault(size = 20) Pageable pageable) {
        return historyService.listForQuiz(quizId, authentication.getName(), pageable);
    }
}
