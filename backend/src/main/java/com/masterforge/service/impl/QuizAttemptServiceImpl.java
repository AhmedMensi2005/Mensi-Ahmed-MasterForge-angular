package com.masterforge.service.impl;

import com.masterforge.dto.request.SubmitQuizAttemptRequest;
import com.masterforge.dto.response.QuizAttemptResultResponse;
import com.masterforge.entity.AnswerOption;
import com.masterforge.entity.AttemptAnswer;
import com.masterforge.entity.Badge;
import com.masterforge.entity.Question;
import com.masterforge.entity.Quiz;
import com.masterforge.entity.QuizAttempt;
import com.masterforge.entity.Skill;
import com.masterforge.entity.SkillPrerequisite;
import com.masterforge.entity.User;
import com.masterforge.entity.UserBadge;
import com.masterforge.entity.UserSkill;
import com.masterforge.repository.AnswerOptionRepository;
import com.masterforge.repository.AttemptAnswerRepository;
import com.masterforge.repository.BadgeRepository;
import com.masterforge.repository.MasterTreeRepository;
import com.masterforge.repository.QuestionRepository;
import com.masterforge.repository.QuizAttemptRepository;
import com.masterforge.repository.QuizRepository;
import com.masterforge.repository.SkillPrerequisiteRepository;
import com.masterforge.repository.UserBadgeRepository;
import com.masterforge.repository.UserRepository;
import com.masterforge.repository.UserSkillRepository;
import com.masterforge.service.QuizAttemptService;
import com.masterforge.service.RoadmapAccessService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class QuizAttemptServiceImpl implements QuizAttemptService {

    private static final int OPTIONS_PER_QUESTION = 4;
    private static final BigDecimal PASSING_SCORE = BigDecimal.valueOf(90);
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private final UserRepository userRepository;
    private final QuizRepository quizRepository;
    private final RoadmapAccessService roadmapAccessService;
    private final MasterTreeRepository masterTreeRepository;
    private final UserSkillRepository userSkillRepository;
    private final SkillPrerequisiteRepository prerequisiteRepository;
    private final QuestionRepository questionRepository;
    private final AnswerOptionRepository answerOptionRepository;
    private final QuizAttemptRepository attemptRepository;
    private final AttemptAnswerRepository attemptAnswerRepository;
    private final BadgeRepository badgeRepository;
    private final UserBadgeRepository userBadgeRepository;

    public QuizAttemptServiceImpl(UserRepository userRepository, QuizRepository quizRepository,
            RoadmapAccessService roadmapAccessService, MasterTreeRepository masterTreeRepository,
            UserSkillRepository userSkillRepository, SkillPrerequisiteRepository prerequisiteRepository,
            QuestionRepository questionRepository, AnswerOptionRepository answerOptionRepository,
            QuizAttemptRepository attemptRepository, AttemptAnswerRepository attemptAnswerRepository,
            BadgeRepository badgeRepository, UserBadgeRepository userBadgeRepository) {
        this.userRepository = userRepository;
        this.quizRepository = quizRepository;
        this.roadmapAccessService = roadmapAccessService;
        this.masterTreeRepository = masterTreeRepository;
        this.userSkillRepository = userSkillRepository;
        this.prerequisiteRepository = prerequisiteRepository;
        this.questionRepository = questionRepository;
        this.answerOptionRepository = answerOptionRepository;
        this.attemptRepository = attemptRepository;
        this.attemptAnswerRepository = attemptAnswerRepository;
        this.badgeRepository = badgeRepository;
        this.userBadgeRepository = userBadgeRepository;
    }

    @Override
    @Transactional
    public QuizAttemptResultResponse submit(Long quizId, SubmitQuizAttemptRequest request, String authenticatedEmail) {
        User user = userRepository.findByEmailIgnoreCaseForUpdate(authenticatedEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authenticated user not found."));
        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Quiz not found."));
        Skill skill = quiz.getSkill();
        roadmapAccessService.requireLearnerAccess(user, skill.getMasterTree(),
                "You must be enrolled in the class or use a public roadmap to submit this Quiz.");
        masterTreeRepository.findByIdForUpdate(skill.getMasterTree().getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "MasterTree not found."));

        UserSkill existingSkill = userSkillRepository.findByUserIdAndSkillId(user.getId(), skill.getId()).orElse(null);
        if (existingSkill == null && !hasEarnedAllPrerequisites(user.getId(), skill)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This skill is locked until all prerequisites are earned.");
        }

        List<Question> questions = questionRepository.findAllByQuizIdOrderByPositionAsc(quizId);
        if (questions.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This Quiz has no questions.");
        }

        Map<Long, Question> questionsById = questions.stream()
                .collect(Collectors.toMap(Question::getId, question -> question));
        Map<Long, List<AnswerOption>> optionsByQuestionId = new HashMap<>();
        Map<Long, Set<Long>> correctOptionIdsByQuestionId = new HashMap<>();
        for (Question question : questions) {
            List<AnswerOption> options = answerOptionRepository.findAllByQuestionIdOrderByPositionAsc(question.getId());
            if (options.size() != OPTIONS_PER_QUESTION) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Every Quiz question must have exactly four answer options.");
            }
            Set<Long> correctIds = options.stream().filter(AnswerOption::isCorrect)
                    .map(AnswerOption::getId).collect(Collectors.toSet());
            if (correctIds.isEmpty()) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
                        "Every Quiz question must have at least one correct answer option.");
            }
            optionsByQuestionId.put(question.getId(), options);
            correctOptionIdsByQuestionId.put(question.getId(), correctIds);
        }

        Map<Long, Set<Long>> selectionsByQuestionId = validateAndMapSelections(
                request, questionsById, optionsByQuestionId);
        int correctCount = 0;
        for (Question question : questions) {
            Set<Long> selected = selectionsByQuestionId.getOrDefault(question.getId(), Set.of());
            if (selected.equals(correctOptionIdsByQuestionId.get(question.getId()))) {
                correctCount++;
            }
        }
        BigDecimal score = BigDecimal.valueOf(correctCount).multiply(HUNDRED)
                .divide(BigDecimal.valueOf(questions.size()), 2, RoundingMode.HALF_UP);
        boolean passed = score.compareTo(PASSING_SCORE) > 0;

        QuizAttempt attempt = attemptRepository.saveAndFlush(new QuizAttempt(user, quiz, score, passed));
        List<AttemptAnswer> submittedAnswers = new ArrayList<>();
        for (Question question : questions) {
            Set<Long> selectedIds = selectionsByQuestionId.getOrDefault(question.getId(), Set.of());
            Set<AnswerOption> selectedOptions = optionsByQuestionId.get(question.getId()).stream()
                    .filter(option -> selectedIds.contains(option.getId()))
                    .collect(Collectors.toCollection(LinkedHashSet::new));
            submittedAnswers.add(new AttemptAnswer(attempt, question, selectedOptions));
        }
        attemptAnswerRepository.saveAllAndFlush(submittedAnswers);

        UserSkill earnedSkill = existingSkill;
        boolean newSkillAwarded = false;
        if (passed && existingSkill == null) {
            earnedSkill = userSkillRepository.saveAndFlush(new UserSkill(user, skill, attempt));
            newSkillAwarded = true;
        }

        UserBadge earnedBadge = null;
        boolean newBadgeAwarded = false;
        if (passed && skill.isFinalMasterSkill()) {
            Badge badge = badgeRepository.findByMasterSkillId(skill.getId())
                    .orElseGet(() -> badgeRepository.saveAndFlush(
                            new Badge(skill, skill.getTitle(), skill.getDescription())));
            earnedBadge = userBadgeRepository.findByUserIdAndBadgeId(user.getId(), badge.getId()).orElse(null);
            if (earnedBadge == null) {
                earnedBadge = userBadgeRepository.saveAndFlush(new UserBadge(user, badge));
                newBadgeAwarded = true;
            }
        }

        return new QuizAttemptResultResponse(attempt.getId(), score, correctCount, questions.size(), passed,
                newSkillAwarded, earnedSkill == null ? null : earnedSkill.getSkill().getId(),
                earnedSkill == null ? null : earnedSkill.getEarnedAt(), newBadgeAwarded,
                earnedBadge == null ? null : earnedBadge.getBadge().getId(),
                earnedBadge == null ? null : earnedBadge.getEarnedAt());
    }

    private boolean hasEarnedAllPrerequisites(Long userId, Skill skill) {
        List<Long> prerequisiteIds = prerequisiteRepository.findAllByMasterTreeId(skill.getMasterTree().getId()).stream()
                .filter(link -> link.getSkill().getId().equals(skill.getId()))
                .map(link -> link.getPrerequisiteSkill().getId())
                .toList();
        return userSkillRepository.findEarnedSkillIds(userId, skill.getMasterTree().getId())
                .containsAll(prerequisiteIds);
    }

    private Map<Long, Set<Long>> validateAndMapSelections(SubmitQuizAttemptRequest request,
            Map<Long, Question> questionsById, Map<Long, List<AnswerOption>> optionsByQuestionId) {
        Map<Long, Set<Long>> selections = new HashMap<>();
        Set<Long> submittedQuestionIds = new HashSet<>();
        for (SubmitQuizAttemptRequest.SubmittedQuestionAnswer answer : request.answers()) {
            Long questionId = answer.questionId();
            if (!submittedQuestionIds.add(questionId)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A question can only be answered once.");
            }
            if (!questionsById.containsKey(questionId)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A submitted question does not belong to this Quiz.");
            }
            Set<Long> selectedIds = new HashSet<>();
            for (Long optionId : answer.selectedOptionIds()) {
                if (!selectedIds.add(optionId)) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Duplicate answer option IDs are not allowed.");
                }
            }
            Set<Long> validIds = optionsByQuestionId.get(questionId).stream()
                    .map(AnswerOption::getId).collect(Collectors.toSet());
            if (!validIds.containsAll(selectedIds)) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "A selected answer option does not belong to its submitted question.");
            }
            selections.put(questionId, selectedIds);
        }
        return selections;
    }
}
