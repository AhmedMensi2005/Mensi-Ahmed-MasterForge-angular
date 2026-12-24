package com.masterforge.service;

import com.masterforge.dto.response.MasterTreeProgressResponse;

public interface MasterTreeProgressService {
    MasterTreeProgressResponse getProgress(Long masterTreeId, String authenticatedEmail);
}
