package com.masterforge.controller;

import com.masterforge.dto.request.MasterTreeRequest;
import com.masterforge.dto.response.MasterTreeResponse;
import com.masterforge.dto.response.PublicRoadmapResponse;
import com.masterforge.service.MasterTreeService;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "MasterTrees", description = "Create and manage learning paths inside owned classes.")
public class MasterTreeController {
    private final MasterTreeService service;
    public MasterTreeController(MasterTreeService service) { this.service = service; }

    @GetMapping("/mastertrees")
    @Operation(summary = "List accessible MasterTrees", description = "Lists public learning paths and paths in classes owned or joined by the current user.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Page of accessible learning paths."),
        @ApiResponse(responseCode = "401", description = "Authentication is required.")})
    public Page<MasterTreeResponse> list(Authentication auth,
            @ParameterObject @PageableDefault(size = 20, sort = "title") Pageable pageable) {
        return service.listAccessible(auth.getName(), pageable);
    }

    @GetMapping("/mastertrees/public")
    @Operation(summary = "List public roadmaps",
            description = "Lists public roadmaps available to the General Master catalog with the authenticated user's completion percentage and status: PUBLIC trees in PUBLIC classes and PUBLIC trees in classes owned or joined by the current user. Supports case-insensitive search over title and description, optional minimum/maximum skill-count filters, completion-status filter (NOT_STARTED, IN_PROGRESS, COMPLETED), and sorting by progress (default, most completed first), title, createdAt, updatedAt or id.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Page of public roadmaps with skill counts, earned skill counts, progress percentages and completion statuses."),
        @ApiResponse(responseCode = "400", description = "Invalid skill-count range, unsupported completion status or unsupported sort field."),
        @ApiResponse(responseCode = "401", description = "Authentication is required.")})
    public Page<PublicRoadmapResponse> listPublic(Authentication auth,
            @Parameter(description = "Case-insensitive text matched against roadmap title and description")
            @RequestParam(required = false) String search,
            @Parameter(description = "Minimum number of skills in the roadmap (0 or greater)")
            @RequestParam(required = false) Integer minSkills,
            @Parameter(description = "Maximum number of skills in the roadmap (0 or greater)")
            @RequestParam(required = false) Integer maxSkills,
            @Parameter(description = "Completion status filter for the authenticated user: NOT_STARTED, IN_PROGRESS or COMPLETED. Omit to include all statuses.")
            @RequestParam(required = false) String status,
            @ParameterObject @PageableDefault(size = 20) Pageable pageable) {
        return service.listPublicCatalog(auth.getName(), search, minSkills, maxSkills, status, pageable);
    }

    @GetMapping("/mastertrees/{id}")
    @Operation(summary = "Get a MasterTree", description = "Returns the tree when its class is public or the current user owns or joined its class.")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "MasterTree details."),
        @ApiResponse(responseCode = "401", description = "Authentication is required."),
        @ApiResponse(responseCode = "403", description = "Class is not accessible."),
        @ApiResponse(responseCode = "404", description = "MasterTree not found.")})
    public MasterTreeResponse get(@Parameter(description = "MasterTree ID") @PathVariable Long id, Authentication auth) {
        return service.getById(id, auth.getName());
    }

    @GetMapping("/classes/{classId}/mastertrees")
    @Operation(summary = "List a class's MasterTrees")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Page of class learning paths."),
        @ApiResponse(responseCode = "401", description = "Authentication is required."),
        @ApiResponse(responseCode = "403", description = "Class is not accessible."),
        @ApiResponse(responseCode = "404", description = "Class not found.")})
    public Page<MasterTreeResponse> listByClass(@Parameter(description = "Class ID") @PathVariable Long classId,
            Authentication auth, @ParameterObject @PageableDefault(size = 20, sort = "title") Pageable pageable) {
        return service.listByClass(classId, auth.getName(), pageable);
    }

    @PostMapping("/classes/{classId}/mastertrees")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a MasterTree in an owned class")
    @ApiResponses({@ApiResponse(responseCode = "201", description = "MasterTree created."),
        @ApiResponse(responseCode = "400", description = "Invalid request."),
        @ApiResponse(responseCode = "403", description = "Only the class owner can create trees."),
        @ApiResponse(responseCode = "404", description = "Class not found.")})
    public MasterTreeResponse create(@Parameter(description = "Class ID") @PathVariable Long classId,
            @Valid @RequestBody MasterTreeRequest request, Authentication auth) {
        return service.create(classId, request, auth.getName());
    }

    @PutMapping("/mastertrees/{id}")
    @Operation(summary = "Update a MasterTree")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "MasterTree updated."),
        @ApiResponse(responseCode = "403", description = "Only its class owner can update it."),
        @ApiResponse(responseCode = "404", description = "MasterTree not found.")})
    public MasterTreeResponse update(@Parameter(description = "MasterTree ID") @PathVariable Long id,
            @Valid @RequestBody MasterTreeRequest request, Authentication auth) {
        return service.update(id, request, auth.getName());
    }

    @DeleteMapping("/mastertrees/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a MasterTree")
    @ApiResponses({@ApiResponse(responseCode = "204", description = "MasterTree deleted."),
        @ApiResponse(responseCode = "403", description = "Only its class owner can delete it."),
        @ApiResponse(responseCode = "404", description = "MasterTree not found.")})
    public void delete(@Parameter(description = "MasterTree ID") @PathVariable Long id, Authentication auth) {
        service.delete(id, auth.getName());
    }
}
