package com.masterforge.mapper;

import com.masterforge.dto.response.MasterTreeResponse;
import com.masterforge.entity.MasterTree;
import org.springframework.stereotype.Component;

@Component
public class MasterTreeMapper {
    public MasterTreeResponse toResponse(MasterTree tree) {
        return new MasterTreeResponse(tree.getId(), tree.getLearningClass().getId(), tree.getTitle(),
                tree.getDescription(), tree.getIconUrl(), tree.getVisibility(), tree.getCreatedAt(), tree.getUpdatedAt());
    }
}
