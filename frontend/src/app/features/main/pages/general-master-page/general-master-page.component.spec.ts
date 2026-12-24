import { TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { of } from 'rxjs';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { ApiService } from '../../../../core/services/api.service';
import { SkillService } from '../../../../core/services/skill.service';
import { PublicRoadmapResponse } from '../../models/public-roadmap.model';
import { GeneralMasterPageComponent } from './general-master-page.component';

describe('GeneralMasterPageComponent', () => {
  const roadmap: PublicRoadmapResponse = {
    id: 8,
    classId: 5,
    title: 'Modern Frontend Development',
    description: 'Build accessible, responsive web interfaces.',
    iconUrl: null,
    visibility: 'PUBLIC',
    skillCount: 2,
    earnedSkillCount: 1,
    progressPercentage: 50,
    progressStatus: 'IN_PROGRESS',
  };

  let component: GeneralMasterPageComponent;
  let skillService: {
    listPublicRoadmaps: ReturnType<typeof vi.fn>;
  };
  let router: { navigate: ReturnType<typeof vi.fn> };

  beforeEach(() => {
    skillService = {
      listPublicRoadmaps: vi.fn(() => of([roadmap])),
    };
    router = { navigate: vi.fn(() => Promise.resolve(true)) };
    TestBed.configureTestingModule({
      providers: [
        { provide: SkillService, useValue: skillService },
        { provide: Router, useValue: router },
        {
          provide: ApiService,
          useValue: { getErrorMessage: (_error: unknown, fallback: string) => fallback },
        },
      ],
    });
    component = TestBed.runInInjectionContext(() => new GeneralMasterPageComponent());
  });

  it('loads the public roadmap catalog on init', () => {
    component.ngOnInit();

    expect(skillService.listPublicRoadmaps).toHaveBeenCalledTimes(1);
    expect(skillService.listPublicRoadmaps).toHaveBeenCalledWith({ sort: 'progress,desc' });
    expect(component.roadmaps()).toEqual([roadmap]);
    expect(component.loading()).toBe(false);
    expect(component.error()).toBe('');
  });

  it('requests the catalog with search, skill-count and sort query values', () => {
    vi.useFakeTimers();
    try {
      component.ngOnInit();
      component.filterForm.patchValue({
        search: '  angular ',
        status: 'IN_PROGRESS',
        minSkills: 2,
        maxSkills: 6,
        sort: 'createdAt,desc',
      });

      vi.advanceTimersByTime(300);

      expect(skillService.listPublicRoadmaps).toHaveBeenCalledTimes(2);
      expect(skillService.listPublicRoadmaps).toHaveBeenLastCalledWith({
        search: 'angular',
        status: 'IN_PROGRESS',
        minSkills: 2,
        maxSkills: 6,
        sort: 'createdAt,desc',
      });
    } finally {
      vi.useRealTimers();
    }
  });

  it('resets active filters back to the default catalog query', () => {
    vi.useFakeTimers();
    try {
      component.ngOnInit();
      component.filterForm.patchValue({
        search: 'angular',
        status: 'IN_PROGRESS',
        minSkills: 2,
        sort: 'title,desc',
      });
      vi.advanceTimersByTime(300);
      expect(component.hasActiveFilters()).toBe(true);

      component.resetFilters();
      vi.advanceTimersByTime(300);

      expect(component.hasActiveFilters()).toBe(false);
      expect(skillService.listPublicRoadmaps).toHaveBeenLastCalledWith({ sort: 'progress,desc' });
    } finally {
      vi.useRealTimers();
    }
  });

  it('navigates to the dedicated playable roadmap page when a roadmap is opened', () => {
    component.ngOnInit();
    component.openRoadmap(roadmap);

    expect(router.navigate).toHaveBeenCalledWith(['/main/master/roadmaps', 8]);
  });
});
