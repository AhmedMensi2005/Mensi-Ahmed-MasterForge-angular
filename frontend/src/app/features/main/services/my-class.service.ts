import { Injectable, inject } from '@angular/core';
import { EMPTY, Observable, expand, reduce } from 'rxjs';
import { ApiService } from '../../../core/services/api.service';
import { CreateLearningClassRequest, LearningClassResponse } from '../models/learning-class.model';
import { MasterTreeRequest, MasterTreeResponse, PageResponse } from '../models/master-tree.model';

@Injectable({ providedIn: 'root' })
export class MyClassService {
  private readonly api = inject(ApiService);

  getMyClass(): Observable<LearningClassResponse> {
    return this.api.get<LearningClassResponse>('/classes/my-class');
  }

  createClass(request: CreateLearningClassRequest): Observable<LearningClassResponse> {
    return this.api.post<LearningClassResponse, CreateLearningClassRequest>('/classes', request);
  }

  listClassMasterTrees(classId: number): Observable<MasterTreeResponse[]> {
    const getPage = (page: number) => this.api.get<PageResponse<MasterTreeResponse>>(
      `/classes/${classId}/mastertrees?page=${page}&size=20&sort=title,asc`,
    );

    return getPage(0).pipe(
      expand((response) => response.last ? EMPTY : getPage(response.number + 1)),
      reduce((trees, response) => [...trees, ...response.content], [] as MasterTreeResponse[]),
    );
  }

  getMasterTree(treeId: number): Observable<MasterTreeResponse> {
    return this.api.get<MasterTreeResponse>(`/mastertrees/${treeId}`);
  }

  deleteMasterTree(treeId: number): Observable<void> {
    return this.api.delete<void>(`/mastertrees/${treeId}`);
  }

  createMasterTree(classId: number, request: MasterTreeRequest): Observable<MasterTreeResponse> {
    return this.api.post<MasterTreeResponse, MasterTreeRequest>(`/classes/${classId}/mastertrees`, request);
  }

  updateMasterTree(treeId: number, request: MasterTreeRequest): Observable<MasterTreeResponse> {
    return this.api.put<MasterTreeResponse, MasterTreeRequest>(`/mastertrees/${treeId}`, request);
  }
}
