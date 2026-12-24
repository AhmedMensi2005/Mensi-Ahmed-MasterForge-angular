package com.masterforge.service.impl;

import com.masterforge.dto.request.CreateQuizRequest;
import com.masterforge.dto.request.QuestionRequest;
import com.masterforge.dto.request.UpdateQuizRequest;
import com.masterforge.dto.response.QuizResponse;
import com.masterforge.entity.Quiz;
import com.masterforge.entity.Skill;
import com.masterforge.entity.User;
import com.masterforge.mapper.QuizMapper;
import com.masterforge.repository.MasterTreeRepository;
import com.masterforge.repository.QuizAttemptRepository;
import com.masterforge.repository.QuizRepository;
import com.masterforge.repository.SkillRepository;
import com.masterforge.repository.UserRepository;
import com.masterforge.service.QuizService;
import java.util.List;
import java.util.HashSet;
import java.util.Set;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class QuizServiceImpl implements QuizService {
    private final QuizRepository quizRepository;
    private final QuizAttemptRepository attemptRepository;
    private final MasterTreeRepository masterTreeRepository;
    private final SkillRepository skillRepository;
    private final UserRepository userRepository;
    private final QuizMapper mapper;

    public QuizServiceImpl(QuizRepository quizRepository, QuizAttemptRepository attemptRepository,
            MasterTreeRepository masterTreeRepository, SkillRepository skillRepository,
            UserRepository userRepository, QuizMapper mapper) {
        this.quizRepository = quizRepository;
        this.attemptRepository = attemptRepository;
        this.masterTreeRepository = masterTreeRepository;
        this.skillRepository = skillRepository;
        this.userRepository = userRepository;
        this.mapper = mapper;
    }

    @Override
    @Transactional
    public QuizResponse create(Long skillId, CreateQuizRequest request, String email) {
        User user = currentUser(email);
        Skill skill = findSkill(skillId);
        requireOwner(skill, user);
        validatePositions(request.questions());

        if (quizRepository.findBySkillId(skillId).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This Skill already has a Quiz.");
        }

        Quiz quiz = mapper.toEntity(skill, request);
        try {
            return mapper.toResponse(quizRepository.saveAndFlush(quiz));
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This Skill already has a Quiz.");
        }
    }

    @Override
    @Transactional
    public QuizResponse update(Long quizId, UpdateQuizRequest request, String email) {
        User user = currentUser(email);
        Quiz quiz = findQuiz(quizId);
        requireOwner(quiz.getSkill(), user);
        lockTreeForAttemptSafety(quiz);
        ensureNoAttempts(quizId);
        validatePositions(request.questions());

        quiz.getQuestions().forEach(quiz::removeQuestion);
        quizRepository.flush();
        mapper.replaceContent(quiz, request);
        try {
            return mapper.toResponse(quizRepository.saveAndFlush(quiz));
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Quiz content conflicts with an existing question or option order.");
        }
    }

    @Override
    @Transactional(readOnly = true)
    public QuizResponse getById(Long quizId, String email) {
        User user = currentUser(email);
        Quiz quiz = findQuiz(quizId);
        requireOwner(quiz.getSkill(), user);
        return mapper.toResponse(quiz);
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuizResponse> listBySkill(Long skillId, String email) {
        User user = currentUser(email);
        Skill skill = findSkill(skillId);
        requireOwner(skill, user);
        return quizRepository.findAllBySkillId(skillId).stream().map(mapper::toResponse).toList();
    }

    @Override
    @Transactional
    public void delete(Long quizId, String email) {
        User user = currentUser(email);
        Quiz quiz = findQuiz(quizId);
        requireOwner(quiz.getSkill(), user);
        lockTreeForAttemptSafety(quiz);
        ensureNoAttempts(quizId);
        quizRepository.delete(quiz);
        quizRepository.flush();
    }

    private User currentUser(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                        "Authenticated user not found."));
    }

    private Skill findSkill(Long id) {
        return skillRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Skill not found."));
    }

    private Quiz findQuiz(Long id) {
        return quizRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Quiz not found."));
    }

    private void requireOwner(Skill skill, User user) {
        Long ownerId = skill.getMasterTree().getLearningClass().getOwner().getId();
        if (!ownerId.equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "Only the class owner can manage this Skill's Quiz.");
        }
    }

    private void lockTreeForAttemptSafety(Quiz quiz) {
        Long treeId = quiz.getSkill().getMasterTree().getId();
        masterTreeRepository.findByIdForUpdate(treeId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "MasterTree not found."));
    }

    private void ensureNoAttempts(Long quizId) {
        if (attemptRepository.existsByQuizId(quizId)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Quiz content cannot be changed or deleted after learner attempts have been recorded.");
        }
    }

    private void validatePositions(List<QuestionRequest> questions) {
        Set<Integer> questionPositions = new HashSet<>();
        for (QuestionRequest question : questions) {
            if (!questionPositions.add(question.order())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "Question order values must be unique within a Quiz.");
            }
            Set<Integer> optionPositions = new HashSet<>();
            question.options().forEach(option -> {
                if (!optionPositions.add(option.order())) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                            "Answer option order values must be unique within a question.");
                }
            });
        }
    }
}
