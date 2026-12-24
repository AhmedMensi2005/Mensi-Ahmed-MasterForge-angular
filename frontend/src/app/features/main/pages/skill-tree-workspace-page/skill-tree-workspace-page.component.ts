import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, ElementRef, OnInit, ViewChild, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ActivatedRoute, Router } from '@angular/router';
import { finalize } from 'rxjs';
import { ApiService } from '../../../../core/services/api.service';
import { TestService } from '../../../../core/services/test.service';
import { MasterTreeResponse } from '../../models/master-tree.model';
import { CreateQuizRequest, QuizResponse } from '../../../qcm/models/quiz.model';
import { SkillPrerequisiteLink, SkillRequest, SkillResponse } from '../../models/skill.model';
import { MyClassService } from '../../../../core/services/my-class.service';
import { SkillService } from '../../../../core/services/skill.service';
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
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);
  private readonly api = inject(ApiService);
  private readonly testService = inject(TestService);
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
  readonly qcmManagementOpen = signal(false);
  readonly qcmFormOpen = signal(false);
  readonly qcmFormMode = signal<'create' | 'edit'>('create');
  readonly editingQcm = signal<QuizResponse | null>(null);
  readonly loadingQcmEdit = signal(false);
  readonly qcmEditError = signal('');
  readonly qcmEditId = signal<number | null>(null);
  readonly savingQcm = signal(false);
  readonly qcmFormError = signal('');
  readonly qcmSuccess = signal('');
  readonly deletingSkill = signal(false);
  readonly deleteSkillError = signal('');
  private qcmEditRequestVersion = 0;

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
        this.qcmManagementOpen.set(params.has('skillId'));
        this.qcmFormOpen.set(false);
        this.qcmFormMode.set('create');
        this.editingQcm.set(null);
        this.loadingQcmEdit.set(false);
        this.qcmEditError.set('');
        this.qcmEditId.set(null);
        this.qcmEditRequestVersion += 1;
        this.qcmFormError.set('');
        this.qcmSuccess.set('');
        this.loadTree(id);
      });
  }

  loadTree(id: number): void {
    this.loading.set(true);
    this.error.set('');
    this.qcmManagementOpen.set(this.route.snapshot.paramMap.has('skillId'));
    this.myClassService.getMasterTree(id)
      .pipe(
        finalize(() => this.loading.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: (tree) => {
          this.tree.set(tree);
          this.selectedSkill.set(null);
          const skillId = Number(this.route.snapshot.paramMap.get('skillId'));
          this.loadRoadmap(tree.id, Number.isSafeInteger(skillId) && skillId > 0 ? skillId : undefined);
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
          const currentTreeId = Number(this.route.snapshot.paramMap.get('id'));
          const currentQcmSkillId = Number(this.route.snapshot.paramMap.get('skillId'));
          if (currentTreeId !== treeId || (this.route.snapshot.paramMap.has('skillId')
            && preserveSelectedId !== currentQcmSkillId)) return;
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
    this.qcmManagementOpen.set(false);
  }

  openQcmManagement(): void {
    const tree = this.tree();
    const skill = this.selectedSkill();
    if (!tree || !skill) return;
    void this.router.navigate(['/main/myclass/skill-trees', tree.id, 'qcm', skill.id]);
  }

  closeQcmManagement(): void {
    const tree = this.tree();
    if (!tree) return;
    void this.router.navigate(['/main/myclass/skill-trees', tree.id]);
  }

  openQcmForm(): void {
    this.qcmFormMode.set('create');
    this.editingQcm.set(null);
    this.qcmFormError.set('');
    this.qcmSuccess.set('');
    this.qcmFormOpen.set(true);
  }

  closeQcmForm(): void {
    if (this.savingQcm()) return;
    this.qcmFormOpen.set(false);
    this.editingQcm.set(null);
    this.qcmFormMode.set('create');
  }

  clearQcmFormError(): void {
    this.qcmFormError.set('');
  }

  openQcmEdit(quizId: number): void {
    const skillId = this.selectedSkill()?.id;
    if (skillId === undefined || this.savingQcm()) return;

    const requestVersion = ++this.qcmEditRequestVersion;
    this.qcmEditId.set(quizId);
    this.qcmEditError.set('');
    this.qcmFormError.set('');
    this.qcmSuccess.set('');
    this.qcmFormOpen.set(false);
    this.loadingQcmEdit.set(true);
    this.testService.getById(quizId)
      .pipe(
        finalize(() => {
          if (requestVersion === this.qcmEditRequestVersion) this.loadingQcmEdit.set(false);
        }),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: (quiz) => {
          if (requestVersion !== this.qcmEditRequestVersion || skillId !== this.selectedSkill()?.id) return;
          if (quiz.skillId !== skillId) {
            this.qcmEditError.set('This test is not associated with the selected skill.');
            return;
          }
          this.qcmFormMode.set('edit');
          this.editingQcm.set(quiz);
          this.qcmFormOpen.set(true);
        },
        error: (error: unknown) => {
          if (requestVersion === this.qcmEditRequestVersion) {
            this.qcmEditError.set(this.api.getErrorMessage(error, 'Unable to load this QCM test.'));
          }
        },
      });
  }

  retryQcmEdit(): void {
    const quizId = this.qcmEditId();
    if (quizId !== null) this.openQcmEdit(quizId);
  }

  saveQcm(request: CreateQuizRequest): void {
    if (this.savingQcm()) return;
    if (this.qcmFormMode() === 'edit') {
      this.updateQcm(request);
      return;
    }
    this.createQcm(request);
  }

  private createQcm(request: CreateQuizRequest): void {
    const skillId = this.selectedSkill()?.id;
    if (skillId === undefined || this.savingQcm()) return;

    this.savingQcm.set(true);
    this.qcmFormError.set('');
    this.testService.createForSkill(skillId, request)
      .pipe(
        finalize(() => this.savingQcm.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: (created) => {
          this.qcmFormOpen.set(false);
          this.qcmFormMode.set('create');
          this.qcmSuccess.set(`“${created.title}” was created successfully.`);
        },
        error: (error: unknown) => {
          this.qcmFormError.set(this.api.getErrorMessage(error, 'Unable to create this QCM test. Check the form and try again.'));
        },
      });
  }

  private updateQcm(request: CreateQuizRequest): void {
    const quizId = this.editingQcm()?.id;
    if (quizId === undefined || this.savingQcm()) return;

    this.savingQcm.set(true);
    this.qcmFormError.set('');
    this.testService.update(quizId, request)
      .pipe(
        finalize(() => this.savingQcm.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: (updated) => {
          this.qcmFormOpen.set(false);
          this.qcmFormMode.set('create');
          this.editingQcm.set(null);
          this.qcmSuccess.set(`“${updated.title}” was updated successfully.`);
        },
        error: (error: unknown) => {
          this.qcmFormError.set(this.api.getErrorMessage(error, 'Unable to update this QCM test. Check the form and try again.'));
        },
      });
  }

  onQcmDeleted(title: string): void {
    this.qcmSuccess.set(`“${title}” was deleted successfully.`);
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
