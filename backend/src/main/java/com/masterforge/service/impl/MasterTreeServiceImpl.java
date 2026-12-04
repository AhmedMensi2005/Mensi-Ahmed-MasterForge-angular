package com.masterforge.service.impl;

import com.masterforge.dto.request.MasterTreeRequest;
import com.masterforge.dto.response.MasterTreeResponse;
import com.masterforge.entity.LearningClass;
import com.masterforge.entity.MasterTree;
import com.masterforge.entity.User;
import com.masterforge.mapper.MasterTreeMapper;
import com.masterforge.repository.ClassEnrollmentRepository;
import com.masterforge.repository.LearningClassRepository;
import com.masterforge.repository.MasterTreeRepository;
import com.masterforge.repository.SkillRepository;
import com.masterforge.repository.UserRepository;
import com.masterforge.service.MasterTreeService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class MasterTreeServiceImpl implements MasterTreeService {
    private final MasterTreeRepository treeRepository;
    private final LearningClassRepository classRepository;
    private final ClassEnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final SkillRepository skillRepository;
    private final MasterTreeMapper mapper;

    public MasterTreeServiceImpl(MasterTreeRepository treeRepository, LearningClassRepository classRepository,
            ClassEnrollmentRepository enrollmentRepository, UserRepository userRepository, SkillRepository skillRepository,
            MasterTreeMapper mapper) {
        this.treeRepository = treeRepository;
        this.classRepository = classRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.userRepository = userRepository;
        this.skillRepository = skillRepository;
        this.mapper = mapper;
    }

    @Override @Transactional(readOnly = true)
    public Page<MasterTreeResponse> listAccessible(String email, Pageable pageable) {
        User user = currentUser(email);
        return treeRepository.findAccessibleToUser(user.getId(), pageable).map(mapper::toResponse);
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
