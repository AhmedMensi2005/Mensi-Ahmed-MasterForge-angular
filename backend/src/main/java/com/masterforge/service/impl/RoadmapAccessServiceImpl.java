package com.masterforge.service.impl;

import com.masterforge.entity.MasterTree;
import com.masterforge.entity.User;
import com.masterforge.enums.Visibility;
import com.masterforge.repository.ClassEnrollmentRepository;
import com.masterforge.service.RoadmapAccessService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class RoadmapAccessServiceImpl implements RoadmapAccessService {

    private final ClassEnrollmentRepository enrollmentRepository;

    public RoadmapAccessServiceImpl(ClassEnrollmentRepository enrollmentRepository) {
        this.enrollmentRepository = enrollmentRepository;
    }

    @Override
    public void requireLearnerAccess(User user, MasterTree tree, String forbiddenMessage) {
        boolean enrolled = enrollmentRepository.existsByUserIdAndLearningClassId(
                user.getId(), tree.getLearningClass().getId());
        if (enrolled) {
            return;
        }
        boolean generalMasterRoadmap = tree.getVisibility() == Visibility.PUBLIC
                && (tree.getLearningClass().getVisibility() == Visibility.PUBLIC
                        || tree.getLearningClass().getOwner().getId().equals(user.getId()));
        if (!generalMasterRoadmap) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, forbiddenMessage);
        }
    }
}
