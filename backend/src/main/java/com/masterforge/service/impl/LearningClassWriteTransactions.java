package com.masterforge.service.impl;

import com.masterforge.dto.request.LearningClassRequest;
import com.masterforge.entity.LearningClass;
import com.masterforge.entity.User;
import com.masterforge.repository.ClassEnrollmentRepository;
import com.masterforge.repository.LearningClassRepository;
import com.masterforge.repository.MasterTreeRepository;
import com.masterforge.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class LearningClassWriteTransactions {

    private final LearningClassRepository learningClassRepository;
    private final ClassEnrollmentRepository classEnrollmentRepository;
    private final UserRepository userRepository;
    private final MasterTreeRepository masterTreeRepository;

    public LearningClassWriteTransactions(
            LearningClassRepository learningClassRepository,
            ClassEnrollmentRepository classEnrollmentRepository,
            UserRepository userRepository,
            MasterTreeRepository masterTreeRepository) {
        this.learningClassRepository = learningClassRepository;
        this.classEnrollmentRepository = classEnrollmentRepository;
        this.userRepository = userRepository;
        this.masterTreeRepository = masterTreeRepository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public LearningClass create(Long ownerId, LearningClassRequest request, String joinCode) {
        User owner = userRepository.getReferenceById(ownerId);
        LearningClass learningClass = new LearningClass(
                owner,
                request.name().trim(),
                request.description() == null ? null : request.description().trim(),
                request.visibility(),
                joinCode);
        return learningClassRepository.saveAndFlush(learningClass);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public LearningClass update(Long classId, Long ownerId, LearningClassRequest request) {
        LearningClass learningClass = findOwnedClass(classId, ownerId);
        learningClass.updateDetails(
                request.name().trim(),
                request.description() == null ? null : request.description().trim(),
                request.visibility());
        return learningClassRepository.saveAndFlush(learningClass);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void delete(Long classId, Long ownerId) {
        LearningClass learningClass = findOwnedClass(classId, ownerId);
        if (classEnrollmentRepository.existsByLearningClassId(classId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A class with members cannot be deleted. Remove its members first.");
        }
        if (masterTreeRepository.existsByLearningClassId(classId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A class with MasterTrees cannot be deleted. Delete its MasterTrees first.");
        }
        learningClassRepository.delete(learningClass);
        learningClassRepository.flush();
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public LearningClass regenerateJoinCode(Long classId, Long ownerId, String joinCode) {
        LearningClass learningClass = findOwnedClass(classId, ownerId);
        learningClass.regenerateJoinCode(joinCode);
        return learningClassRepository.saveAndFlush(learningClass);
    }

    private LearningClass findOwnedClass(Long classId, Long ownerId) {
        LearningClass learningClass = learningClassRepository.findById(classId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Class not found."));
        if (!learningClass.getOwner().getId().equals(ownerId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the class owner can manage this class.");
        }
        return learningClass;
    }
}
