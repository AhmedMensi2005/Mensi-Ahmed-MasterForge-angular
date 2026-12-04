package com.masterforge.service;

import com.masterforge.dto.request.JoinClassRequest;
import com.masterforge.dto.request.LearningClassRequest;
import com.masterforge.dto.response.ClassMemberResponse;
import com.masterforge.dto.response.JoinCodeResponse;
import com.masterforge.dto.response.LearningClassResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface LearningClassService {

    Page<LearningClassResponse> listAccessible(String authenticatedEmail, Pageable pageable);

    Page<LearningClassResponse> listJoined(String authenticatedEmail, Pageable pageable);

    LearningClassResponse getMyClass(String authenticatedEmail);

    LearningClassResponse getById(Long classId, String authenticatedEmail);

    LearningClassResponse create(LearningClassRequest request, String authenticatedEmail);

    LearningClassResponse update(Long classId, LearningClassRequest request, String authenticatedEmail);

    void delete(Long classId, String authenticatedEmail);

    Page<ClassMemberResponse> listMembers(Long classId, String authenticatedEmail, Pageable pageable);

    LearningClassResponse join(JoinClassRequest request, String authenticatedEmail);

    void leave(Long classId, String authenticatedEmail);

    JoinCodeResponse getJoinCode(Long classId, String authenticatedEmail);

    JoinCodeResponse regenerateJoinCode(Long classId, String authenticatedEmail);
}
