import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, ElementRef, OnInit, ViewChild, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ActivatedRoute } from '@angular/router';
import { finalize } from 'rxjs';
import { ApiService } from '../../../../core/services/api.service';
import { MasterTreeResponse } from '../../models/master-tree.model';
import { SkillPrerequisiteLink, SkillRequest, SkillResponse } from '../../models/skill.model';
import { MyClassService } from '../../services/my-class.service';
import { SkillService } from '../../services/skill.service';
import { SkillFormValue } from '../../components/skill-form/skill-form.component';

@Component({
  selector: 'app-skill-tree-workspace-page',
  standalone: false,
  templateUrl: './skill-tree-workspace-page.component.html',
  styleUrl: './skill-tree-workspace-page.component.css',
})
export class SkillTreeWorkspacePageComponent implements OnInit {
  @ViewChild('deleteSkillDialog') private deleteSkillDialog?: ElementRef<HTMLDialogElement>;

  private readonly route = inject(ActivatedRoute);
  private readonly destroyRef = inject(DestroyRef);
  private readonly api = inject(ApiService);
  private readonly myClassService = inject(MyClassService);
  private readonly skillService = inject(SkillService);

  readonly tree = signal<MasterTreeResponse | null>(null);
  readonly loading = signal(true);
  readonly error = signal('');
  readonly skills = signal<SkillResponse[]>([]);
  readonly prerequisiteLinks = signal<SkillPrerequisiteLink[]>([]);
  readonly roadmapLoading = signal(false);
  readonly roadmapError = signal('');
  readonly showSkillForm = signal(false);
  readonly skillFormMode = signal<'create' | 'edit'>('create');
  readonly editingSkill = signal<SkillResponse | null>(null);
  readonly savingSkill = signal(false);
  readonly skillFormError = signal('');
  readonly selectedSkill = signal<SkillResponse | null>(null);
  readonly deletingSkill = signal(false);
  readonly deleteSkillError = signal('');

  ngOnInit(): void {
    this.route.paramMap
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe((params) => {
        const id = Number(params.get('id'));
        if (!Number.isSafeInteger(id) || id < 1) {
          this.tree.set(null);
          this.loading.set(false);
          this.error.set('This SkillTree address is not valid.');
          return;
        }
        this.loadTree(id);
      });
  }

  loadTree(id: number): void {
    this.loading.set(true);
    this.error.set('');
    this.myClassService.getMasterTree(id)
      .pipe(
        finalize(() => this.loading.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: (tree) => {
          this.tree.set(tree);
          this.selectedSkill.set(null);
          this.loadRoadmap(tree.id);
        },
        error: (error: unknown) => {
          const fallback = error instanceof HttpErrorResponse && error.status === 404
            ? 'This SkillTree could not be found.'
            : 'Unable to load this SkillTree.';
          this.error.set(this.api.getErrorMessage(error, fallback));
        },
      });
  }

  retry(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    if (Number.isSafeInteger(id) && id > 0) this.loadTree(id);
  }

  loadRoadmap(treeId = this.tree()?.id, selectSkillId?: number): void {
    if (treeId === undefined) return;
    const preserveSelectedId = selectSkillId ?? this.selectedSkill()?.id;

    this.roadmapLoading.set(true);
    this.roadmapError.set('');
    this.skillService.getRoadmap(treeId)
      .pipe(
        finalize(() => this.roadmapLoading.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: (roadmap) => {
          this.skills.set(roadmap.skills);
          this.prerequisiteLinks.set(roadmap.links);
          const selected = preserveSelectedId === undefined
            ? null
            : roadmap.skills.find((skill) => skill.id === preserveSelectedId) ?? null;
          this.selectedSkill.set(selected);
          if (this.skillFormMode() === 'edit') this.editingSkill.set(selected);
        },
        error: (error: unknown) => {
          this.roadmapError.set(this.api.getErrorMessage(error, 'Unable to load the skill prerequisite data.'));
        },
      });
  }

  hasFinalMasterSkill(): boolean {
    return this.skills().some((skill) => skill.finalMasterSkill);
  }

  openSkillForm(): void {
    this.skillFormError.set('');
    this.skillFormMode.set('create');
    this.editingSkill.set(null);
    this.showSkillForm.set(true);
  }

  openEditSkillForm(): void {
    const skill = this.selectedSkill();
    if (!skill) return;
    this.skillFormError.set('');
    this.skillFormMode.set('edit');
    this.editingSkill.set(skill);
    this.showSkillForm.set(true);
  }

  closeSkillForm(): void {
    if (this.savingSkill()) return;
    this.showSkillForm.set(false);
    this.skillFormError.set('');
    this.editingSkill.set(null);
  }

  addSkill(values: SkillFormValue): void {
    if (this.skillFormMode() === 'edit') {
      this.updateSkill(values);
      return;
    }
    const treeId = this.tree()?.id;
    if (treeId === undefined || this.savingSkill() || this.hasFinalMasterSkill()) return;

    const position = Math.max(0, ...this.skills().map((skill) => skill.position)) + 1;
    const request: SkillRequest = {
      title: values.title,
      description: values.description,
      difficulty: values.difficulty,
      xpReward: values.xpReward,
      position,
      finalMasterSkill: values.finalMasterSkill,
    };

    this.savingSkill.set(true);
    this.skillFormError.set('');
    this.skillService.createSkillWithPrerequisites(treeId, request, values.prerequisiteIds)
      .pipe(
        finalize(() => this.savingSkill.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: (skill) => {
          this.showSkillForm.set(false);
          this.skillFormMode.set('create');
          this.loadRoadmap(treeId, skill.id);
        },
        error: (error: unknown) => {
          this.skillFormError.set(this.api.getErrorMessage(
            error,
            'The skill may have been created, but its prerequisite setup did not finish. Reload the roadmap before trying again.',
          ));
          this.loadRoadmap(treeId);
        },
      });
  }

  private updateSkill(values: SkillFormValue): void {
    const treeId = this.tree()?.id;
    const skill = this.editingSkill();
    if (!skill || treeId === undefined || this.savingSkill()) return;

    const request: SkillRequest = {
      title: values.title,
      description: values.description,
      difficulty: values.difficulty,
      xpReward: values.xpReward,
      position: skill.position,
      finalMasterSkill: values.finalMasterSkill,
    };
    const currentPrerequisiteIds = this.prerequisiteLinks()
      .filter((link) => link.skillId === skill.id)
      .map((link) => link.prerequisiteSkillId);

    this.savingSkill.set(true);
    this.skillFormError.set('');
    this.skillService.updateSkillWithPrerequisites(
      skill.id, request, currentPrerequisiteIds, values.prerequisiteIds, skill.finalMasterSkill,
    ).pipe(
      finalize(() => this.savingSkill.set(false)),
      takeUntilDestroyed(this.destroyRef),
    ).subscribe({
      next: (updated) => {
        this.showSkillForm.set(false);
        this.skillFormMode.set('create');
        this.editingSkill.set(null);
        this.loadRoadmap(treeId, updated.id);
      },
      error: (error: unknown) => {
        this.skillFormError.set(this.api.getErrorMessage(
          error,
          'The skill update did not finish. Reloaded roadmap data will show any prerequisite changes already saved.',
        ));
        this.loadRoadmap(treeId, skill.id);
      },
    });
  }

  prerequisitesFor(skill: SkillResponse): SkillResponse[] {
    const prerequisiteIds = new Set(
      this.prerequisiteLinks()
        .filter((link) => link.skillId === skill.id)
        .map((link) => link.prerequisiteSkillId),
    );
    return this.skills().filter((candidate) => prerequisiteIds.has(candidate.id));
  }

  dependentsFor(skill: SkillResponse): SkillResponse[] {
    const dependentIds = new Set(
      this.prerequisiteLinks()
        .filter((link) => link.prerequisiteSkillId === skill.id)
        .map((link) => link.skillId),
    );
    return this.skills().filter((candidate) => dependentIds.has(candidate.id));
  }

  selectSkill(skill: SkillResponse): void {
    this.selectedSkill.set(skill);
  }

  openDeleteSkillDialog(): void {
    if (!this.selectedSkill()) return;
    this.deleteSkillError.set('');
    this.deleteSkillDialog?.nativeElement.showModal();
  }

  closeDeleteSkillDialog(): void {
    if (!this.deletingSkill()) this.deleteSkillDialog?.nativeElement.close();
  }

  onDeleteSkillDialogClick(event: MouseEvent): void {
    if (!this.deletingSkill() && event.target === event.currentTarget) this.closeDeleteSkillDialog();
  }

  onDeleteSkillDialogCancel(event: Event): void {
    if (this.deletingSkill()) event.preventDefault();
  }

  onDeleteSkillDialogClose(): void {
    this.deleteSkillError.set('');
  }

  confirmDeleteSkill(): void {
    const skill = this.selectedSkill();
    const treeId = this.tree()?.id;
    if (!skill || treeId === undefined || this.deletingSkill()) return;

    this.deletingSkill.set(true);
    this.deleteSkillError.set('');
    this.skillService.deleteSkill(skill.id)
      .pipe(
        finalize(() => this.deletingSkill.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: () => {
          this.deleteSkillDialog?.nativeElement.close();
          this.selectedSkill.set(null);
          this.loadRoadmap(treeId);
        },
        error: (error: unknown) => {
          this.deleteSkillError.set(this.api.getErrorMessage(
            error,
            'The skill could not be deleted. Check your access and try again.',
          ));
        },
      });
  }
}
