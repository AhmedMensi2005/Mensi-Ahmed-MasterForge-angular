package com.masterforge.controller;

import com.masterforge.dto.request.JoinClassRequest;
import com.masterforge.dto.request.LearningClassRequest;
import com.masterforge.dto.response.ClassMemberResponse;
import com.masterforge.dto.response.JoinCodeResponse;
import com.masterforge.dto.response.LearningClassResponse;
import com.masterforge.service.LearningClassService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springdoc.core.annotations.ParameterObject;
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
@RequestMapping("/api/classes")
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Learning Classes", description = "Manage one owned class per user and join other classes.")
public class LearningClassController {

    private final LearningClassService learningClassService;

    public LearningClassController(LearningClassService learningClassService) {
        this.learningClassService = learningClassService;
    }

    @GetMapping
    @Operation(summary = "List accessible classes", description = "Lists public classes and classes owned or joined by the current user.")
    @ApiResponse(responseCode = "200", description = "A page of accessible classes.")
    public Page<LearningClassResponse> listAccessible(
            Authentication authentication,
            @ParameterObject @PageableDefault(size = 20, sort = "name") Pageable pageable) {
        return learningClassService.listAccessible(authentication.getName(), pageable);
    }

    @GetMapping("/my-class")
    @Operation(summary = "Get my class", description = "Returns the class owned by the current user, including its join code.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "The current user's owned class."),
        @ApiResponse(responseCode = "404", description = "The current user does not own a class yet.")
    })
    public LearningClassResponse getMyClass(Authentication authentication) {
        return learningClassService.getMyClass(authentication.getName());
    }

    @GetMapping("/joined")
    @Operation(summary = "List joined classes", description = "Lists classes the current user joined as a member.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "A page of joined classes."),
        @ApiResponse(responseCode = "401", description = "Authentication is required.")
    })
    public Page<LearningClassResponse> listJoined(
            Authentication authentication,
            @ParameterObject @PageableDefault(size = 20, sort = "name") Pageable pageable) {
        return learningClassService.listJoined(authentication.getName(), pageable);
    }

    @GetMapping("/{classId}")
    @Operation(summary = "Get a class", description = "Returns public classes and private classes the current user owns or joined.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Class details. The join code is present only for its owner."),
        @ApiResponse(responseCode = "401", description = "Authentication is required."),
        @ApiResponse(responseCode = "403", description = "The current user cannot access this private class."),
        @ApiResponse(responseCode = "404", description = "Class not found.")
    })
    public LearningClassResponse getById(
            @Parameter(description = "ID of the requested class.") @PathVariable Long classId,
            Authentication authentication) {
        return learningClassService.getById(classId, authentication.getName());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create my class", description = "Creates the current user's only class and generates its join code on the server.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Class created with a unique join code."),
        @ApiResponse(responseCode = "400", description = "Request fields failed validation."),
        @ApiResponse(responseCode = "409", description = "The current user already owns a class.")
    })
    public LearningClassResponse create(
            @Valid @RequestBody LearningClassRequest request,
            Authentication authentication) {
        return learningClassService.create(request, authentication.getName());
    }

    @PutMapping("/{classId}")
    @Operation(summary = "Update my class", description = "Updates class details. The join code cannot be edited here.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Class updated."),
        @ApiResponse(responseCode = "400", description = "Request fields failed validation."),
        @ApiResponse(responseCode = "403", description = "Only the owner can update the class."),
        @ApiResponse(responseCode = "404", description = "Class not found.")
    })
    public LearningClassResponse update(
            @Parameter(description = "ID of the class to update.") @PathVariable Long classId,
            @Valid @RequestBody LearningClassRequest request,
            Authentication authentication) {
        return learningClassService.update(classId, request, authentication.getName());
    }

    @DeleteMapping("/{classId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete my class", description = "Deletes an owned class only when it has no members or MasterTrees.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Class deleted."),
        @ApiResponse(responseCode = "403", description = "Only the owner can delete the class."),
        @ApiResponse(responseCode = "404", description = "Class not found."),
        @ApiResponse(responseCode = "409", description = "Remove class members and MasterTrees before deleting the class.")
    })
    public void delete(
            @Parameter(description = "ID of the class to delete.") @PathVariable Long classId,
            Authentication authentication) {
        learningClassService.delete(classId, authentication.getName());
    }

    @GetMapping("/{classId}/members")
    @Operation(summary = "List class members", description = "Lists members for the owner or an enrolled member.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "A page of public member profiles."),
        @ApiResponse(responseCode = "401", description = "Authentication is required."),
        @ApiResponse(responseCode = "403", description = "Only class owners and members can view members."),
        @ApiResponse(responseCode = "404", description = "Class not found.")
    })
    public Page<ClassMemberResponse> listMembers(
            @Parameter(description = "ID of the class whose members are listed.") @PathVariable Long classId,
            Authentication authentication,
            @ParameterObject @PageableDefault(size = 20, sort = "joinedAt") Pageable pageable) {
        return learningClassService.listMembers(classId, authentication.getName(), pageable);
    }

    @PostMapping("/join")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Join a class by code", description = "Normalizes the supplied code and enrolls the authenticated user.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "The user joined the class."),
        @ApiResponse(responseCode = "400", description = "Join code format is invalid."),
        @ApiResponse(responseCode = "401", description = "Authentication is required."),
        @ApiResponse(responseCode = "404", description = "No class has this join code."),
        @ApiResponse(responseCode = "409", description = "The user owns this class or is already enrolled.")
    })
    public LearningClassResponse join(
            @Valid @RequestBody JoinClassRequest request,
            Authentication authentication) {
        return learningClassService.join(request, authentication.getName());
    }

    @DeleteMapping("/{classId}/members/me")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Leave a class", description = "Removes the authenticated user's enrollment.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Membership removed."),
        @ApiResponse(responseCode = "401", description = "Authentication is required."),
        @ApiResponse(responseCode = "404", description = "Class or membership not found.")
    })
    public void leave(
            @Parameter(description = "ID of the class to leave.") @PathVariable Long classId,
            Authentication authentication) {
        learningClassService.leave(classId, authentication.getName());
    }

    @GetMapping("/{classId}/join-code")
    @Operation(summary = "View my class join code", description = "Only the class owner can see the active join code.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Active class join code."),
        @ApiResponse(responseCode = "403", description = "Only the owner can view the code."),
        @ApiResponse(responseCode = "404", description = "Class not found.")
    })
    public JoinCodeResponse getJoinCode(
            @Parameter(description = "ID of the owned class.") @PathVariable Long classId,
            Authentication authentication) {
        return learningClassService.getJoinCode(classId, authentication.getName());
    }

    @PostMapping("/{classId}/regenerate-join-code")
    @Operation(summary = "Regenerate my class join code", description = "Invalidates the previous code without changing any member enrollments.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "New active code created."),
        @ApiResponse(responseCode = "403", description = "Only the owner can regenerate the code."),
        @ApiResponse(responseCode = "404", description = "Class not found.")
    })
    public JoinCodeResponse regenerateJoinCode(
            @Parameter(description = "ID of the owned class.") @PathVariable Long classId,
            Authentication authentication) {
        return learningClassService.regenerateJoinCode(classId, authentication.getName());
    }
}
