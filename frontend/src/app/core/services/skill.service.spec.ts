import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { PublicRoadmapResponse } from '../../features/main/models/public-roadmap.model';
import { SkillService } from './skill.service';

describe('SkillService', () => {
  let service: SkillService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(SkillService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('sends skill deletion to the backend and completes on success', () => {
    let completed = false;
    service.deleteSkill(42).subscribe(() => completed = true);

    const request = http.expectOne('/api/skills/42');
    expect(request.request.method).toBe('DELETE');
    request.flush(null);

    expect(completed).toBe(true);
  });

  it('loads every page of public roadmaps for the General Master catalog', () => {
    const first: PublicRoadmapResponse = {
      id: 8,
      classId: 5,
      title: 'Cybersecurity Essentials',
      description: null,
      iconUrl: null,
      visibility: 'PUBLIC',
      skillCount: 5,
      earnedSkillCount: 2,
      progressPercentage: 40,
      progressStatus: 'IN_PROGRESS',
    };
    const second: PublicRoadmapResponse = {
      ...first,
      id: 9,
      title: 'DevOps & Containers',
    };
    let actual: PublicRoadmapResponse[] = [];

    service.listPublicRoadmaps().subscribe((roadmaps) => actual = roadmaps);

    const firstPage = http.expectOne('/api/mastertrees/public?page=0&size=20&sort=progress,desc');
    expect(firstPage.request.method).toBe('GET');
    firstPage.flush({
      content: [first],
      number: 0,
      totalPages: 2,
      totalElements: 2,
      first: true,
      last: false,
      empty: false,
    });

    const secondPage = http.expectOne('/api/mastertrees/public?page=1&size=20&sort=progress,desc');
    secondPage.flush({
      content: [second],
      number: 1,
      totalPages: 2,
      totalElements: 2,
      first: false,
      last: true,
      empty: false,
    });

    expect(actual).toEqual([first, second]);
  });

  it('adds search, skill range and sort values as catalog query parameters', () => {
    let actual: PublicRoadmapResponse[] = [];

    service.listPublicRoadmaps({
      search: 'Angular UI',
      status: 'IN_PROGRESS',
      minSkills: 2,
      maxSkills: 6,
      sort: 'createdAt,desc',
    }).subscribe((roadmaps) => actual = roadmaps);

    const request = http.expectOne(
      '/api/mastertrees/public?page=0&size=20&sort=createdAt,desc&search=Angular%20UI&minSkills=2&maxSkills=6&status=IN_PROGRESS',
    );
    expect(request.request.method).toBe('GET');
    request.flush({
      content: [],
      number: 0,
      totalPages: 0,
      totalElements: 0,
      first: true,
      last: true,
      empty: true,
    });

    expect(actual).toEqual([]);
  });
});
