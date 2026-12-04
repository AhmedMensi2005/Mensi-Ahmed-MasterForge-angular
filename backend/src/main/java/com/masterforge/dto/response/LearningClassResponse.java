package com.masterforge.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.masterforge.enums.Visibility;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

@Schema(description = "A class. The joinCode property is omitted for non-owners.")
public record LearningClassResponse(
        Long id,
        String name,
        String description,
        Visibility visibility,
        Long ownerId,
        Instant createdAt,
        Instant updatedAt,
        @JsonInclude(JsonInclude.Include.NON_NULL)
                @Schema(description = "Present only when the authenticated user owns this class.", example = "MF7K9P2X")
                String joinCode) {
}
