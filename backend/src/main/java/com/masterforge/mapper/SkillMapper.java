package com.masterforge.mapper;

import com.masterforge.dto.response.SkillResponse;
import com.masterforge.entity.Skill;
import org.springframework.stereotype.Component;

@Component
public class SkillMapper {
    public SkillResponse toResponse(Skill skill) {
        return new SkillResponse(skill.getId(), skill.getMasterTree().getId(), skill.getTitle(),
                skill.getDescription(), skill.getDifficulty(), skill.getXpReward(), skill.getPosition(),
                skill.isFinalMasterSkill(), skill.getCreatedAt(), skill.getUpdatedAt());
    }
}
