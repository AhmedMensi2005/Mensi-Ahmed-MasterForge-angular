package com.masterforge.service.impl;

import com.masterforge.dto.request.SkillRequest;
import com.masterforge.dto.response.SkillResponse;
import com.masterforge.dto.response.SkillPrerequisiteResponse;
import com.masterforge.entity.MasterTree;
import com.masterforge.entity.Skill;
import com.masterforge.entity.SkillPrerequisite;
import com.masterforge.entity.User;
import com.masterforge.mapper.SkillPrerequisiteMapper;
import com.masterforge.mapper.SkillMapper;
import com.masterforge.repository.ClassEnrollmentRepository;
import com.masterforge.repository.MasterTreeRepository;
import com.masterforge.repository.SkillRepository;
import com.masterforge.repository.SkillPrerequisiteRepository;
import com.masterforge.repository.UserRepository;
import com.masterforge.service.SkillService;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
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
    private final SkillPrerequisiteRepository prerequisiteRepository;
    private final SkillPrerequisiteMapper prerequisiteMapper;

    public SkillServiceImpl(SkillRepository skillRepository, MasterTreeRepository treeRepository,
            ClassEnrollmentRepository enrollmentRepository, UserRepository userRepository, SkillMapper mapper,
            SkillPrerequisiteRepository prerequisiteRepository, SkillPrerequisiteMapper prerequisiteMapper) {
        this.skillRepository = skillRepository;
        this.treeRepository = treeRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.userRepository = userRepository;
        this.mapper = mapper;
        this.prerequisiteRepository = prerequisiteRepository;
        this.prerequisiteMapper = prerequisiteMapper;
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
        if (!request.finalMasterSkill()
                && skillRepository.existsByMasterTreeIdAndFinalMasterSkillTrue(treeId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Unset the final master skill before adding another roadmap skill.");
        }
        validatePositionAndFinal(treeId, null, request);
        if (request.finalMasterSkill() && skillRepository.existsByMasterTreeId(treeId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Add prerequisite links first, then mark the last skill as the final master skill.");
        }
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
        List<SkillPrerequisite> links = prerequisiteRepository.findAllByMasterTreeId(tree.getId());
        Map<Long, Skill> inheritedPrerequisites = links.stream()
                .filter(link -> link.getSkill().getId().equals(skillId))
                .collect(java.util.stream.Collectors.toMap(
                        link -> link.getPrerequisiteSkill().getId(), SkillPrerequisite::getPrerequisiteSkill,
                        (first, ignored) -> first));
        List<Skill> dependents = links.stream()
                .filter(link -> link.getPrerequisiteSkill().getId().equals(skillId))
                .map(SkillPrerequisite::getSkill)
                .distinct()
                .toList();
        Set<String> existingLinks = links.stream()
                .filter(link -> !link.getSkill().getId().equals(skillId)
                        && !link.getPrerequisiteSkill().getId().equals(skillId))
                .map(link -> link.getSkill().getId() + ":" + link.getPrerequisiteSkill().getId())
                .collect(java.util.stream.Collectors.toSet());

        prerequisiteRepository.deleteAll(links.stream()
                .filter(link -> link.getSkill().getId().equals(skillId)
                        || link.getPrerequisiteSkill().getId().equals(skillId))
                .toList());
        prerequisiteRepository.flush();
        List<SkillPrerequisite> inheritedLinks = dependents.stream()
                .flatMap(dependent -> inheritedPrerequisites.entrySet().stream()
                        .filter(entry -> !dependent.getId().equals(entry.getKey())
                                && !existingLinks.contains(dependent.getId() + ":" + entry.getKey()))
                        .map(entry -> new SkillPrerequisite(dependent, entry.getValue())))
                .toList();
        if (!inheritedLinks.isEmpty()) {
            prerequisiteRepository.saveAllAndFlush(inheritedLinks);
        }
        try {
            skillRepository.delete(skill);
            skillRepository.flush();
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "This skill cannot be deleted because it has a Quiz, recorded attempts, or earned progress.");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SkillResponse> listPrerequisites(Long skillId, String email, Pageable pageable) {
        User user = currentUser(email);
        Skill skill = findSkill(skillId);
        requireReadAccess(skill.getMasterTree(), user);
        return prerequisiteRepository.findAllBySkillIdOrderByPrerequisiteSkillPositionAsc(skillId, pageable)
                .map(link -> mapper.toResponse(link.getPrerequisiteSkill()));
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SkillResponse> listDependents(Long skillId, String email, Pageable pageable) {
        User user = currentUser(email);
        Skill skill = findSkill(skillId);
        requireReadAccess(skill.getMasterTree(), user);
        return prerequisiteRepository.findAllByPrerequisiteSkillIdOrderBySkillPositionAsc(skillId, pageable)
                .map(link -> mapper.toResponse(link.getSkill()));
    }

    @Override
    @Transactional
    public SkillPrerequisiteResponse addPrerequisite(Long skillId, Long prerequisiteSkillId, String email) {
        User user = currentUser(email);
        long treeId = findTreeIdForSkill(skillId);
        long prerequisiteTreeId = findTreeIdForSkill(prerequisiteSkillId);
        if (treeId != prerequisiteTreeId) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Prerequisite skills must belong to the same MasterTree.");
        }
        MasterTree tree = findTreeForUpdate(treeId);
        Skill skill = findSkill(skillId);
        Skill prerequisite = findSkill(prerequisiteSkillId);
        requireOwner(tree, user);
        if (skillId.equals(prerequisiteSkillId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A skill cannot be its own prerequisite.");
        }
        if (prerequisiteRepository.existsBySkillIdAndPrerequisiteSkillId(skillId, prerequisiteSkillId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This prerequisite link already exists.");
        }
        if (prerequisite.isFinalMasterSkill()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The final master skill cannot be a prerequisite.");
        }

        Map<Long, Set<Long>> graph = prerequisiteGraph(treeId);
        if (reaches(prerequisiteSkillId, skillId, graph)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This prerequisite would create a circular dependency.");
        }
        graph.computeIfAbsent(skillId, ignored -> new HashSet<>()).add(prerequisiteSkillId);
        skillRepository.findFirstByMasterTreeIdAndFinalMasterSkillTrue(treeId)
                .ifPresent(finalSkill -> validateFinalReachability(treeId, finalSkill.getId(), graph));

        try {
            return prerequisiteMapper.toResponse(prerequisiteRepository.saveAndFlush(new SkillPrerequisite(skill, prerequisite)));
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "The prerequisite conflicts with the roadmap.");
        }
    }

    @Override
    @Transactional
    public void removePrerequisite(Long skillId, Long prerequisiteSkillId, String email) {
        User user = currentUser(email);
        long treeId = findTreeIdForSkill(skillId);
        long prerequisiteTreeId = findTreeIdForSkill(prerequisiteSkillId);
        if (treeId != prerequisiteTreeId) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Prerequisite link not found.");
        }
        MasterTree tree = findTreeForUpdate(treeId);
        requireOwner(tree, user);
        SkillPrerequisite link = prerequisiteRepository.findBySkillIdAndPrerequisiteSkillId(skillId, prerequisiteSkillId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Prerequisite link not found."));

        Map<Long, Set<Long>> graph = prerequisiteGraph(treeId);
        graph.getOrDefault(skillId, Set.of()).remove(prerequisiteSkillId);
        skillRepository.findFirstByMasterTreeIdAndFinalMasterSkillTrue(treeId)
                .ifPresent(finalSkill -> validateFinalReachability(treeId, finalSkill.getId(), graph));
        prerequisiteRepository.delete(link);
        prerequisiteRepository.flush();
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
            if (skillId != null) {
                if (prerequisiteRepository.existsByPrerequisiteSkillId(skillId)) {
                    throw new ResponseStatusException(HttpStatus.CONFLICT, "A skill required by another skill cannot be the final master skill.");
                }
                validateFinalReachability(treeId, skillId, prerequisiteGraph(treeId));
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

    private long findTreeIdForSkill(Long skillId) {
        return skillRepository.findMasterTreeIdById(skillId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Skill not found."));
    }

    private Map<Long, Set<Long>> prerequisiteGraph(Long treeId) {
        Map<Long, Set<Long>> graph = new HashMap<>();
        prerequisiteRepository.findAllByMasterTreeId(treeId).forEach(link ->
                graph.computeIfAbsent(link.getSkill().getId(), ignored -> new HashSet<>())
                        .add(link.getPrerequisiteSkill().getId()));
        return graph;
    }

    private boolean reaches(Long startId, Long targetId, Map<Long, Set<Long>> graph) {
        Set<Long> visited = new HashSet<>();
        ArrayDeque<Long> pending = new ArrayDeque<>();
        pending.add(startId);
        while (!pending.isEmpty()) {
            Long current = pending.removeFirst();
            if (current.equals(targetId)) return true;
            if (visited.add(current)) pending.addAll(graph.getOrDefault(current, Set.of()));
        }
        return false;
    }

    private void validateFinalReachability(Long treeId, Long finalSkillId, Map<Long, Set<Long>> graph) {
        Set<Long> reachable = new HashSet<>();
        ArrayDeque<Long> pending = new ArrayDeque<>();
        pending.add(finalSkillId);
        while (!pending.isEmpty()) {
            Long current = pending.removeFirst();
            if (reachable.add(current)) pending.addAll(graph.getOrDefault(current, Set.of()));
        }
        skillRepository.findAllByMasterTreeIdOrderByPositionAsc(treeId, Pageable.unpaged()).getContent()
                .stream().map(Skill::getId)
                .filter(id -> !reachable.contains(id))
                .findFirst()
                .ifPresent(id -> { throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "The final master skill must depend on every skill in the roadmap."); });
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
