import { TestBed } from '@angular/core/testing';
import { ReactiveFormsModule } from '@angular/forms';
import { of } from 'rxjs';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { ApiService } from '../../../../core/services/api.service';
import { MyClassService } from '../../../../core/services/my-class.service';
import { LearningClassResponse } from '../../models/learning-class.model';
import { JoinedClassesPageComponent } from './joined-classes-page.component';

describe('JoinedClassesPageComponent', () => {
  const classroom: LearningClassResponse = {
    id: 3,
    name: 'Angular Mastery',
    description: 'A learning space.',
    visibility: 'PRIVATE',
    ownerId: 1,
    createdAt: '',
    updatedAt: '',
  };
  let component: JoinedClassesPageComponent;
  let classService: {
    listJoinedClasses: ReturnType<typeof vi.fn>;
    joinClass: ReturnType<typeof vi.fn>;
    listClassMasterTrees: ReturnType<typeof vi.fn>;
    getMasterTreeProgress: ReturnType<typeof vi.fn>;
  };

  beforeEach(() => {
    classService = {
      listJoinedClasses: vi.fn(() => of([])),
      joinClass: vi.fn(() => of(classroom)),
      listClassMasterTrees: vi.fn(() => of([])),
      getMasterTreeProgress: vi.fn(() => of(null)),
    };
    TestBed.configureTestingModule({
      imports: [ReactiveFormsModule],
      providers: [
        { provide: MyClassService, useValue: classService },
        { provide: ApiService, useValue: { getErrorMessage: (_error: unknown, fallback: string) => fallback } },
      ],
    });
    component = TestBed.runInInjectionContext(() => new JoinedClassesPageComponent());
  });

  it('loads the joined classes list and leaves the loading state', () => {
    component.loadJoinedClasses();

    expect(classService.listJoinedClasses).toHaveBeenCalled();
    expect(component.classes()).toEqual([]);
    expect(component.loadingClasses()).toBe(false);
    expect(component.classesError()).toBe('');
  });

  it('normalizes the join code before sending it to the backend', () => {
    component.joinForm.controls.joinCode.setValue('  mf7k9p2x  ');

    component.joinClass();

    expect(classService.joinClass).toHaveBeenCalledWith({ joinCode: 'MF7K9P2X' });
    expect(component.joinForm.controls.joinCode.value).toBe('MF7K9P2X');
  });
});
