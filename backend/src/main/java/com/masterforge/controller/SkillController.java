package com.masterforge.controller;

import com.masterforge.dto.request.SkillRequest;
import com.masterforge.dto.response.SkillResponse;
import com.masterforge.service.SkillService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Skills", description = "Manage ordered skills and the final mastery skill in a MasterTree.")
public class SkillController {
    private final SkillService service;
    public SkillController(SkillService service) { this.service = service; }

    @GetMapping("/mastertrees/{masterTreeId}/skills")
    @Operation(summary = "List a MasterTree's skills", description = "Returns skills in roadmap position order.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Page of skills."),
        @ApiResponse(responseCode = "403", description = "The MasterTree is not accessible."),
        @ApiResponse(responseCode = "404", description = "MasterTree not found.")})
    public Page<SkillResponse> list(@Parameter(description = "MasterTree ID") @PathVariable Long masterTreeId,
            Authentication auth, @ParameterObject @PageableDefault(size = 50, sort = "position") Pageable pageable) {
        return service.listByMasterTree(masterTreeId, auth.getName(), pageable);
    }

    @GetMapping("/skills/{id}")
    @Operation(summary = "Get a skill")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Skill details."),
        @ApiResponse(responseCode = "403", description = "The MasterTree is not accessible."),
        @ApiResponse(responseCode = "404", description = "Skill not found.")})
    public SkillResponse get(@Parameter(description = "Skill ID") @PathVariable Long id, Authentication auth) {
        return service.getById(id, auth.getName());
    }

    @PostMapping("/mastertrees/{masterTreeId}/skills")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a skill", description = "Only the class owner can add a skill. Positions are unique, start at 1, and the final skill must be last.")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "Skill created."),
        @ApiResponse(responseCode = "400", description = "Invalid title, difficulty, XP reward, or position."),
        @ApiResponse(responseCode = "403", description = "Only the class owner can manage skills."),
        @ApiResponse(responseCode = "404", description = "MasterTree not found."),
        @ApiResponse(responseCode = "409", description = "Position is already used or final skill rules are violated.")})
    public SkillResponse create(@Parameter(description = "MasterTree ID") @PathVariable Long masterTreeId,
            @Valid @RequestBody SkillRequest request, Authentication auth) {
        return service.create(masterTreeId, request, auth.getName());
    }

    @PutMapping("/skills/{id}")
    @Operation(summary = "Update a skill", description = "Updates skill details without changing its MasterTree.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Skill updated."),
        @ApiResponse(responseCode = "400", description = "Invalid request fields."),
        @ApiResponse(responseCode = "403", description = "Only the class owner can manage skills."),
        @ApiResponse(responseCode = "404", description = "Skill not found."),
        @ApiResponse(responseCode = "409", description = "Position is already used or final skill rules are violated.")})
    public SkillResponse update(@Parameter(description = "Skill ID") @PathVariable Long id,
            @Valid @RequestBody SkillRequest request, Authentication auth) {
        return service.update(id, request, auth.getName());
    }

    @DeleteMapping("/skills/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a skill", description = "Only the class owner can delete the skill.")
    @ApiResponses({@ApiResponse(responseCode = "204", description = "Skill deleted."),
        @ApiResponse(responseCode = "403", description = "Only the class owner can manage skills."),
        @ApiResponse(responseCode = "404", description = "Skill not found."),
        @ApiResponse(responseCode = "409", description = "The skill is referenced by a prerequisite or learning record.")})
    public void delete(@Parameter(description = "Skill ID") @PathVariable Long id, Authentication auth) {
        service.delete(id, auth.getName());
    }
}
