package com.masterforge.service;

import com.masterforge.dto.request.SkillRequest;
import com.masterforge.dto.response.SkillResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface SkillService {
    Page<SkillResponse> listByMasterTree(Long masterTreeId, String authenticatedEmail, Pageable pageable);
    SkillResponse getById(Long skillId, String authenticatedEmail);
    SkillResponse create(Long masterTreeId, SkillRequest request, String authenticatedEmail);
    SkillResponse update(Long skillId, SkillRequest request, String authenticatedEmail);
    void delete(Long skillId, String authenticatedEmail);
}
