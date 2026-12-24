package com.masterforge.controller;

import com.masterforge.dto.response.LearnerQuizResponse;
import com.masterforge.service.LearnerQuizService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/skills")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Learner Quizzes", description = "Retrieve Quiz content without exposing its answer key.")
public class LearnerQuizController {

    private final LearnerQuizService learnerQuizService;

    public LearnerQuizController(LearnerQuizService learnerQuizService) {
        this.learnerQuizService = learnerQuizService;
    }

    @GetMapping("/{skillId}/quiz")
    @Operation(summary = "Get a learner Quiz", description = "Returns ordered questions and four ordered options per question. Correct-answer fields are omitted. Access is allowed for enrolled class members and for PUBLIC General Master roadmaps in PUBLIC classes or owned classes. Learners can retake a Quiz for an already earned skill.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Learner-safe Quiz content."),
        @ApiResponse(responseCode = "401", description = "Authentication is required."),
        @ApiResponse(responseCode = "403", description = "The user cannot access this roadmap, or the skill is still locked."),
        @ApiResponse(responseCode = "404", description = "Skill or associated Quiz not found."),
        @ApiResponse(responseCode = "409", description = "The Quiz content does not meet the learner format requirements.")
    })
    public LearnerQuizResponse getForSkill(
            @Parameter(description = "ID of the skill whose Quiz is requested.") @PathVariable Long skillId,
            Authentication authentication) {
        return learnerQuizService.getForSkill(skillId, authentication.getName());
    }
}
