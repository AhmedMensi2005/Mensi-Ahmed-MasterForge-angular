package com.masterforge.service.impl;

import com.masterforge.dto.request.MasterTreeRequest;
import com.masterforge.dto.response.MasterTreeResponse;
import com.masterforge.dto.response.PublicRoadmapResponse;
import com.masterforge.entity.LearningClass;
import com.masterforge.entity.MasterTree;
import com.masterforge.entity.User;
import com.masterforge.enums.RoadmapCompletionStatus;
import com.masterforge.mapper.MasterTreeMapper;
import com.masterforge.repository.ClassEnrollmentRepository;
import com.masterforge.repository.LearningClassRepository;
import com.masterforge.repository.MasterTreeRepository;
import com.masterforge.repository.SkillRepository;
import com.masterforge.repository.UserRepository;
import com.masterforge.repository.UserSkillRepository;
import com.masterforge.service.MasterTreeService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MasterTreeServiceImpl implements MasterTreeService {
    private static final Set<String> PUBLIC_CATALOG_SORT_FIELDS = Set.of("progress", "title", "createdAt", "updatedAt", "id");
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);
    private static final BigDecimal ZERO_PERCENT = BigDecimal.ZERO.setScale(2);

    private final MasterTreeRepository treeRepository;
    private final LearningClassRepository classRepository;
    private final ClassEnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final SkillRepository skillRepository;
    private final UserSkillRepository userSkillRepository;
    private final MasterTreeMapper mapper;

    public MasterTreeServiceImpl(MasterTreeRepository treeRepository, LearningClassRepository classRepository,
            ClassEnrollmentRepository enrollmentRepository, UserRepository userRepository, SkillRepository skillRepository,
            UserSkillRepository userSkillRepository, MasterTreeMapper mapper) {
        this.treeRepository = treeRepository;
        this.classRepository = classRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.userRepository = userRepository;
        this.skillRepository = skillRepository;
        this.userSkillRepository = userSkillRepository;
        this.mapper = mapper;
    }

    @Override @Transactional(readOnly = true)
    public Page<MasterTreeResponse> listAccessible(String email, Pageable pageable) {
        User user = currentUser(email);
        return treeRepository.findAccessibleToUser(user.getId(), pageable).map(mapper::toResponse);
    }

    @Override @Transactional(readOnly = true)
    public Page<PublicRoadmapResponse> listPublicCatalog(String email, String search,
            Integer minSkills, Integer maxSkills, String status, Pageable pageable) {
        User user = currentUser(email);
        long minimum = validateSkillRange(minSkills, maxSkills);
        long maximum = maxSkills == null ? Long.MAX_VALUE : maxSkills;
        String searchPattern = buildSearchPattern(search);
        RoadmapCompletionStatus statusFilter = parseStatus(status);
        Pageable catalogPageable = normalizeCatalogSort(pageable);

        List<CatalogRoadmap> roadmaps = treeRepository
                .findPublicCatalogForUser(user.getId(), searchPattern, minimum, maximum)
                .stream()
                .map(tree -> toCatalogRoadmap(tree, user.getId()))
                .filter(roadmap -> statusFilter == null || roadmap.status() == statusFilter)
                .sorted(catalogComparator(catalogPageable.getSort()))
                .toList();
        return paginate(roadmaps, catalogPageable);
    }

    private CatalogRoadmap toCatalogRoadmap(MasterTree tree, Long userId) {
        long skillCount = skillRepository.countByMasterTreeId(tree.getId());
        long earnedSkillCount = userSkillRepository.findEarnedSkillIds(userId, tree.getId()).size();
        BigDecimal percentage = skillCount == 0 ? ZERO_PERCENT
                : BigDecimal.valueOf(earnedSkillCount).multiply(HUNDRED)
                        .divide(BigDecimal.valueOf(skillCount), 2, RoundingMode.HALF_UP);
        RoadmapCompletionStatus status = earnedSkillCount == 0 ? RoadmapCompletionStatus.NOT_STARTED
                : (skillCount > 0 && earnedSkillCount >= skillCount ? RoadmapCompletionStatus.COMPLETED
                        : RoadmapCompletionStatus.IN_PROGRESS);
        return new CatalogRoadmap(tree, skillCount, earnedSkillCount, percentage, status);
    }

    private static RoadmapCompletionStatus parseStatus(String status) {
        if (status == null || status.isBlank()) {
            return null;
        }
        try {
            return RoadmapCompletionStatus.valueOf(status.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Unsupported completion status. Use NOT_STARTED, IN_PROGRESS or COMPLETED.");
        }
    }

    private static Comparator<CatalogRoadmap> catalogComparator(Sort sort) {
        Comparator<CatalogRoadmap> comparator = null;
        for (Sort.Order order : sort) {
            Comparator<CatalogRoadmap> next = switch (order.getProperty()) {
                case "progress" -> Comparator.comparing(CatalogRoadmap::progressPercentage);
                case "title" -> Comparator.comparing(
                        (CatalogRoadmap roadmap) -> roadmap.tree().getTitle().toLowerCase(Locale.ROOT));
                case "createdAt" -> Comparator.comparing(
                        (CatalogRoadmap roadmap) -> roadmap.tree().getCreatedAt());
                case "updatedAt" -> Comparator.comparing(
                        (CatalogRoadmap roadmap) -> roadmap.tree().getUpdatedAt());
                case "id" -> Comparator.comparing((CatalogRoadmap roadmap) -> roadmap.tree().getId());
                default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Unsupported sort field. Use progress, title, createdAt, updatedAt or id.");
            };
            if (order.isDescending()) {
                next = next.reversed();
            }
            comparator = comparator == null ? next : comparator.thenComparing(next);
        }
        if (comparator == null) {
            comparator = Comparator.comparing(CatalogRoadmap::progressPercentage).reversed();
        }
        return comparator
                .thenComparing((CatalogRoadmap roadmap) -> roadmap.tree().getTitle().toLowerCase(Locale.ROOT))
                .thenComparing((CatalogRoadmap roadmap) -> roadmap.tree().getId());
    }

    private static Page<PublicRoadmapResponse> paginate(List<CatalogRoadmap> roadmaps, Pageable pageable) {
        if (pageable.isUnpaged()) {
            return new PageImpl<>(roadmaps.stream().map(CatalogRoadmap::toResponse).toList());
        }
        int from = (int) Math.min(pageable.getOffset(), roadmaps.size());
        int to = Math.min(from + pageable.getPageSize(), roadmaps.size());
        List<PublicRoadmapResponse> content = roadmaps.subList(from, to).stream()
                .map(CatalogRoadmap::toResponse).toList();
        return new PageImpl<>(content, pageable, roadmaps.size());
    }

    private record CatalogRoadmap(MasterTree tree, long skillCount, long earnedSkillCount,
            BigDecimal progressPercentage, RoadmapCompletionStatus status) {
        PublicRoadmapResponse toResponse() {
            return new PublicRoadmapResponse(tree.getId(), tree.getLearningClass().getId(), tree.getTitle(),
                    tree.getDescription(), tree.getIconUrl(), tree.getVisibility(), skillCount,
                    earnedSkillCount, progressPercentage, status);
        }
    }

    private static long validateSkillRange(Integer minSkills, Integer maxSkills) {
        if ((minSkills != null && minSkills < 0) || (maxSkills != null && maxSkills < 0)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Skill count filters cannot be negative.");
        }
        if (minSkills != null && maxSkills != null && minSkills > maxSkills) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Minimum skill count cannot be greater than maximum skill count.");
        }
        return minSkills == null ? 0L : minSkills;
    }

    private static String buildSearchPattern(String search) {
        String normalized = search == null ? "" : search.trim().toLowerCase(Locale.ROOT);
        return "%" + normalized + "%";
    }

    private static Pageable normalizeCatalogSort(Pageable pageable) {
        if (pageable.isUnpaged()) {
            return pageable;
        }
        if (pageable.getSort().isUnsorted()) {
            return PageRequest.of(pageable.getPageNumber(), pageable.getPageSize(),
                    Sort.by(Sort.Order.desc("progress"), Sort.Order.asc("title")));
        }
        for (Sort.Order order : pageable.getSort()) {
            if (!PUBLIC_CATALOG_SORT_FIELDS.contains(order.getProperty())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Unsupported sort field. Use progress, title, createdAt, updatedAt or id.");
            }
        }
        return pageable;
    }

    @Override @Transactional(readOnly = true)
    public MasterTreeResponse getById(Long treeId, String email) {
        User user = currentUser(email);
        return treeRepository.findAccessibleById(treeId, user.getId()).map(mapper::toResponse)
                .orElseGet(() -> {
                    if (!treeRepository.existsById(treeId)) throw notFoundTree();
                    throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You cannot access this MasterTree.");
                });
    }

    @Override @Transactional(readOnly = true)
    public Page<MasterTreeResponse> listByClass(Long classId, String email, Pageable pageable) {
        User user = currentUser(email);
        LearningClass learningClass = findClass(classId);
        requireReadAccess(learningClass, user);
        return treeRepository.findAllByLearningClassId(classId, pageable).map(mapper::toResponse);
    }

    @Override @Transactional
    public MasterTreeResponse create(Long classId, MasterTreeRequest request, String email) {
        User user = currentUser(email);
        LearningClass learningClass = findClass(classId);
        requireOwner(learningClass, user);
        MasterTree tree = new MasterTree(learningClass, user, request.title().trim(), trim(request.description()),
                trim(request.iconUrl()), request.visibility());
        return mapper.toResponse(treeRepository.save(tree));
    }

    @Override @Transactional
    public MasterTreeResponse update(Long treeId, MasterTreeRequest request, String email) {
        User user = currentUser(email);
        MasterTree tree = findTree(treeId);
        requireOwner(tree.getLearningClass(), user);
        tree.updateDetails(request.title().trim(), trim(request.description()), trim(request.iconUrl()), request.visibility());
        return mapper.toResponse(treeRepository.save(tree));
    }

    @Override @Transactional
    public void delete(Long treeId, String email) {
        User user = currentUser(email);
        MasterTree tree = findTree(treeId);
        requireOwner(tree.getLearningClass(), user);
        if (skillRepository.existsByMasterTreeId(treeId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A MasterTree with skills cannot be deleted. Delete its skills first.");
        }
        treeRepository.delete(tree);
    }

    private User currentUser(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authenticated user not found."));
    }

    private LearningClass findClass(Long id) {
        return classRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Class not found."));
    }

    private MasterTree findTree(Long id) {
        return treeRepository.findById(id).orElseThrow(MasterTreeServiceImpl::notFoundTree);
    }

    private void requireOwner(LearningClass learningClass, User user) {
        if (!learningClass.getOwner().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the class owner can manage MasterTrees.");
        }
    }

    private void requireReadAccess(LearningClass learningClass, User user) {
        boolean owner = learningClass.getOwner().getId().equals(user.getId());
        boolean member = enrollmentRepository.existsByUserIdAndLearningClassId(user.getId(), learningClass.getId());
        if (!owner && !member && learningClass.getVisibility() != com.masterforge.enums.Visibility.PUBLIC) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You cannot access this class's MasterTrees.");
        }
    }

    private static String trim(String value) { return value == null ? null : value.trim(); }
    private static ResponseStatusException notFoundTree() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "MasterTree not found.");
    }
}
