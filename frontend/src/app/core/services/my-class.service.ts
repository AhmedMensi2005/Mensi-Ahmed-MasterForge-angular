import { Injectable, inject } from '@angular/core';
import { EMPTY, Observable, expand, reduce } from 'rxjs';
import { ApiService } from './api.service';
import { CreateLearningClassRequest, JoinLearningClassRequest, LearningClassResponse } from '../../features/main/models/learning-class.model';
import { MasterTreeProgressResponse } from '../../features/main/models/learner-progress.model';
import { MasterTreeRequest, MasterTreeResponse, PageResponse } from '../../features/main/models/master-tree.model';
import { SkillResponse } from '../../features/main/models/skill.model';

@Injectable({ providedIn: 'root' })
export class MyClassService {
  private readonly api = inject(ApiService);

  getMyClass(): Observable<LearningClassResponse> {
    return this.api.get<LearningClassResponse>('/classes/my-class');
  }

  listJoinedClasses(): Observable<LearningClassResponse[]> {
    const getPage = (page: number) => this.api.get<PageResponse<LearningClassResponse>>(
      `/classes/joined?page=${page}&size=20&sort=learningClass.name,asc`,
    );

    return getPage(0).pipe(
      expand((response) => response.last ? EMPTY : getPage(response.number + 1)),
      reduce((classes, response) => [...classes, ...response.content], [] as LearningClassResponse[]),
    );
  }

  joinClass(request: JoinLearningClassRequest): Observable<LearningClassResponse> {
    return this.api.post<LearningClassResponse, JoinLearningClassRequest>('/classes/join', request);
  }

  getClassById(classId: number): Observable<LearningClassResponse> {
    return this.api.get<LearningClassResponse>(`/classes/${classId}`);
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

  getMasterTreeProgress(treeId: number): Observable<MasterTreeProgressResponse> {
    return this.api.get<MasterTreeProgressResponse>(`/mastertrees/${treeId}/progress`);
  }

  listMasterTreeSkills(treeId: number): Observable<SkillResponse[]> {
    const getPage = (page: number) => this.api.get<PageResponse<SkillResponse>>(
      `/mastertrees/${treeId}/skills?page=${page}&size=100&sort=position,asc`,
    );

    return getPage(0).pipe(
      expand((response) => response.last ? EMPTY : getPage(response.number + 1)),
      reduce((skills, response) => [...skills, ...response.content], [] as SkillResponse[]),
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
