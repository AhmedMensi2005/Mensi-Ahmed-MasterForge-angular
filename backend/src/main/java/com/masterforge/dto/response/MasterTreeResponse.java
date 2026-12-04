package com.masterforge.dto.response;

import com.masterforge.enums.Visibility;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

@Schema(description = "MasterTree details and its class reference.")
public record MasterTreeResponse(
        Long id,
        Long classId,
        String title,
        String description,
        String iconUrl,
        Visibility visibility,
        Instant createdAt,
        Instant updatedAt) { }
