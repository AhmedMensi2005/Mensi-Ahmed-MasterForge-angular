import { ActivatedRoute } from '@angular/router';
import { TestBed } from '@angular/core/testing';
import { EMPTY, of, throwError } from 'rxjs';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { ApiService } from '../../../../core/services/api.service';
import { SkillResponse } from '../../models/skill.model';
import { MyClassService } from '../../../../core/services/my-class.service';
import { SkillService } from '../../../../core/services/skill.service';
import { SkillTreeWorkspacePageComponent } from './skill-tree-workspace-page.component';

describe('SkillTreeWorkspacePageComponent deletion', () => {
  const removedSkill: SkillResponse = {
    id: 42,
    masterTreeId: 7,
    title: 'Intermediate skill',
    description: null,
    difficulty: 'BEGINNER',
    xpReward: 25,
    position: 2,
    finalMasterSkill: false,
    createdAt: '',
    updatedAt: '',
  };
  const remainingSkill: SkillResponse = { ...removedSkill, id: 43, title: 'Advanced skill' };
  let component: SkillTreeWorkspacePageComponent;
  let skillService: {
    deleteSkill: ReturnType<typeof vi.fn>;
    getRoadmap: ReturnType<typeof vi.fn>;
  };

  beforeEach(() => {
    skillService = {
      deleteSkill: vi.fn(() => of(undefined)),
      getRoadmap: vi.fn(() => of({ skills: [remainingSkill], links: [] })),
    };
    TestBed.configureTestingModule({
      providers: [
        {
          provide: ActivatedRoute,
          useValue: {
            paramMap: EMPTY,
            snapshot: {
              paramMap: {
                get: (name: string) => name === 'id' ? '7' : null,
                has: () => false,
              },
            },
          },
        },
        { provide: ApiService, useValue: { getErrorMessage: (_error: unknown, fallback: string) => fallback } },
        { provide: MyClassService, useValue: {} },
        { provide: SkillService, useValue: skillService },
      ],
    });
    component = TestBed.runInInjectionContext(() => new SkillTreeWorkspacePageComponent());
    component.tree.set({
      id: 7,
      classId: 3,
      title: 'Web development',
      description: null,
      iconUrl: null,
      visibility: 'PRIVATE',
      createdAt: '',
      updatedAt: '',
    });
    component.selectedSkill.set(removedSkill);
  });

  it('removes the selected skill, clears selection, and reloads the roadmap', () => {
    component.confirmDeleteSkill();

    expect(skillService.deleteSkill).toHaveBeenCalledWith(42);
    expect(skillService.getRoadmap).toHaveBeenCalledWith(7);
    expect(component.skills()).toEqual([remainingSkill]);
    expect(component.selectedSkill()).toBeNull();
    expect(component.deletingSkill()).toBe(false);
  });

  it('keeps the selected skill and displays an error if deletion fails', () => {
    skillService.deleteSkill.mockReturnValue(throwError(() => new Error('Request failed')));

    component.confirmDeleteSkill();

    expect(component.selectedSkill()).toEqual(removedSkill);
    expect(component.deleteSkillError()).toBe('The skill could not be deleted. Check your access and try again.');
    expect(skillService.getRoadmap).not.toHaveBeenCalled();
    expect(component.deletingSkill()).toBe(false);
  });
});
