package com.masterforge.service.impl;

import com.masterforge.dto.response.QuizAttemptHistoryResponse;
import com.masterforge.entity.Quiz;
import com.masterforge.entity.QuizAttempt;
import com.masterforge.entity.Skill;
import com.masterforge.entity.User;
import com.masterforge.repository.QuizAttemptRepository;
import com.masterforge.repository.QuizRepository;
import com.masterforge.repository.SkillRepository;
import com.masterforge.repository.UserRepository;
import com.masterforge.service.QuizAttemptHistoryService;
import com.masterforge.service.RoadmapAccessService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class QuizAttemptHistoryServiceImpl implements QuizAttemptHistoryService {

    private final UserRepository userRepository;
    private final SkillRepository skillRepository;
    private final QuizRepository quizRepository;
    private final RoadmapAccessService roadmapAccessService;
    private final QuizAttemptRepository attemptRepository;

    public QuizAttemptHistoryServiceImpl(UserRepository userRepository, SkillRepository skillRepository,
            QuizRepository quizRepository, RoadmapAccessService roadmapAccessService,
            QuizAttemptRepository attemptRepository) {
        this.userRepository = userRepository;
        this.skillRepository = skillRepository;
        this.quizRepository = quizRepository;
        this.roadmapAccessService = roadmapAccessService;
        this.attemptRepository = attemptRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<QuizAttemptHistoryResponse> listForSkill(Long skillId, String authenticatedEmail, Pageable pageable) {
        User user = findAuthenticatedUser(authenticatedEmail);
        Skill skill = skillRepository.findById(skillId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Skill not found."));
        roadmapAccessService.requireLearnerAccess(user, skill.getMasterTree(),
                "You must be enrolled in the class or use a public roadmap to view attempts.");
        Quiz quiz = quizRepository.findBySkillId(skillId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Quiz not found for this skill."));
        return attemptRepository.findAllByUserIdAndQuizIdOrderBySubmittedAtDescIdDesc(user.getId(), quiz.getId(), pageable)
                .map(QuizAttemptHistoryServiceImpl::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<QuizAttemptHistoryResponse> listForQuiz(Long quizId, String authenticatedEmail, Pageable pageable) {
        User user = findAuthenticatedUser(authenticatedEmail);
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Quiz not found."));
        roadmapAccessService.requireLearnerAccess(user, quiz.getSkill().getMasterTree(),
                "You must be enrolled in the class or use a public roadmap to view attempts.");
        return attemptRepository.findAllByUserIdAndQuizIdOrderBySubmittedAtDescIdDesc(user.getId(), quizId, pageable)
                .map(QuizAttemptHistoryServiceImpl::toResponse);
    }

    private User findAuthenticatedUser(String email) {
        return userRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authenticated user not found."));
    }

    private static QuizAttemptHistoryResponse toResponse(QuizAttempt attempt) {
        Quiz quiz = attempt.getQuiz();
        Skill skill = quiz.getSkill();
        return new QuizAttemptHistoryResponse(attempt.getId(), quiz.getId(), quiz.getTitle(), skill.getId(),
                skill.getTitle(), attempt.getScorePercentage(), attempt.isPassed(), attempt.getSubmittedAt());
    }
}
