import { Component, DestroyRef, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { Observable, catchError, finalize, forkJoin, map, of, switchMap } from 'rxjs';
import { ApiService } from '../../../../core/services/api.service';
import { MyClassService } from '../../../../core/services/my-class.service';
import { LearningClassResponse } from '../../models/learning-class.model';
import { MasterTreeProgressResponse } from '../../models/learner-progress.model';
import { MasterTreeResponse } from '../../models/master-tree.model';
import { SkillResponse } from '../../models/skill.model';

interface SkillTreeSummary {
  tree: MasterTreeResponse;
  totalSkills: number | null;
  earnedSkills: number | null;
  progressPercentage: number | null;
  progressAvailable: boolean;
  finalMasterSkillTitle: string | null;
  finalSkillDetailsAvailable: boolean;
}

@Component({
  selector: 'app-joined-class-detail-page',
  standalone: false,
  templateUrl: './joined-class-detail-page.component.html',
  styleUrl: './joined-class-detail-page.component.css',
})
export class JoinedClassDetailPageComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly destroyRef = inject(DestroyRef);
  private readonly classesService = inject(MyClassService);
  private readonly api = inject(ApiService);

  readonly classroom = signal<LearningClassResponse | null>(null);
  readonly skillTrees = signal<SkillTreeSummary[]>([]);
  readonly loading = signal(false);
  readonly error = signal('');

  ngOnInit(): void {
    this.loadClassDetail();
  }

  loadClassDetail(): void {
    const classId = Number(this.route.snapshot.paramMap.get('classId'));
    if (!Number.isInteger(classId) || classId <= 0) {
      this.error.set('This class address is not valid.');
      return;
    }

    this.loading.set(true);
    this.error.set('');
    this.classroom.set(null);
    this.skillTrees.set([]);

    this.classesService.getClassById(classId)
      .pipe(
        switchMap((classroom) => {
          this.classroom.set(classroom);
          return this.classesService.listClassMasterTrees(classId).pipe(
            switchMap((trees) => trees.length > 0
              ? forkJoin(trees.map((tree) => this.loadSkillTreeSummary(tree)))
              : of([] as SkillTreeSummary[])),
          );
        }),
        finalize(() => this.loading.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: (skillTrees) => this.skillTrees.set(skillTrees),
        error: (failure: unknown) => this.error.set(
          this.api.getErrorMessage(failure, 'Unable to load this class and its SkillTrees.'),
        ),
      });
  }

  private loadSkillTreeSummary(tree: MasterTreeResponse): Observable<SkillTreeSummary> {
    return forkJoin({
      progress: this.classesService.getMasterTreeProgress(tree.id).pipe(
        catchError(() => of(null)),
      ),
      skills: this.classesService.listMasterTreeSkills(tree.id).pipe(
        catchError(() => of(null)),
      ),
    }).pipe(map(({ progress, skills }) => this.toSummary(tree, progress, skills)));
  }

  private toSummary(
    tree: MasterTreeResponse,
    progress: MasterTreeProgressResponse | null,
    skills: SkillResponse[] | null,
  ): SkillTreeSummary {
    const finalSkill = skills?.find((skill) => skill.finalMasterSkill) ?? null;
    return {
      tree,
      totalSkills: progress?.totalSkills ?? skills?.length ?? null,
      earnedSkills: progress?.earnedSkillCount ?? null,
      progressPercentage: progress?.progressPercentage ?? null,
      progressAvailable: progress !== null,
      finalMasterSkillTitle: finalSkill?.title ?? null,
      finalSkillDetailsAvailable: skills !== null,
    };
  }
}
