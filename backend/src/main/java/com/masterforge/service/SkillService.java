package com.masterforge.service;

import com.masterforge.dto.request.SkillRequest;
import com.masterforge.dto.response.SkillResponse;
import com.masterforge.dto.response.SkillPrerequisiteResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface SkillService {
    Page<SkillResponse> listByMasterTree(Long masterTreeId, String authenticatedEmail, Pageable pageable);
    SkillResponse getById(Long skillId, String authenticatedEmail);
    SkillResponse create(Long masterTreeId, SkillRequest request, String authenticatedEmail);
    SkillResponse update(Long skillId, SkillRequest request, String authenticatedEmail);
    void delete(Long skillId, String authenticatedEmail);
    Page<SkillResponse> listPrerequisites(Long skillId, String authenticatedEmail, Pageable pageable);
    Page<SkillResponse> listDependents(Long skillId, String authenticatedEmail, Pageable pageable);
    SkillPrerequisiteResponse addPrerequisite(Long skillId, Long prerequisiteSkillId, String authenticatedEmail);
    void removePrerequisite(Long skillId, Long prerequisiteSkillId, String authenticatedEmail);
}
