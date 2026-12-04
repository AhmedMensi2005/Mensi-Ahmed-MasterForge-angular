package com.masterforge.service.impl;

import com.masterforge.dto.request.JoinClassRequest;
import com.masterforge.dto.request.LearningClassRequest;
import com.masterforge.dto.response.ClassMemberResponse;
import com.masterforge.dto.response.JoinCodeResponse;
import com.masterforge.dto.response.LearningClassResponse;
import com.masterforge.entity.ClassEnrollment;
import com.masterforge.entity.LearningClass;
import com.masterforge.entity.User;
import com.masterforge.enums.Visibility;
import com.masterforge.mapper.LearningClassMapper;
import com.masterforge.repository.ClassEnrollmentRepository;
import com.masterforge.repository.LearningClassRepository;
import com.masterforge.repository.UserRepository;
import com.masterforge.service.ClassJoinCodeGenerator;
import com.masterforge.service.LearningClassService;
import java.util.Locale;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class LearningClassServiceImpl implements LearningClassService {

    private static final int JOIN_CODE_ATTEMPTS = 10;
    private static final String JOIN_CODE_CONSTRAINT = "uk_learning_classes_join_code";
    private static final String OWNER_CONSTRAINT = "uk_learning_classes_owner_id";
    private static final String ENROLLMENT_CONSTRAINT = "uk_class_enrollments_user_class";

    private final LearningClassRepository learningClassRepository;
    private final ClassEnrollmentRepository classEnrollmentRepository;
    private final UserRepository userRepository;
    private final LearningClassMapper learningClassMapper;
    private final ClassJoinCodeGenerator joinCodeGenerator;
    private final LearningClassWriteTransactions writeTransactions;

    public LearningClassServiceImpl(
            LearningClassRepository learningClassRepository,
            ClassEnrollmentRepository classEnrollmentRepository,
            UserRepository userRepository,
            LearningClassMapper learningClassMapper,
            ClassJoinCodeGenerator joinCodeGenerator,
            LearningClassWriteTransactions writeTransactions) {
        this.learningClassRepository = learningClassRepository;
        this.classEnrollmentRepository = classEnrollmentRepository;
        this.userRepository = userRepository;
        this.learningClassMapper = learningClassMapper;
        this.joinCodeGenerator = joinCodeGenerator;
        this.writeTransactions = writeTransactions;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LearningClassResponse> listAccessible(String authenticatedEmail, Pageable pageable) {
        User user = currentUser(authenticatedEmail);
        return learningClassRepository.findAccessibleToUser(user.getId(), pageable)
                .map(learningClass -> learningClassMapper.toResponse(
                        learningClass,
                        learningClass.getOwner().getId().equals(user.getId())));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<LearningClassResponse> listJoined(String authenticatedEmail, Pageable pageable) {
        User user = currentUser(authenticatedEmail);
        return learningClassRepository.findJoinedByUser(user.getId(), pageable)
                .map(learningClass -> learningClassMapper.toResponse(
                        learningClass,
                        learningClass.getOwner().getId().equals(user.getId())));
    }

    @Override
    @Transactional(readOnly = true)
    public LearningClassResponse getMyClass(String authenticatedEmail) {
        User user = currentUser(authenticatedEmail);
        LearningClass learningClass = learningClassRepository.findByOwnerId(user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "You do not own a class yet."));
        return learningClassMapper.toResponse(learningClass, true);
    }

    @Override
    @Transactional(readOnly = true)
    public LearningClassResponse getById(Long classId, String authenticatedEmail) {
        User user = currentUser(authenticatedEmail);
        LearningClass learningClass = findClass(classId);
        boolean isOwner = learningClass.getOwner().getId().equals(user.getId());
        boolean isMember = classEnrollmentRepository.existsByUserIdAndLearningClassId(user.getId(), classId);
        if (learningClass.getVisibility() != Visibility.PUBLIC && !isOwner && !isMember) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You cannot access this class.");
        }
        return learningClassMapper.toResponse(learningClass, isOwner);
    }

    @Override
    public LearningClassResponse create(LearningClassRequest request, String authenticatedEmail) {
        User user = currentUser(authenticatedEmail);
        if (learningClassRepository.existsByOwnerId(user.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Each user can own only one class.");
        }

        for (int attempt = 0; attempt < JOIN_CODE_ATTEMPTS; attempt++) {
            try {
                LearningClass created = writeTransactions.create(
                        user.getId(), request, joinCodeGenerator.generate());
                return learningClassMapper.toResponse(created, true);
            } catch (DataIntegrityViolationException exception) {
                if (violatesConstraint(exception, JOIN_CODE_CONSTRAINT)) {
                    continue;
                }
                if (violatesConstraint(exception, OWNER_CONSTRAINT)) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "Each user can own only one class.");
                }
                throw exception;
            }
        }
        throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Could not generate a unique class join code. Please try again.");
    }

    @Override
    public LearningClassResponse update(Long classId, LearningClassRequest request, String authenticatedEmail) {
        User user = currentUser(authenticatedEmail);
        requireOwner(classId, user.getId());
        LearningClass updated = writeTransactions.update(classId, user.getId(), request);
        return learningClassMapper.toResponse(updated, true);
    }

    @Override
    public void delete(Long classId, String authenticatedEmail) {
        User user = currentUser(authenticatedEmail);
        requireOwner(classId, user.getId());
        writeTransactions.delete(classId, user.getId());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ClassMemberResponse> listMembers(Long classId, String authenticatedEmail, Pageable pageable) {
        User user = currentUser(authenticatedEmail);
        LearningClass learningClass = findClass(classId);
        boolean isOwner = learningClass.getOwner().getId().equals(user.getId());
        boolean isMember = classEnrollmentRepository.existsByUserIdAndLearningClassId(user.getId(), classId);
        if (!isOwner && !isMember) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only class owners and members can view members.");
        }
        return classEnrollmentRepository.findAllByLearningClassId(classId, pageable)
                .map(learningClassMapper::toMemberResponse);
    }

    @Override
    @Transactional
    public LearningClassResponse join(JoinClassRequest request, String authenticatedEmail) {
        User user = currentUser(authenticatedEmail);
        String joinCode = request.joinCode().trim().toUpperCase(Locale.ROOT);
        if (!joinCode.matches("[ABCDEFGHJKLMNPQRSTUVWXYZ23456789]{8}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Join code must contain eight valid characters.");
        }
        LearningClass learningClass = learningClassRepository.findByJoinCodeIgnoreCase(joinCode)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Class join code not found."));
        if (learningClass.getOwner().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You cannot join your own class as a member.");
        }
        if (classEnrollmentRepository.existsByUserIdAndLearningClassId(user.getId(), learningClass.getId())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "You are already a member of this class.");
        }

        try {
            classEnrollmentRepository.saveAndFlush(new ClassEnrollment(user, learningClass));
        } catch (DataIntegrityViolationException exception) {
            if (violatesConstraint(exception, ENROLLMENT_CONSTRAINT)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "You are already a member of this class.");
            }
            throw exception;
        }
        return learningClassMapper.toResponse(learningClass, false);
    }

    @Override
    @Transactional
    public void leave(Long classId, String authenticatedEmail) {
        User user = currentUser(authenticatedEmail);
        findClass(classId);
        if (classEnrollmentRepository.deleteByUserIdAndLearningClassId(user.getId(), classId) == 0) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "You are not a member of this class.");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public JoinCodeResponse getJoinCode(Long classId, String authenticatedEmail) {
        User user = currentUser(authenticatedEmail);
        LearningClass learningClass = requireOwner(classId, user.getId());
        return new JoinCodeResponse(learningClass.getJoinCode());
    }

    @Override
    public JoinCodeResponse regenerateJoinCode(Long classId, String authenticatedEmail) {
        User user = currentUser(authenticatedEmail);
        requireOwner(classId, user.getId());
        for (int attempt = 0; attempt < JOIN_CODE_ATTEMPTS; attempt++) {
            String candidate = joinCodeGenerator.generate();
            try {
                LearningClass updated = writeTransactions.regenerateJoinCode(classId, user.getId(), candidate);
                return new JoinCodeResponse(updated.getJoinCode());
            } catch (DataIntegrityViolationException exception) {
                if (!violatesConstraint(exception, JOIN_CODE_CONSTRAINT)) {
                    throw exception;
                }
            }
        }
        throw new ResponseStatusException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "Could not generate a unique class join code. Please try again.");
    }

    private User currentUser(String authenticatedEmail) {
        return userRepository.findByEmailIgnoreCase(authenticatedEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authenticated user not found."));
    }

    private LearningClass findClass(Long classId) {
        return learningClassRepository.findById(classId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Class not found."));
    }

    private LearningClass requireOwner(Long classId, Long userId) {
        LearningClass learningClass = findClass(classId);
        if (!learningClass.getOwner().getId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the class owner can manage this class.");
        }
        return learningClass;
    }

    private static boolean violatesConstraint(Throwable exception, String constraintName) {
        Throwable current = exception;
        while (current != null) {
            if (current instanceof ConstraintViolationException violation
                    && constraintName.equals(violation.getConstraintName())) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }
}
