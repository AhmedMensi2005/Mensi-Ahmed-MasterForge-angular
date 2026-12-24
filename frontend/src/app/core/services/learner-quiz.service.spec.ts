import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { ApiService } from './api.service';
import { LearnerQuizService } from './learner-quiz.service';
import {
  LearnerQuizResponse,
  QuizAttemptResultResponse,
  SubmitQuizAttemptRequest,
} from '../../features/main/models/learner-quiz.model';

describe('LearnerQuizService', () => {
  let service: LearnerQuizService;
  let api: {
    get: ReturnType<typeof vi.fn>;
    post: ReturnType<typeof vi.fn>;
  };

  const quiz: LearnerQuizResponse = {
    id: 7,
    title: 'Components check',
    description: null,
    questions: [],
  };
  const request: SubmitQuizAttemptRequest = {
    answers: [{ questionId: 1, selectedOptionIds: [10, 11] }],
  };
  const result: QuizAttemptResultResponse = {
    attemptId: 9,
    scorePercentage: 100,
    correctQuestions: 2,
    totalQuestions: 2,
    passed: true,
    newSkillAwarded: true,
    earnedSkillId: 13,
    skillEarnedAt: '2026-12-05T10:30:00Z',
    newBadgeAwarded: false,
    awardedBadgeId: null,
    badgeEarnedAt: null,
  };

  beforeEach(() => {
    api = {
      get: vi.fn().mockReturnValue(of(quiz)),
      post: vi.fn().mockReturnValue(of(result)),
    };
    TestBed.configureTestingModule({
      providers: [LearnerQuizService, { provide: ApiService, useValue: api }],
    });
    service = TestBed.inject(LearnerQuizService);
  });

  it('loads the learner-safe quiz for a skill', () => {
    let actual: LearnerQuizResponse | undefined;
    service.getQuizForSkill(13).subscribe((value) => actual = value);

    expect(api.get).toHaveBeenCalledWith('/skills/13/quiz');
    expect(actual).toEqual(quiz);
  });

  it('submits the selected answers to the quiz attempt endpoint', () => {
    let actual: QuizAttemptResultResponse | undefined;
    service.submitAttempt(7, request).subscribe((value) => actual = value);

    expect(api.post).toHaveBeenCalledWith('/quizzes/7/attempts', request);
    expect(actual).toEqual(result);
  });
});
