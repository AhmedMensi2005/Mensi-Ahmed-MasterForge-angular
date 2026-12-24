package com.masterforge.service;

import com.masterforge.entity.MasterTree;
import com.masterforge.entity.User;

public interface RoadmapAccessService {
    void requireLearnerAccess(User user, MasterTree tree, String forbiddenMessage);
}
