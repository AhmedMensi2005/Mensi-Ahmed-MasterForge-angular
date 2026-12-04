package com.masterforge.service;

import com.masterforge.dto.request.MasterTreeRequest;
import com.masterforge.dto.response.MasterTreeResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface MasterTreeService {
    Page<MasterTreeResponse> listAccessible(String authenticatedEmail, Pageable pageable);
    MasterTreeResponse getById(Long treeId, String authenticatedEmail);
    Page<MasterTreeResponse> listByClass(Long classId, String authenticatedEmail, Pageable pageable);
    MasterTreeResponse create(Long classId, MasterTreeRequest request, String authenticatedEmail);
    MasterTreeResponse update(Long treeId, MasterTreeRequest request, String authenticatedEmail);
    void delete(Long treeId, String authenticatedEmail);
}
