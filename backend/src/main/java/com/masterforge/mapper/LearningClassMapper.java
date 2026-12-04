package com.masterforge.mapper;

import com.masterforge.dto.response.ClassMemberResponse;
import com.masterforge.dto.response.LearningClassResponse;
import com.masterforge.entity.ClassEnrollment;
import com.masterforge.entity.LearningClass;
import org.springframework.stereotype.Component;

@Component
public class LearningClassMapper {

    public LearningClassResponse toResponse(LearningClass learningClass, boolean includeJoinCode) {
        return new LearningClassResponse(
                learningClass.getId(),
                learningClass.getName(),
                learningClass.getDescription(),
                learningClass.getVisibility(),
                learningClass.getOwner().getId(),
                learningClass.getCreatedAt(),
                learningClass.getUpdatedAt(),
                includeJoinCode ? learningClass.getJoinCode() : null);
    }

    public ClassMemberResponse toMemberResponse(ClassEnrollment enrollment) {
        return new ClassMemberResponse(
                enrollment.getUser().getId(),
                enrollment.getUser().getName(),
                enrollment.getUser().getLastName(),
                enrollment.getUser().getUsername(),
                enrollment.getJoinedAt());
    }
}
