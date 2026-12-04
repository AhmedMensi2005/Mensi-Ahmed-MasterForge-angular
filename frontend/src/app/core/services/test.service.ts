import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from './api.service';
import { CreateQuizRequest, QuizResponse } from '../../features/main/models/quiz.model';

@Injectable({ providedIn: 'root' })
export class TestService {
  private readonly api = inject(ApiService);

  getBySkill(skillId: number): Observable<QuizResponse[]> {
    return this.api.get<QuizResponse[]>(`/skills/${skillId}/quizzes`);
  }

  getById(quizId: number): Observable<QuizResponse> {
    return this.api.get<QuizResponse>(`/quizzes/${quizId}`);
  }

  createForSkill(skillId: number, request: CreateQuizRequest): Observable<QuizResponse> {
    return this.api.post<QuizResponse, CreateQuizRequest>(`/skills/${skillId}/quizzes`, request);
  }

  update(quizId: number, request: CreateQuizRequest): Observable<QuizResponse> {
    return this.api.put<QuizResponse, CreateQuizRequest>(`/quizzes/${quizId}`, request);
  }

  delete(quizId: number): Observable<void> {
    return this.api.delete<void>(`/quizzes/${quizId}`);
  }
}
