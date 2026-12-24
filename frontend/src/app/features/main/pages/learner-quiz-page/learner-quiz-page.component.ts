import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, ElementRef, OnInit, ViewChild, computed, inject, signal } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Observable, finalize, forkJoin, of, switchMap, throwError } from 'rxjs';
import { ApiService } from '../../../../core/services/api.service';
import { LearnerQuizService } from '../../../../core/services/learner-quiz.service';
import { MyClassService } from '../../../../core/services/my-class.service';
import { SkillService } from '../../../../core/services/skill.service';
import { LearningClassResponse } from '../../models/learning-class.model';
import {
  LearnerQuizQuestionResponse,
  LearnerQuizResponse,
  QuizAttemptResultResponse,
  SubmitQuizAttemptRequest,
} from '../../models/learner-quiz.model';
import { MasterTreeResponse } from '../../models/master-tree.model';
import { SkillResponse } from '../../models/skill.model';

interface LearnerQuizPageData {
  classroom: LearningClassResponse | null;
  tree: MasterTreeResponse;
  skill: SkillResponse;
  quiz: LearnerQuizResponse;
}

@Component({
  selector: 'app-learner-quiz-page',
  standalone: false,
  templateUrl: './learner-quiz-page.component.html',
  styleUrl: './learner-quiz-page.component.css',
})
export class LearnerQuizPageComponent implements OnInit {
  @ViewChild('submitDialog') private submitDialog?: ElementRef<HTMLDialogElement>;

  private readonly route = inject(ActivatedRoute);
  private readonly destroyRef = inject(DestroyRef);
  private readonly classesService = inject(MyClassService);
  private readonly skillService = inject(SkillService);
  private readonly learnerQuizService = inject(LearnerQuizService);
  private readonly api = inject(ApiService);

  readonly generalMaster = this.route.snapshot.data['generalMaster'] === true;
  readonly classId = signal<number | null>(null);
  readonly treeId = signal<number | null>(null);
  readonly skillId = signal<number | null>(null);

  readonly classroom = signal<LearningClassResponse | null>(null);
  readonly tree = signal<MasterTreeResponse | null>(null);
  readonly skill = signal<SkillResponse | null>(null);
  readonly quiz = signal<LearnerQuizResponse | null>(null);

  readonly loading = signal(false);
  readonly error = signal('');
  readonly submitting = signal(false);
  readonly submitError = signal('');
  readonly result = signal<QuizAttemptResultResponse | null>(null);
  readonly currentIndex = signal(0);
  readonly answers = signal<Record<number, number[]>>({});

  readonly currentQuestion = computed(() => {
    const quiz = this.quiz();
    return quiz ? quiz.questions[this.currentIndex()] ?? null : null;
  });

  readonly totalQuestions = computed(() => this.quiz()?.questions.length ?? 0);

  readonly answeredCount = computed(() => {
    const quiz = this.quiz();
    if (!quiz) return 0;
    const answers = this.answers();
    return quiz.questions.filter((question) => (answers[question.id] ?? []).length > 0).length;
  });

  readonly unansweredQuestions = computed(() => {
    const quiz = this.quiz();
    if (!quiz) return [];
    const answers = this.answers();
    return quiz.questions.filter((question) => (answers[question.id] ?? []).length === 0);
  });

  readonly currentAnswer = computed(() => {
    const question = this.currentQuestion();
    return question ? this.answers()[question.id] ?? [] : [];
  });

  readonly progressPercentage = computed(() => {
    const total = this.totalQuestions();
    return total === 0 ? 0 : Math.round((this.answeredCount() / total) * 100);
  });

  readonly isFirstQuestion = computed(() => this.currentIndex() === 0);

  readonly isLastQuestion = computed(() =>
    this.totalQuestions() > 0 && this.currentIndex() >= this.totalQuestions() - 1,
  );

  readonly backLink = computed<(string | number)[]>(() => {
    const treeId = this.treeId();
    if (this.generalMaster) {
      return treeId !== null
        ? ['/main/master/roadmaps', treeId]
        : ['/main/master'];
    }
    const classId = this.classId();
    return classId !== null && treeId !== null
      ? ['/main/classes', classId, 'skill-trees', treeId]
      : ['/main/classes'];
  });

  ngOnInit(): void {
    const classId = this.generalMaster ? null : Number(this.route.snapshot.paramMap.get('classId'));
    const treeId = Number(this.route.snapshot.paramMap.get('masterTreeId'));
    const skillId = Number(this.route.snapshot.paramMap.get('skillId'));
    const validClassId = this.generalMaster
      || (classId !== null && Number.isInteger(classId) && classId > 0);
    const validIds = validClassId
      && [treeId, skillId].every((value) => Number.isInteger(value) && value > 0);
    if (!validIds) {
      this.error.set('This QCM address is not valid.');
      return;
    }

    this.classId.set(classId);
    this.treeId.set(treeId);
    this.skillId.set(skillId);
    this.loadQuiz();
  }

  loadQuiz(): void {
    const classId = this.classId();
    const treeId = this.treeId();
    const skillId = this.skillId();
    if (treeId === null || skillId === null || (!this.generalMaster && classId === null)) return;

    this.loading.set(true);
    this.error.set('');
    this.submitError.set('');
    this.result.set(null);
    this.answers.set({});
    this.currentIndex.set(0);

    this.getQuizData(classId, treeId, skillId)
      .pipe(
        finalize(() => this.loading.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: (data) => {
          this.classroom.set(data.classroom);
          this.tree.set(data.tree);
          this.skill.set(data.skill);
          this.quiz.set(data.quiz);
        },
        error: (failure: unknown) => this.error.set(this.getLoadError(failure)),
      });
  }

  toggleOption(optionId: number): void {
    const question = this.currentQuestion();
    if (!question || this.submitting() || this.result()) return;

    const selected = this.answers()[question.id] ?? [];
    const next = selected.includes(optionId)
      ? selected.filter((id) => id !== optionId)
      : [...selected, optionId];
    this.answers.set({ ...this.answers(), [question.id]: next });
  }

  isAnswered(questionId: number): boolean {
    return (this.answers()[questionId] ?? []).length > 0;
  }

  selectQuestion(index: number): void {
    if (index < 0 || index >= this.totalQuestions() || this.submitting()) return;
    this.currentIndex.set(index);
  }

  previousQuestion(): void {
    this.selectQuestion(this.currentIndex() - 1);
  }

  nextQuestion(): void {
    this.selectQuestion(this.currentIndex() + 1);
  }

  openSubmitDialog(): void {
    if (!this.quiz() || this.submitting() || this.result()) return;
    this.submitError.set('');
    this.submitDialog?.nativeElement.showModal();
  }

  closeSubmitDialog(): void {
    if (!this.submitting()) this.submitDialog?.nativeElement.close();
  }

  onSubmitDialogClick(event: MouseEvent): void {
    if (event.target === event.currentTarget) this.closeSubmitDialog();
  }

  onSubmitDialogCancel(event: Event): void {
    if (this.submitting()) event.preventDefault();
  }

  submitAttempt(): void {
    const quiz = this.quiz();
    if (!quiz || this.submitting() || this.result()) return;

    this.submitting.set(true);
    this.submitError.set('');
    const request: SubmitQuizAttemptRequest = {
      answers: quiz.questions.map((question) => ({
        questionId: question.id,
        selectedOptionIds: [...(this.answers()[question.id] ?? [])],
      })),
    };

    this.learnerQuizService.submitAttempt(quiz.id, request)
      .pipe(
        finalize(() => this.submitting.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: (result) => {
          this.result.set(result);
          this.submitDialog?.nativeElement.close();
          this.currentIndex.set(0);
        },
        error: (failure: unknown) => this.submitError.set(this.getSubmitError(failure)),
      });
  }

  retake(): void {
    if (this.submitting()) return;
    this.result.set(null);
    this.submitError.set('');
    this.answers.set({});
    this.currentIndex.set(0);
  }

  trackQuestion(_index: number, question: LearnerQuizQuestionResponse): number {
    return question.id;
  }

  private getQuizData(classId: number | null, treeId: number, skillId: number): Observable<LearnerQuizPageData> {
    const classroom$ = classId === null
      ? of(null)
      : this.classesService.getClassById(classId);
    return forkJoin({
      classroom: classroom$,
      tree: this.classesService.getMasterTree(treeId),
      skill: this.skillService.getSkill(skillId),
      quiz: this.learnerQuizService.getQuizForSkill(skillId),
    }).pipe(
      switchMap(({ classroom, tree, skill, quiz }) => {
        if ((classId !== null && tree.classId !== classId) || skill.masterTreeId !== treeId) {
          return throwError(() => new Error('This QCM does not belong to the selected SkillTree.'));
        }
        return of({ classroom, tree, skill, quiz });
      }),
    );
  }

  private getLoadError(error: unknown): string {
    if (error instanceof HttpErrorResponse) {
      if (error.status === 403) {
        return this.api.getErrorMessage(error, 'This skill is still locked. Earn its prerequisites first.');
      }
      if (error.status === 404) {
        return this.api.getErrorMessage(error, 'No QCM is available for this skill yet.');
      }
      if (error.status === 409) {
        return this.api.getErrorMessage(error, 'This QCM is not ready to be taken yet.');
      }
    }
    return this.api.getErrorMessage(error, 'Unable to load this QCM. Try again.');
  }

  private getSubmitError(error: unknown): string {
    if (error instanceof HttpErrorResponse && error.status === 403) {
      return this.api.getErrorMessage(error, 'This skill is locked. Return to the roadmap and try again.');
    }
    return this.api.getErrorMessage(error, 'Unable to submit your answers. Try again.');
  }
}
