package com.masterforge.controller;

import com.masterforge.dto.response.MasterTreeProgressResponse;
import com.masterforge.service.MasterTreeProgressService;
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
@RequestMapping("/api/mastertrees")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Learner Progress", description = "Calculate skill and MasterTree progress for an enrolled class member or a learner on a public General Master roadmap.")
public class MasterTreeProgressController {

    private final MasterTreeProgressService progressService;

    public MasterTreeProgressController(MasterTreeProgressService progressService) {
        this.progressService = progressService;
    }

    @GetMapping("/{masterTreeId}/progress")
    @Operation(summary = "Get learner progress", description = "Returns earned, available, and locked skills for the authenticated user. Access is allowed for enrolled class members and for PUBLIC General Master roadmaps in PUBLIC classes or owned classes. A skill is available when all of its prerequisites are earned. A Quiz is required to attempt the skill, not to unlock its roadmap node.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Progress calculated from persisted earned skills."),
        @ApiResponse(responseCode = "401", description = "Authentication is required."),
        @ApiResponse(responseCode = "403", description = "The user is not enrolled and this MasterTree is not available in General Master."),
        @ApiResponse(responseCode = "404", description = "MasterTree not found.")
    })
    public MasterTreeProgressResponse getProgress(
            @Parameter(description = "ID of the MasterTree.") @PathVariable Long masterTreeId,
            Authentication authentication) {
        return progressService.getProgress(masterTreeId, authentication.getName());
    }
}
