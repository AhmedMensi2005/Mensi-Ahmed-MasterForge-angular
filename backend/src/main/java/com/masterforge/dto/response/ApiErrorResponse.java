package com.masterforge.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.List;

@Schema(description = "Consistent error payload returned by every API endpoint.")
public record ApiErrorResponse(
        @Schema(description = "Time the error was produced.", example = "2026-12-05T10:30:00Z")
                Instant timestamp,
        @Schema(description = "HTTP status code.", example = "400")
                int status,
        @Schema(description = "HTTP status reason phrase.", example = "Bad Request")
                String error,
        @Schema(description = "Human-readable explanation that never contains stack traces or database details.",
                        example = "Request validation failed.")
                String message,
        @Schema(description = "Request path that produced the error.", example = "/api/classes")
                String path,
        @JsonInclude(JsonInclude.Include.NON_EMPTY)
        @Schema(description = "Per-field validation messages when the request body failed validation.")
                List<FieldErrorDetail> fieldErrors) {

    @Schema(description = "One invalid request field and the reason it was rejected.")
    public record FieldErrorDetail(
            @Schema(description = "Name of the invalid field.", example = "name")
                    String field,
            @Schema(description = "Validation message for the field.", example = "must not be blank")
                    String message) { }
}
