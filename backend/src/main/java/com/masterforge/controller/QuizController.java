package com.masterforge.controller;

import com.masterforge.dto.request.CreateQuizRequest;
import com.masterforge.dto.request.UpdateQuizRequest;
import com.masterforge.dto.response.QuizResponse;
import com.masterforge.service.QuizService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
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
@Tag(name = "Quizzes", description = "Create and view QCM content associated with Skills.")
public class QuizController {
    private static final String CREATE_REQUEST_EXAMPLE = """
            {
              "title": "Java Fundamentals QCM",
              "description": "Evaluate understanding of Java fundamentals.",
              "questions": [
                {
                  "content": "Which of the following are Java primitive types?",
                  "order": 1,
                  "options": [
                    { "content": "int", "order": 1, "isCorrect": true },
                    { "content": "String", "order": 2, "isCorrect": false },
                    { "content": "boolean", "order": 3, "isCorrect": true },
                    { "content": "ArrayList", "order": 4, "isCorrect": false }
                  ]
                }
              ]
            }
            """;
    private static final String UPDATE_REQUEST_EXAMPLE = """
            {
              "title": "Java Fundamentals QCM — revised",
              "description": "Complete replacement content.",
              "questions": [
                {
                  "content": "Which keyword declares a constant variable?",
                  "order": 1,
                  "options": [
                    { "content": "final", "order": 1, "isCorrect": true },
                    { "content": "static", "order": 2, "isCorrect": false },
                    { "content": "constant", "order": 3, "isCorrect": false },
                    { "content": "immutable", "order": 4, "isCorrect": false }
                  ]
                }
              ]
            }
            """;
    private static final String QUIZ_RESPONSE_EXAMPLE = """
            {
              "id": 42,
              "skillId": 12,
              "title": "Java Fundamentals QCM",
              "description": "Evaluate understanding of Java fundamentals.",
              "questions": [
                {
                  "id": 81,
                  "content": "Which of the following are Java primitive types?",
                  "order": 1,
                  "options": [
                    { "id": 101, "content": "int", "order": 1, "isCorrect": true },
                    { "id": 102, "content": "String", "order": 2, "isCorrect": false },
                    { "id": 103, "content": "boolean", "order": 3, "isCorrect": true },
                    { "id": 104, "content": "ArrayList", "order": 4, "isCorrect": false }
                  ]
                }
              ],
              "createdAt": "2026-12-05T10:30:00Z",
              "updatedAt": "2026-12-05T10:30:00Z"
            }
            """;
    private static final String QUIZ_LIST_RESPONSE_EXAMPLE = "[" + QUIZ_RESPONSE_EXAMPLE + "]";

    private final QuizService service;

    public QuizController(QuizService service) { this.service = service; }

    @PostMapping("/skills/{skillId}/quizzes")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a Quiz for a Skill", description = "Creates one Quiz for the specified Skill with all ordered questions and answer options in one transaction. Each question requires exactly four options and at least one correct option. Only the class owner can manage it.")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Quiz title, optional description, and its complete question/option content.",
            required = true,
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = CreateQuizRequest.class),
                    examples = @ExampleObject(name = "Nested QCM", value = CREATE_REQUEST_EXAMPLE)))
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Quiz and its nested content created.",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = QuizResponse.class),
                        examples = @ExampleObject(name = "Created Quiz", value = QUIZ_RESPONSE_EXAMPLE))),
        @ApiResponse(responseCode = "400", description = "Validation failed: title/question/option text is blank or too long, an order is below 1 or duplicated, a question does not have exactly four options, or no option is correct."),
        @ApiResponse(responseCode = "401", description = "Authentication is required."),
        @ApiResponse(responseCode = "403", description = "Only the owner of the containing class can manage the Quiz."),
        @ApiResponse(responseCode = "404", description = "Skill not found."),
        @ApiResponse(responseCode = "409", description = "The Skill already has a Quiz.")})
    public QuizResponse create(@Parameter(description = "ID of the Skill that will own the Quiz.", example = "12", required = true) @PathVariable Long skillId,
            @Valid @RequestBody CreateQuizRequest request, Authentication auth) {
        return service.create(skillId, request, auth.getName());
    }

    @GetMapping("/skills/{skillId}/quizzes")
    @Operation(summary = "List a Skill's Quizzes", description = "Returns the management Quiz for this Skill when one exists (the current model permits zero or one). Correct-answer flags are visible to the class owner only.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Quizzes belonging to the Skill.",
                content = @Content(mediaType = "application/json",
                        array = @ArraySchema(schema = @Schema(implementation = QuizResponse.class)),
                        examples = @ExampleObject(name = "Quiz list", value = QUIZ_LIST_RESPONSE_EXAMPLE))),
        @ApiResponse(responseCode = "401", description = "Authentication is required."),
        @ApiResponse(responseCode = "403", description = "Only the owner of the containing class can view management data."),
        @ApiResponse(responseCode = "404", description = "Skill not found.")})
    public List<QuizResponse> listBySkill(@Parameter(description = "Skill whose management Quizzes will be listed.", example = "12", required = true) @PathVariable Long skillId,
            Authentication auth) {
        return service.listBySkill(skillId, auth.getName());
    }

    @PutMapping("/quizzes/{id}")
    @Operation(summary = "Replace a Quiz's complete content", description = "Replaces the title, description, questions, and options with the submitted payload. Omitted existing questions/options are deleted; submitted questions/options receive new IDs. The Quiz ID and Skill association remain unchanged. Only the class owner can update the Quiz, and content is immutable once attempts exist.")
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Complete replacement content. Every question must include exactly four options and at least one correct option.",
            required = true,
            content = @Content(mediaType = "application/json", schema = @Schema(implementation = UpdateQuizRequest.class),
                    examples = @ExampleObject(name = "Replace Quiz content", value = UPDATE_REQUEST_EXAMPLE)))
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Quiz content replaced.",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = QuizResponse.class),
                        examples = @ExampleObject(name = "Updated Quiz", value = QUIZ_RESPONSE_EXAMPLE))),
        @ApiResponse(responseCode = "400", description = "Validation failed or a question/option order is duplicated."),
        @ApiResponse(responseCode = "401", description = "Authentication is required."),
        @ApiResponse(responseCode = "403", description = "Only the owner of the containing class can update the Quiz."),
        @ApiResponse(responseCode = "404", description = "Quiz not found."),
        @ApiResponse(responseCode = "409", description = "Quiz content conflicts with an existing constraint or already has attempts and must remain immutable.")})
    public QuizResponse update(@Parameter(description = "ID of the Quiz to replace.", example = "42", required = true) @PathVariable Long id,
            @Valid @RequestBody UpdateQuizRequest request, Authentication auth) {
        return service.update(id, request, auth.getName());
    }

    @GetMapping("/quizzes/{id}")
    @Operation(summary = "Get a Quiz", description = "Returns full owner-facing management details, including correct answers.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Quiz details.",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = QuizResponse.class),
                        examples = @ExampleObject(name = "Quiz management response", value = QUIZ_RESPONSE_EXAMPLE))),
        @ApiResponse(responseCode = "401", description = "Authentication is required."),
        @ApiResponse(responseCode = "403", description = "Only the owner of the containing class can view management data."),
        @ApiResponse(responseCode = "404", description = "Quiz not found.")})
    public QuizResponse get(@Parameter(description = "ID of the Quiz to retrieve.", example = "42", required = true) @PathVariable Long id, Authentication auth) {
        return service.getById(id, auth.getName());
    }

    @DeleteMapping("/quizzes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Delete a Quiz", description = "Deletes the Quiz and its Questions and AnswerOptions only when no attempts exist. The associated Skill is preserved. Only the class owner can delete it.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Quiz and its nested content deleted."),
        @ApiResponse(responseCode = "401", description = "Authentication is required."),
        @ApiResponse(responseCode = "403", description = "Only the owner of the containing class can delete the Quiz."),
        @ApiResponse(responseCode = "404", description = "Quiz not found."),
        @ApiResponse(responseCode = "409", description = "Quiz content cannot be deleted after attempts have been recorded.")})
    public void delete(@Parameter(description = "ID of the Quiz to delete.", example = "42", required = true) @PathVariable Long id, Authentication auth) {
        service.delete(id, auth.getName());
    }
}
