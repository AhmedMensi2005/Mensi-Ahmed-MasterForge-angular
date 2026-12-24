import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from './api.service';
import {
  LearnerQuizResponse,
  QuizAttemptResultResponse,
  SubmitQuizAttemptRequest,
} from '../../features/main/models/learner-quiz.model';

@Injectable({ providedIn: 'root' })
export class LearnerQuizService {
  private readonly api = inject(ApiService);

  getQuizForSkill(skillId: number): Observable<LearnerQuizResponse> {
    return this.api.get<LearnerQuizResponse>(`/skills/${skillId}/quiz`);
  }

  submitAttempt(quizId: number, request: SubmitQuizAttemptRequest): Observable<QuizAttemptResultResponse> {
    return this.api.post<QuizAttemptResultResponse, SubmitQuizAttemptRequest>(
      `/quizzes/${quizId}/attempts`,
      request,
    );
  }
}
