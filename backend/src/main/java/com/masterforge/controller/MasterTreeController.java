package com.masterforge.controller;

import com.masterforge.dto.request.MasterTreeRequest;
import com.masterforge.dto.response.MasterTreeResponse;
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
    @Operation(summary = "List accessible MasterTrees")
    @ApiResponse(responseCode = "200", description = "Page of public or class-accessible learning paths.")
    public Page<MasterTreeResponse> list(Authentication auth,
            @ParameterObject @PageableDefault(size = 20, sort = "title") Pageable pageable) {
        return service.listAccessible(auth.getName(), pageable);
    }

    @GetMapping("/mastertrees/{id}")
    @Operation(summary = "Get a MasterTree")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "MasterTree details."),
        @ApiResponse(responseCode = "403", description = "Class is not accessible."),
        @ApiResponse(responseCode = "404", description = "MasterTree not found.")})
    public MasterTreeResponse get(@Parameter(description = "MasterTree ID") @PathVariable Long id, Authentication auth) {
        return service.getById(id, auth.getName());
    }

    @GetMapping("/classes/{classId}/mastertrees")
    @Operation(summary = "List a class's MasterTrees")
    @ApiResponses({@ApiResponse(responseCode = "200", description = "Page of class learning paths."),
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
