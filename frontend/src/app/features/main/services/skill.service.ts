import { Injectable, inject } from '@angular/core';
import { EMPTY, Observable, concatMap, expand, forkJoin, from, map, of, reduce, switchMap, toArray } from 'rxjs';
import { ApiService } from '../../../core/services/api.service';
import { PageResponse } from '../models/master-tree.model';
import { SkillRequest, SkillResponse, SkillRoadmapData } from '../models/skill.model';

@Injectable({ providedIn: 'root' })
export class SkillService {
  private readonly api = inject(ApiService);

  getRoadmap(masterTreeId: number): Observable<SkillRoadmapData> {
    return this.getAllPages<SkillResponse>(`/mastertrees/${masterTreeId}/skills`, 'position,asc').pipe(
      switchMap((skills) => {
        if (skills.length === 0) return of({ skills, links: [] });

        return forkJoin(skills.map((skill) =>
          this.getAllPages<SkillResponse>(`/skills/${skill.id}/prerequisites`).pipe(
            map((prerequisites) => prerequisites.map((prerequisite) => ({
              prerequisiteSkillId: prerequisite.id,
              skillId: skill.id,
            }))),
          ),
        )).pipe(
          map((linksBySkill) => ({ skills, links: linksBySkill.flat() })),
        );
      }),
    );
  }

  createSkillWithPrerequisites(
    masterTreeId: number,
    request: SkillRequest,
    prerequisiteIds: number[],
  ): Observable<SkillResponse> {
    return this.api.post<SkillResponse, SkillRequest>(
      `/mastertrees/${masterTreeId}/skills`,
      { ...request, finalMasterSkill: false },
    ).pipe(
      concatMap((created) => from(prerequisiteIds).pipe(
        concatMap((prerequisiteId) => this.api.post<unknown, void>(
          `/skills/${created.id}/prerequisites/${prerequisiteId}`,
          undefined,
        )),
        toArray(),
        concatMap(() => request.finalMasterSkill
          ? this.api.put<SkillResponse, SkillRequest>(`/skills/${created.id}`, request)
          : of(created)),
      )),
    );
  }

  deleteSkill(skillId: number): Observable<void> {
    return this.api.delete<void>(`/skills/${skillId}`);
  }

  updateSkillWithPrerequisites(
    skillId: number,
    request: SkillRequest,
    currentPrerequisiteIds: number[],
    nextPrerequisiteIds: number[],
    wasFinalMasterSkill: boolean,
  ): Observable<SkillResponse> {
    const currentIds = new Set(currentPrerequisiteIds);
    const nextIds = new Set(nextPrerequisiteIds);
    const addIds = [...nextIds].filter((id) => !currentIds.has(id));
    const removeIds = [...currentIds].filter((id) => !nextIds.has(id));
    const update = () => this.api.put<SkillResponse, SkillRequest>(`/skills/${skillId}`, request);
    const addLinks = () => from(addIds).pipe(
      concatMap((prerequisiteId) => this.api.post<unknown, void>(
        `/skills/${skillId}/prerequisites/${prerequisiteId}`,
        undefined,
      )),
      toArray(),
    );
    const removeLinks = () => from(removeIds).pipe(
      concatMap((prerequisiteId) => this.api.delete<void>(`/skills/${skillId}/prerequisites/${prerequisiteId}`)),
      toArray(),
    );

    if (wasFinalMasterSkill && !request.finalMasterSkill) {
      return update().pipe(
        concatMap((updated) => addLinks().pipe(concatMap(() => removeLinks()), map(() => updated))),
      );
    }

    return addLinks().pipe(
      concatMap(() => update()),
      concatMap((updated) => removeLinks().pipe(map(() => updated))),
    );
  }

  private getAllPages<T>(path: string, sort?: string): Observable<T[]> {
    const getPage = (page: number) => {
      const query = new URLSearchParams({ page: String(page), size: '100' });
      if (sort) query.set('sort', sort);
      return this.api.get<PageResponse<T>>(`${path}?${query.toString()}`);
    };

    return getPage(0).pipe(
      expand((response) => response.last ? EMPTY : getPage(response.number + 1)),
      reduce((items, response) => [...items, ...response.content], [] as T[]),
    );
  }
}
