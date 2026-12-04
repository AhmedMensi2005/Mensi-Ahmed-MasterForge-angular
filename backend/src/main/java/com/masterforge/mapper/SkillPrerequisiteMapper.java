package com.masterforge.mapper;

import com.masterforge.dto.response.SkillPrerequisiteResponse;
import com.masterforge.entity.SkillPrerequisite;
import org.springframework.stereotype.Component;

@Component
public class SkillPrerequisiteMapper {
    public SkillPrerequisiteResponse toResponse(SkillPrerequisite link) {
        return new SkillPrerequisiteResponse(link.getSkill().getId(), link.getPrerequisiteSkill().getId(), link.getCreatedAt());
    }
}
