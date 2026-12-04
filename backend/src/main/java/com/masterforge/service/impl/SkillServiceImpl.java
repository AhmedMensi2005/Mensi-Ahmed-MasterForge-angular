package com.masterforge.service.impl;

import com.masterforge.dto.request.SkillRequest;
import com.masterforge.dto.response.SkillResponse;
import com.masterforge.entity.MasterTree;
import com.masterforge.entity.Skill;
import com.masterforge.entity.User;
import com.masterforge.mapper.SkillMapper;
import com.masterforge.repository.ClassEnrollmentRepository;
import com.masterforge.repository.MasterTreeRepository;
import com.masterforge.repository.SkillRepository;
import com.masterforge.repository.UserRepository;
import com.masterforge.service.SkillService;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SkillServiceImpl implements SkillService {
    private static final String FINAL_SKILL_CONSTRAINT = "uk_skills_one_final_per_master_tree";
    private static final String POSITION_CONSTRAINT = "uk_skills_master_tree_position";

    private final SkillRepository skillRepository;
    private final MasterTreeRepository treeRepository;
    private final ClassEnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final SkillMapper mapper;

    public SkillServiceImpl(SkillRepository skillRepository, MasterTreeRepository treeRepository,
            ClassEnrollmentRepository enrollmentRepository, UserRepository userRepository, SkillMapper mapper) {
        this.skillRepository = skillRepository;
        this.treeRepository = treeRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.userRepository = userRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SkillResponse> listByMasterTree(Long treeId, String email, Pageable pageable) {
        User user = currentUser(email);
        MasterTree tree = findTree(treeId);
        requireReadAccess(tree, user);
        return skillRepository.findAllByMasterTreeIdOrderByPositionAsc(treeId, pageable).map(mapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public SkillResponse getById(Long skillId, String email) {
        User user = currentUser(email);
        Skill skill = findSkill(skillId);
        requireReadAccess(skill.getMasterTree(), user);
        return mapper.toResponse(skill);
    }

    @Override
    @Transactional
    public SkillResponse create(Long treeId, SkillRequest request, String email) {
        User user = currentUser(email);
        MasterTree tree = findTreeForUpdate(treeId);
        requireOwner(tree, user);
        validateRequest(request);
        validatePositionAndFinal(treeId, null, request);
        try {
            Skill created = skillRepository.saveAndFlush(new Skill(tree, request.title().trim(), trim(request.description()),
                    request.difficulty(), request.xpReward(), request.position(), request.finalMasterSkill()));
            return mapper.toResponse(created);
        } catch (DataIntegrityViolationException exception) {
            throw conflictForConstraint(exception);
        }
    }

    @Override
    @Transactional
    public SkillResponse update(Long skillId, SkillRequest request, String email) {
        User user = currentUser(email);
        MasterTree tree = lockTreeForSkill(skillId);
        Skill skill = findSkill(skillId);
        requireOwner(tree, user);
        validateRequest(request);
        validatePositionAndFinal(tree.getId(), skillId, request);
        skill.updateDetails(request.title().trim(), trim(request.description()), request.difficulty(),
                request.xpReward(), request.position(), request.finalMasterSkill());
        try {
            return mapper.toResponse(skillRepository.saveAndFlush(skill));
        } catch (DataIntegrityViolationException exception) {
            throw conflictForConstraint(exception);
        }
    }

    @Override
    @Transactional
    public void delete(Long skillId, String email) {
        User user = currentUser(email);
        MasterTree tree = lockTreeForSkill(skillId);
        Skill skill = findSkill(skillId);
        requireOwner(tree, user);
        try {
            skillRepository.delete(skill);
            skillRepository.flush();
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "The skill is still referenced and cannot be deleted.");
        }
    }

    private void validatePositionAndFinal(Long treeId, Long skillId, SkillRequest request) {
        boolean positionUsed = skillId == null
                ? skillRepository.existsByMasterTreeIdAndPosition(treeId, request.position())
                : skillRepository.existsByMasterTreeIdAndPositionAndIdNot(treeId, request.position(), skillId);
        if (positionUsed) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A skill already uses this roadmap position.");
        }

        if (request.finalMasterSkill()) {
            boolean anotherFinalExists = skillId == null
                    ? skillRepository.existsByMasterTreeIdAndFinalMasterSkillTrue(treeId)
                    : skillRepository.existsByMasterTreeIdAndFinalMasterSkillTrueAndIdNot(treeId, skillId);
            if (anotherFinalExists) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "A MasterTree can have only one final master skill.");
            }
            boolean laterPositionExists = skillId == null
                    ? skillRepository.existsByMasterTreeIdAndPositionGreaterThan(treeId, request.position())
                    : skillRepository.existsByMasterTreeIdAndPositionGreaterThanAndIdNot(treeId, request.position(), skillId);
            if (laterPositionExists) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "The final master skill must be the last skill in the roadmap.");
            }
        } else {
            skillRepository.findFirstByMasterTreeIdAndFinalMasterSkillTrue(treeId).ifPresent(finalSkill -> {
                if (!finalSkill.getId().equals(skillId) && request.position() >= finalSkill.getPosition()) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT,
                            "No skill can be placed at or after the final master skill.");
                }
            });
        }
    }

    private void validateRequest(SkillRequest request) {
        if (request.title() == null || request.title().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Skill title is required.");
        }
        if (request.difficulty() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Skill difficulty is required.");
        }
        if (request.xpReward() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "XP reward cannot be negative.");
        }
        if (request.position() < 1) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Skill position must be at least 1.");
        }
    }

    private void requireReadAccess(MasterTree tree, User user) {
        boolean owner = tree.getLearningClass().getOwner().getId().equals(user.getId());
        boolean member = enrollmentRepository.existsByUserIdAndLearningClassId(user.getId(), tree.getLearningClass().getId());
        if (!owner && !member && tree.getLearningClass().getVisibility() != com.masterforge.enums.Visibility.PUBLIC) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You cannot access this class's skills.");
        }
    }

    private void requireOwner(MasterTree tree, User user) {
        if (!tree.getLearningClass().getOwner().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the class owner can manage its skills.");
        }
    }

    private User currentUser(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authenticated user not found."));
    }

    private MasterTree findTree(Long id) {
        return treeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "MasterTree not found."));
    }

    private MasterTree findTreeForUpdate(Long id) {
        return treeRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "MasterTree not found."));
    }

    private MasterTree lockTreeForSkill(Long skillId) {
        Long treeId = skillRepository.findMasterTreeIdById(skillId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Skill not found."));
        return findTreeForUpdate(treeId);
    }

    private Skill findSkill(Long id) {
        return skillRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Skill not found."));
    }

    private static String trim(String value) { return value == null ? null : value.trim(); }

    private static ResponseStatusException conflictForConstraint(Throwable exception) {
        if (violatesConstraint(exception, FINAL_SKILL_CONSTRAINT)) {
            return new ResponseStatusException(HttpStatus.CONFLICT, "A MasterTree can have only one final master skill.");
        }
        if (violatesConstraint(exception, POSITION_CONSTRAINT)) {
            return new ResponseStatusException(HttpStatus.CONFLICT, "A skill already uses this roadmap position.");
        }
        return new ResponseStatusException(HttpStatus.CONFLICT, "The skill could not be saved because it conflicts with the roadmap.");
    }

    private static boolean violatesConstraint(Throwable exception, String constraintName) {
        Throwable current = exception;
        while (current != null) {
            if (current instanceof ConstraintViolationException violation
                    && constraintName.equals(violation.getConstraintName())) return true;
            current = current.getCause();
        }
        return false;
    }
}
