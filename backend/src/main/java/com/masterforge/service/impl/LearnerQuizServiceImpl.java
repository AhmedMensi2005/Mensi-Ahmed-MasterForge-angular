package com.masterforge.service.impl;

import com.masterforge.dto.response.LearnerQuizOptionResponse;
import com.masterforge.dto.response.LearnerQuizQuestionResponse;
import com.masterforge.dto.response.LearnerQuizResponse;
import com.masterforge.entity.AnswerOption;
import com.masterforge.entity.Question;
import com.masterforge.entity.Quiz;
import com.masterforge.entity.Skill;
import com.masterforge.entity.SkillPrerequisite;
import com.masterforge.entity.User;
import com.masterforge.repository.AnswerOptionRepository;
import com.masterforge.repository.QuestionRepository;
import com.masterforge.repository.QuizRepository;
import com.masterforge.repository.SkillPrerequisiteRepository;
import com.masterforge.repository.SkillRepository;
import com.masterforge.repository.UserRepository;
import com.masterforge.repository.UserSkillRepository;
import com.masterforge.service.LearnerQuizService;
import com.masterforge.service.RoadmapAccessService;
import java.util.List;
import java.util.Set;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class LearnerQuizServiceImpl implements LearnerQuizService {

    private static final int OPTIONS_PER_QUESTION = 4;

    private final UserRepository userRepository;
    private final SkillRepository skillRepository;
    private final RoadmapAccessService roadmapAccessService;
    private final UserSkillRepository userSkillRepository;
    private final SkillPrerequisiteRepository prerequisiteRepository;
    private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;
    private final AnswerOptionRepository answerOptionRepository;

    public LearnerQuizServiceImpl(UserRepository userRepository, SkillRepository skillRepository,
            RoadmapAccessService roadmapAccessService, UserSkillRepository userSkillRepository,
            SkillPrerequisiteRepository prerequisiteRepository, QuizRepository quizRepository,
            QuestionRepository questionRepository, AnswerOptionRepository answerOptionRepository) {
        this.userRepository = userRepository;
        this.skillRepository = skillRepository;
        this.roadmapAccessService = roadmapAccessService;
        this.userSkillRepository = userSkillRepository;
        this.prerequisiteRepository = prerequisiteRepository;
        this.quizRepository = quizRepository;
        this.questionRepository = questionRepository;
        this.answerOptionRepository = answerOptionRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public LearnerQuizResponse getForSkill(Long skillId, String authenticatedEmail) {
        User user = userRepository.findByEmailIgnoreCase(authenticatedEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Authenticated user not found."));
        Skill skill = skillRepository.findById(skillId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Skill not found."));
        roadmapAccessService.requireLearnerAccess(user, skill.getMasterTree(),
                "You must be enrolled in the class or use a public roadmap to access this Quiz.");

        boolean alreadyEarned = userSkillRepository.existsByUserIdAndSkillId(user.getId(), skillId);
        if (!alreadyEarned && !hasEarnedAllPrerequisites(user.getId(), skill)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "This skill is locked until all prerequisites are earned.");
        }

        Quiz quiz = quizRepository.findBySkillId(skillId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No Quiz is associated with this Skill."));
        List<Question> questions = questionRepository.findAllByQuizIdOrderByPositionAsc(quiz.getId());
        if (questions.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This Quiz has no questions.");
        }

        List<LearnerQuizQuestionResponse> questionResponses = questions.stream()
                .map(this::toLearnerQuestion)
                .toList();
        return new LearnerQuizResponse(quiz.getId(), quiz.getTitle(), quiz.getDescription(), questionResponses);
    }

    private boolean hasEarnedAllPrerequisites(Long userId, Skill skill) {
        List<Long> prerequisiteIds = prerequisiteRepository.findAllByMasterTreeId(skill.getMasterTree().getId()).stream()
                .filter(link -> link.getSkill().getId().equals(skill.getId()))
                .map(link -> link.getPrerequisiteSkill().getId())
                .toList();
        Set<Long> earnedIds = userSkillRepository.findEarnedSkillIds(userId, skill.getMasterTree().getId());
        return earnedIds.containsAll(prerequisiteIds);
    }

    private LearnerQuizQuestionResponse toLearnerQuestion(Question question) {
        List<AnswerOption> options = answerOptionRepository.findAllByQuestionIdOrderByPositionAsc(question.getId());
        if (options.size() != OPTIONS_PER_QUESTION) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Every learner Quiz question must have exactly four answer options.");
        }
        List<LearnerQuizOptionResponse> optionResponses = options.stream()
                .map(option -> new LearnerQuizOptionResponse(option.getId(), option.getContent(), option.getPosition()))
                .toList();
        return new LearnerQuizQuestionResponse(question.getId(), question.getContent(), question.getPosition(), optionResponses);
    }
}
