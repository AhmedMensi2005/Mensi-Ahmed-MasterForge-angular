import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from '../../../services/api.service';
import { CreateLearningClassRequest, LearningClassResponse } from '../models/learning-class.models';

@Injectable({ providedIn: 'root' })
export class MyClassService {
  private readonly api = inject(ApiService);

  getMyClass(): Observable<LearningClassResponse> {
    return this.api.get<LearningClassResponse>('/classes/my-class');
  }

  createClass(request: CreateLearningClassRequest): Observable<LearningClassResponse> {
    return this.api.post<LearningClassResponse, CreateLearningClassRequest>('/classes', request);
  }
}
