import { Component, DestroyRef, OnInit, computed, inject, signal } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Observable, finalize, forkJoin, map, switchMap, throwError } from 'rxjs';
import { ApiService } from '../../../../core/services/api.service';
import { MyClassService } from '../../../../core/services/my-class.service';
import { SkillService } from '../../../../core/services/skill.service';
import { LearningClassResponse } from '../../models/learning-class.model';
import { MasterTreeProgressResponse, SkillProgressItemResponse } from '../../models/learner-progress.model';
import { SkillRoadmapData, SkillResponse } from '../../models/skill.model';
import { MasterTreeResponse } from '../../models/master-tree.model';

interface LearnerRoadmapPageData {
  classroom: LearningClassResponse | null;
  tree: MasterTreeResponse;
  roadmap: SkillRoadmapData;
  progress: MasterTreeProgressResponse;
}

@Component({
  selector: 'app-learner-skill-tree-page',
  standalone: false,
  templateUrl: './learner-skill-tree-page.component.html',
  styleUrl: './learner-skill-tree-page.component.css',
})
export class LearnerSkillTreePageComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly destroyRef = inject(DestroyRef);
  private readonly classesService = inject(MyClassService);
  private readonly skillService = inject(SkillService);
  private readonly api = inject(ApiService);

  readonly generalMaster = this.route.snapshot.data['generalMaster'] === true;
  readonly classroom = signal<LearningClassResponse | null>(null);
  readonly tree = signal<MasterTreeResponse | null>(null);
  readonly roadmap = signal<SkillRoadmapData | null>(null);
  readonly progress = signal<MasterTreeProgressResponse | null>(null);
  readonly loading = signal(false);
  readonly error = signal('');
  readonly selectedSkillId = signal<number | null>(null);

  readonly skillStatuses = computed(() => new Map(
    (this.progress()?.skills ?? []).map((skill) => [skill.skillId, skill.status]),
  ));
  readonly selectedSkill = computed(() =>
    this.roadmap()?.skills.find((skill) => skill.id === this.selectedSkillId()) ?? null,
  );
  readonly selectedProgressItem = computed(() =>
    this.progress()?.skills.find((skill) => skill.skillId === this.selectedSkillId()) ?? null,
  );
  readonly missingPrerequisites = computed(() => {
    const prerequisites = this.selectedProgressItem()?.prerequisiteSkillIds ?? [];
    const skills = this.progress()?.skills ?? [];
    return prerequisites
      .map((skillId) => skills.find((skill) => skill.skillId === skillId))
      .filter((skill): skill is SkillProgressItemResponse => !!skill && skill.status !== 'EARNED');
  });

  ngOnInit(): void {
    this.loadRoadmap();
  }

  loadRoadmap(): void {
    const classId = this.generalMaster ? null : Number(this.route.snapshot.paramMap.get('classId'));
    const treeId = Number(this.route.snapshot.paramMap.get('masterTreeId'));
    const validClassId = this.generalMaster
      || (classId !== null && Number.isInteger(classId) && classId > 0);
    if (!validClassId || !Number.isInteger(treeId) || treeId <= 0) {
      this.error.set('This SkillTree address is not valid.');
      return;
    }

    this.loading.set(true);
    this.error.set('');
    this.classroom.set(null);
    this.tree.set(null);
    this.roadmap.set(null);
    this.progress.set(null);
    this.selectedSkillId.set(null);

    this.getLearnerRoadmap(classId, treeId)
      .pipe(
        finalize(() => this.loading.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: (data) => {
          this.classroom.set(data.classroom);
          this.tree.set(data.tree);
          this.roadmap.set(data.roadmap);
          this.progress.set(data.progress);
        },
        error: (failure: unknown) => this.error.set(
          this.api.getErrorMessage(failure, 'Unable to load this SkillTree or your learner progress.'),
        ),
      });
  }

  selectSkill(skill: SkillResponse): void {
    this.selectedSkillId.set(skill.id);
  }

  backLink(): (string | number)[] {
    return this.generalMaster
      ? ['/main/master']
      : ['/main/classes', this.classroom()?.id ?? ''];
  }

  quizLink(skillId: number): (string | number)[] {
    const treeId = this.tree()?.id;
    if (this.generalMaster && treeId !== undefined) {
      return ['/main/master/roadmaps', treeId, 'skills', skillId, 'quiz'];
    }
    return ['/main/classes', this.classroom()?.id ?? '', 'skill-trees', treeId ?? '', 'skills', skillId, 'quiz'];
  }

  private getLearnerRoadmap(classId: number | null, treeId: number): Observable<LearnerRoadmapPageData> {
    const loadRoadmapAndProgress = (
      tree: MasterTreeResponse,
      classroom: LearningClassResponse | null,
    ): Observable<LearnerRoadmapPageData> => forkJoin({
      roadmap: this.skillService.getRoadmap(treeId),
      progress: this.classesService.getMasterTreeProgress(treeId),
    }).pipe(map(({ roadmap, progress }) => ({ classroom, tree, roadmap, progress })));

    if (classId === null) {
      return this.classesService.getMasterTree(treeId).pipe(
        switchMap((tree) => loadRoadmapAndProgress(tree, null)),
      );
    }

    return forkJoin({
      classroom: this.classesService.getClassById(classId),
      tree: this.classesService.getMasterTree(treeId),
    }).pipe(
      switchMap(({ classroom, tree }) => {
        if (tree.classId !== classId) {
          return throwError(() => new Error('This SkillTree does not belong to the selected class.'));
        }
        return loadRoadmapAndProgress(tree, classroom);
      }),
    );
  }
}
