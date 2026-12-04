package com.masterforge.dto.request;

import com.masterforge.enums.Difficulty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Skill roadmap details. The MasterTree is assigned by the server.")
public record SkillRequest(
        @NotBlank @Size(max = 150) @Schema(example = "Components and Templates") String title,
        @Size(max = 5000) @Schema(example = "Build reusable Angular views.") String description,
        @NotNull @Schema(example = "BEGINNER") Difficulty difficulty,
        @Min(0) @Schema(example = "50", minimum = "0") int xpReward,
        @Min(1) @Schema(example = "1", minimum = "1") int position,
        @Schema(example = "false") boolean finalMasterSkill) { }
