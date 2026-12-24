import { TestBed } from '@angular/core/testing';
import { ActivatedRoute } from '@angular/router';
import { Subject, of } from 'rxjs';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { ApiService } from '../../../../core/services/api.service';
import { LearnerQuizService } from '../../../../core/services/learner-quiz.service';
import { MyClassService } from '../../../../core/services/my-class.service';
import { SkillService } from '../../../../core/services/skill.service';
import { LearningClassResponse } from '../../models/learning-class.model';
import {
  LearnerQuizResponse,
  QuizAttemptResultResponse,
} from '../../models/learner-quiz.model';
import { MasterTreeResponse } from '../../models/master-tree.model';
import { SkillResponse } from '../../models/skill.model';
import { LearnerQuizPageComponent } from './learner-quiz-page.component';

describe('LearnerQuizPageComponent', () => {
  const classroom: LearningClassResponse = {
    id: 3,
    name: 'Angular Mastery',
    description: null,
    visibility: 'PRIVATE',
    ownerId: 1,
    createdAt: '',
    updatedAt: '',
  };
  const tree: MasterTreeResponse = {
    id: 4,
    classId: 3,
    title: 'Angular Mastery Path',
    description: null,
    iconUrl: null,
    visibility: 'PRIVATE',
    createdAt: '',
    updatedAt: '',
  };
  const skill: SkillResponse = {
    id: 13,
    masterTreeId: 4,
    title: 'Components and Templates',
    description: null,
    difficulty: 'BEGINNER',
    xpReward: 50,
    position: 1,
    finalMasterSkill: false,
    createdAt: '',
    updatedAt: '',
  };
  const quiz: LearnerQuizResponse = {
    id: 7,
    title: 'Components check',
    description: null,
    questions: [
      {
        id: 1,
        content: 'Which decorator defines a component?',
        order: 1,
        options: [
          { id: 101, content: '@Component', order: 1 },
          { id: 102, content: '@Directive', order: 2 },
          { id: 103, content: '@Injectable', order: 3 },
          { id: 104, content: '@NgModule', order: 4 },
        ],
      },
      {
        id: 2,
        content: 'Which files can a component use?',
        order: 2,
        options: [
          { id: 201, content: 'Template', order: 1 },
          { id: 202, content: 'Styles', order: 2 },
          { id: 203, content: 'Tests', order: 3 },
          { id: 204, content: 'Routes', order: 4 },
        ],
      },
    ],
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

  let component: LearnerQuizPageComponent;
  let learnerQuizService: {
    getQuizForSkill: ReturnType<typeof vi.fn>;
    submitAttempt: ReturnType<typeof vi.fn>;
  };
  let classesService: {
    getClassById: ReturnType<typeof vi.fn>;
    getMasterTree: ReturnType<typeof vi.fn>;
  };

  const createComponent = (routeParams: Record<string, string>, data: Record<string, unknown> = {}) => {
    const generalMaster = data['generalMaster'] === true;
    const pageTree: MasterTreeResponse = generalMaster
      ? { ...tree, id: 8, classId: 5, visibility: 'PUBLIC' }
      : tree;
    const pageSkill: SkillResponse = { ...skill, masterTreeId: pageTree.id };
    learnerQuizService = {
      getQuizForSkill: vi.fn(() => of(quiz)),
      submitAttempt: vi.fn(() => of(result)),
    };
    classesService = {
      getClassById: vi.fn(() => of(classroom)),
      getMasterTree: vi.fn(() => of(pageTree)),
    };
    TestBed.resetTestingModule();
    TestBed.configureTestingModule({
      providers: [
        {
          provide: ActivatedRoute,
          useValue: {
            snapshot: {
              data,
              paramMap: {
                get: (key: string) => routeParams[key],
              },
            },
          },
        },
        { provide: MyClassService, useValue: classesService },
        { provide: SkillService, useValue: { getSkill: vi.fn(() => of(pageSkill)) } },
        { provide: LearnerQuizService, useValue: learnerQuizService },
        {
          provide: ApiService,
          useValue: { getErrorMessage: (_error: unknown, fallback: string) => fallback },
        },
      ],
    });
    return TestBed.runInInjectionContext(() => new LearnerQuizPageComponent());
  };

  beforeEach(() => {
    component = createComponent({ classId: '3', masterTreeId: '4', skillId: '13' });
  });

  it('loads the quiz and exposes its questions', () => {
    component.ngOnInit();

    expect(component.quiz()).toEqual(quiz);
    expect(component.totalQuestions()).toBe(2);
    expect(component.currentQuestion()?.id).toBe(1);
    expect(component.error()).toBe('');
  });

  it('adds and removes selected options for the current question', () => {
    component.ngOnInit();

    component.toggleOption(101);
    expect(component.currentAnswer()).toEqual([101]);

    component.toggleOption(102);
    expect(component.currentAnswer()).toEqual([101, 102]);

    component.toggleOption(101);
    expect(component.currentAnswer()).toEqual([102]);
  });

  it('submits every question once and ignores a second submit while pending', () => {
    const pending = new Subject<QuizAttemptResultResponse>();
    learnerQuizService.submitAttempt.mockReturnValue(pending.asObservable());
    component.ngOnInit();
    component.toggleOption(101);

    component.submitAttempt();
    component.submitAttempt();

    expect(learnerQuizService.submitAttempt).toHaveBeenCalledTimes(1);
    expect(learnerQuizService.submitAttempt).toHaveBeenCalledWith(7, {
      answers: [
        { questionId: 1, selectedOptionIds: [101] },
        { questionId: 2, selectedOptionIds: [] },
      ],
    });

    pending.next(result);
    pending.complete();
    expect(component.result()).toEqual(result);
  });

  it('resets the attempt when the learner chooses to retake the quiz', () => {
    component.ngOnInit();
    component.toggleOption(101);
    component.submitAttempt();

    expect(component.result()).toEqual(result);

    component.retake();

    expect(component.result()).toBeNull();
    expect(component.answers()).toEqual({});
    expect(component.currentIndex()).toBe(0);
  });

  it('loads a General Master QCM without a class route parameter', () => {
    component = createComponent(
      { masterTreeId: '8', skillId: '13' },
      { generalMaster: true },
    );

    component.ngOnInit();

    expect(component.error()).toBe('');
    expect(component.quiz()).toEqual(quiz);
    expect(classesService.getClassById).not.toHaveBeenCalled();
    expect(component.backLink()).toEqual(['/main/master/roadmaps', 8]);
    expect(component.classId()).toBeNull();
  });
});
