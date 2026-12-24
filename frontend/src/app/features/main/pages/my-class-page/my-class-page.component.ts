import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, ElementRef, OnInit, ViewChild, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
import { ApiService } from '../../../../core/services/api.service';
import { AuthService } from '../../../../core/services/auth.service';
import { ClassVisibility, LearningClassResponse } from '../../models/learning-class.model';
import { MasterTreeRequest, MasterTreeResponse } from '../../models/master-tree.model';
import { MyClassService } from '../../../../core/services/my-class.service';
import { SkillTreeFormValue } from '../../components/skill-tree-form/skill-tree-form.component';

@Component({
  selector: 'app-my-class-page',
  standalone: false,
  templateUrl: './my-class-page.component.html',
  styleUrl: './my-class-page.component.css',
})
export class MyClassPageComponent implements OnInit {
  @ViewChild('createDialog') private createDialog?: ElementRef<HTMLDialogElement>;
  @ViewChild('deleteDialog') private deleteDialog?: ElementRef<HTMLDialogElement>;

  private readonly formBuilder = inject(FormBuilder);
  private readonly destroyRef = inject(DestroyRef);
  private readonly api = inject(ApiService);
  private readonly myClassService = inject(MyClassService);
  readonly auth = inject(AuthService);

  readonly loading = signal(false);
  readonly saving = signal(false);
  readonly submitted = signal(false);
  readonly ownedClass = signal<LearningClassResponse | null>(null);
  readonly skillTrees = signal<MasterTreeResponse[]>([]);
  readonly loadError = signal('');
  readonly formError = signal('');
  readonly joinCodeCopyStatus = signal<'idle' | 'copied' | 'failed'>('idle');
  readonly skillTreesLoading = signal(false);
  readonly skillTreesError = signal('');
  readonly selectedTreeToDelete = signal<MasterTreeResponse | null>(null);
  readonly deletingTree = signal(false);
  readonly deleteError = signal('');
  readonly skillTreeFormMode = signal<'create' | 'edit' | null>(null);
  readonly editingSkillTree = signal<MasterTreeResponse | null>(null);
  readonly savingSkillTree = signal(false);
  readonly skillTreeFormError = signal('');

  readonly form = this.formBuilder.nonNullable.group({
    name: ['', [Validators.required, Validators.pattern(/\S/), Validators.maxLength(150)]],
    description: ['', [Validators.maxLength(2000)]],
    visibility: this.formBuilder.nonNullable.control<ClassVisibility>('PRIVATE', Validators.required),
  });

  ngOnInit(): void {
    if (!this.auth.isAuthenticated()) return;
    this.loadMyClass();
  }

  loadMyClass(): void {
    if (!this.auth.isAuthenticated()) return;

    this.loading.set(true);
    this.loadError.set('');
    this.myClassService.getMyClass()
      .pipe(
        finalize(() => this.loading.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: (classroom) => {
          this.ownedClass.set(classroom);
          this.loadSkillTrees(classroom.id);
        },
        error: (error: unknown) => {
          if (error instanceof HttpErrorResponse && error.status === 404) {
            this.ownedClass.set(null);
            this.skillTrees.set([]);
            return;
          }
          this.loadError.set(this.api.getErrorMessage(error, 'Unable to load your class.'));
        },
      });
  }

  openCreateDialog(): void {
    this.formError.set('');
    this.createDialog?.nativeElement.showModal();
  }

  closeCreateDialog(): void {
    this.createDialog?.nativeElement.close();
  }

  onDialogClose(): void {
    this.form.reset({ name: '', description: '', visibility: 'PRIVATE' });
    this.submitted.set(false);
    this.formError.set('');
  }

  onDialogClick(event: MouseEvent): void {
    if (event.target === event.currentTarget) this.closeCreateDialog();
  }

  async copyJoinCode(code: string | null | undefined): Promise<void> {
    if (!code) return;

    try {
      await navigator.clipboard.writeText(code);
      this.joinCodeCopyStatus.set('copied');
    } catch {
      this.joinCodeCopyStatus.set('failed');
    }
  }

  loadSkillTrees(classId = this.ownedClass()?.id): void {
    if (classId === undefined) return;

    this.skillTreesLoading.set(true);
    this.skillTreesError.set('');
    this.myClassService.listClassMasterTrees(classId)
      .pipe(
        finalize(() => this.skillTreesLoading.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: (trees) => this.skillTrees.set(trees),
        error: (error: unknown) => {
          this.skillTreesError.set(this.api.getErrorMessage(error, 'Unable to load this class’s SkillTrees.'));
        },
      });
  }

  openDeleteDialog(tree: MasterTreeResponse): void {
    this.selectedTreeToDelete.set(tree);
    this.deleteError.set('');
    this.deleteDialog?.nativeElement.showModal();
  }

  openSkillTreeCreateForm(): void {
    this.editingSkillTree.set(null);
    this.skillTreeFormError.set('');
    this.skillTreeFormMode.set('create');
  }

  openSkillTreeEditForm(tree: MasterTreeResponse): void {
    this.editingSkillTree.set(tree);
    this.skillTreeFormError.set('');
    this.skillTreeFormMode.set('edit');
  }

  closeSkillTreeForm(): void {
    if (this.savingSkillTree()) return;
    this.skillTreeFormMode.set(null);
    this.editingSkillTree.set(null);
    this.skillTreeFormError.set('');
  }

  saveSkillTree(values: SkillTreeFormValue): void {
    const classroom = this.ownedClass();
    const mode = this.skillTreeFormMode();
    const tree = this.editingSkillTree();
    if (!classroom || !mode || this.savingSkillTree()) return;

    const request: MasterTreeRequest = {
      ...values,
      iconUrl: tree?.iconUrl ?? null,
    };
    const saveRequest = mode === 'create'
      ? this.myClassService.createMasterTree(classroom.id, request)
      : tree
        ? this.myClassService.updateMasterTree(tree.id, request)
        : null;

    if (!saveRequest) return;
    this.savingSkillTree.set(true);
    this.skillTreeFormError.set('');
    saveRequest
      .pipe(
        finalize(() => this.savingSkillTree.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: () => {
          this.skillTreeFormMode.set(null);
          this.editingSkillTree.set(null);
          this.loadSkillTrees(classroom.id);
        },
        error: (error: unknown) => {
          this.skillTreeFormError.set(this.api.getErrorMessage(error, `Unable to ${mode === 'create' ? 'create' : 'update'} this SkillTree.`));
        },
      });
  }

  closeDeleteDialog(): void {
    if (this.deletingTree()) return;
    this.deleteDialog?.nativeElement.close();
  }

  onDeleteDialogClose(): void {
    this.selectedTreeToDelete.set(null);
    this.deleteError.set('');
  }

  onDeleteDialogClick(event: MouseEvent): void {
    if (!this.deletingTree() && event.target === event.currentTarget) this.closeDeleteDialog();
  }

  confirmDeleteSkillTree(): void {
    const tree = this.selectedTreeToDelete();
    if (!tree || this.deletingTree()) return;

    this.deletingTree.set(true);
    this.deleteError.set('');
    this.myClassService.deleteMasterTree(tree.id)
      .pipe(
        finalize(() => this.deletingTree.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: () => {
          const classId = this.ownedClass()?.id;
          this.deleteDialog?.nativeElement.close();
          if (classId !== undefined) this.loadSkillTrees(classId);
        },
        error: (error: unknown) => {
          this.deleteError.set(this.api.getErrorMessage(error, 'Unable to delete this SkillTree.'));
        },
      });
  }

  createClass(): void {
    this.submitted.set(true);
    this.form.markAllAsTouched();
    this.formError.set('');
    if (this.form.invalid || this.saving()) return;

    const values = this.form.getRawValue();
    this.saving.set(true);
    this.myClassService.createClass({
      name: values.name.trim(),
      description: values.description.trim(),
      visibility: values.visibility,
    })
      .pipe(
        finalize(() => this.saving.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: (classroom) => {
          this.ownedClass.set(classroom);
          this.loadSkillTrees(classroom.id);
          this.closeCreateDialog();
        },
        error: (error: unknown) => {
          this.formError.set(this.api.getErrorMessage(error, 'Unable to create your class.'));
        },
      });
  }
}
