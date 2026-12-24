package com.masterforge.service.impl;

import com.masterforge.dto.response.MasterTreeProgressResponse;
import com.masterforge.dto.response.SkillProgressItemResponse;
import com.masterforge.entity.MasterTree;
import com.masterforge.entity.Skill;
import com.masterforge.entity.SkillPrerequisite;
import com.masterforge.entity.User;
import com.masterforge.enums.SkillProgressStatus;
import com.masterforge.repository.MasterTreeRepository;
import com.masterforge.repository.SkillPrerequisiteRepository;
import com.masterforge.repository.SkillRepository;
import com.masterforge.repository.UserRepository;
import com.masterforge.repository.UserSkillRepository;
import com.masterforge.service.MasterTreeProgressService;
import com.masterforge.service.RoadmapAccessService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MasterTreeProgressServiceImpl implements MasterTreeProgressService {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
    private static final BigDecimal ZERO_PERCENT = BigDecimal.ZERO.setScale(2);

    private final MasterTreeRepository masterTreeRepository;
    private final UserRepository userRepository;
    private final RoadmapAccessService roadmapAccessService;
    private final SkillRepository skillRepository;
    private final SkillPrerequisiteRepository prerequisiteRepository;
    private final UserSkillRepository userSkillRepository;

    public MasterTreeProgressServiceImpl(MasterTreeRepository masterTreeRepository,
            UserRepository userRepository, RoadmapAccessService roadmapAccessService,
            SkillRepository skillRepository, SkillPrerequisiteRepository prerequisiteRepository,
            UserSkillRepository userSkillRepository) {
        this.masterTreeRepository = masterTreeRepository;
        this.userRepository = userRepository;
        this.roadmapAccessService = roadmapAccessService;
        this.skillRepository = skillRepository;
        this.prerequisiteRepository = prerequisiteRepository;
        this.userSkillRepository = userSkillRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public MasterTreeProgressResponse getProgress(Long masterTreeId, String authenticatedEmail) {
        User user = userRepository.findByEmailIgnoreCase(authenticatedEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authenticated user not found."));
        MasterTree tree = masterTreeRepository.findById(masterTreeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "MasterTree not found."));
        roadmapAccessService.requireLearnerAccess(user, tree,
                "You must be enrolled in the class or use a public roadmap to view learner progress.");

        List<Skill> skills = skillRepository.findAllByMasterTreeIdOrderByPositionAsc(masterTreeId, Pageable.unpaged())
                .getContent();
        Set<Long> earnedIds = new HashSet<>(userSkillRepository.findEarnedSkillIds(user.getId(), masterTreeId));
        Map<Long, List<Long>> prerequisites = new HashMap<>();
        Map<Long, List<Long>> dependents = new HashMap<>();
        for (SkillPrerequisite link : prerequisiteRepository.findAllByMasterTreeId(masterTreeId)) {
            Long skillId = link.getSkill().getId();
            Long prerequisiteId = link.getPrerequisiteSkill().getId();
            prerequisites.computeIfAbsent(skillId, ignored -> new ArrayList<>()).add(prerequisiteId);
            dependents.computeIfAbsent(prerequisiteId, ignored -> new ArrayList<>()).add(skillId);
        }
        Map<Long, Integer> positionBySkillId = new HashMap<>();
        for (Skill skill : skills) {
            positionBySkillId.put(skill.getId(), skill.getPosition());
        }
        Comparator<Long> roadmapOrder = Comparator.comparingInt(
                skillId -> positionBySkillId.getOrDefault(skillId, Integer.MAX_VALUE));
        prerequisites.values().forEach(skillIds -> skillIds.sort(roadmapOrder));
        dependents.values().forEach(skillIds -> skillIds.sort(roadmapOrder));

        List<SkillProgressItemResponse> skillStates = new ArrayList<>();
        Skill finalSkill = null;
        for (Skill skill : skills) {
            Long skillId = skill.getId();
            List<Long> requiredIds = prerequisites.getOrDefault(skillId, List.of());
            SkillProgressStatus status = calculateStatus(skillId, requiredIds, earnedIds);
            skillStates.add(new SkillProgressItemResponse(skillId, skill.getTitle(), skill.getDescription(),
                    skill.getPosition(), skill.isFinalMasterSkill(), status,
                    List.copyOf(requiredIds), List.copyOf(dependents.getOrDefault(skillId, List.of()))));
            if (skill.isFinalMasterSkill()) {
                finalSkill = skill;
            }
        }

        List<Long> earnedSkillIds = idsWithStatus(skillStates, SkillProgressStatus.EARNED);
        List<Long> availableSkillIds = idsWithStatus(skillStates, SkillProgressStatus.AVAILABLE);
        List<Long> lockedSkillIds = idsWithStatus(skillStates, SkillProgressStatus.LOCKED);
        BigDecimal percentage = skills.isEmpty()
                ? ZERO_PERCENT
                : BigDecimal.valueOf(earnedSkillIds.size()).multiply(HUNDRED)
                        .divide(BigDecimal.valueOf(skills.size()), 2, RoundingMode.HALF_UP);
        SkillProgressStatus finalStatus = finalSkill == null ? null
                : findStatus(skillStates, finalSkill.getId());

        return new MasterTreeProgressResponse(masterTreeId, skills.size(), earnedSkillIds.size(), percentage,
                earnedSkillIds, availableSkillIds, lockedSkillIds,
                finalSkill == null ? null : finalSkill.getId(), finalStatus, List.copyOf(skillStates));
    }

    private static SkillProgressStatus calculateStatus(Long skillId, List<Long> prerequisiteIds,
            Set<Long> earnedIds) {
        if (earnedIds.contains(skillId)) {
            return SkillProgressStatus.EARNED;
        }
        if (!earnedIds.containsAll(prerequisiteIds)) {
            return SkillProgressStatus.LOCKED;
        }
        return SkillProgressStatus.AVAILABLE;
    }

    private static List<Long> idsWithStatus(List<SkillProgressItemResponse> states, SkillProgressStatus status) {
        return states.stream().filter(skill -> skill.status() == status)
                .map(SkillProgressItemResponse::skillId).toList();
    }

    private static SkillProgressStatus findStatus(List<SkillProgressItemResponse> states, Long skillId) {
        return states.stream().filter(skill -> skill.skillId().equals(skillId))
                .map(SkillProgressItemResponse::status).findFirst().orElseThrow();
    }
}
