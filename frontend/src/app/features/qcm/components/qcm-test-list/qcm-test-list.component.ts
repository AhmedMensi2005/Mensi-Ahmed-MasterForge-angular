import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, ElementRef, EventEmitter, Input, OnChanges, Output, ViewChild, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { finalize } from 'rxjs';
import { ApiService } from '../../../../core/services/api.service';
import { TestService } from '../../../../core/services/test.service';
import { QuizResponse } from '../../../main/models/quiz.model';

@Component({
  selector: 'app-qcm-test-list',
  standalone: false,
  templateUrl: './qcm-test-list.component.html',
  styleUrl: './qcm-test-list.component.css',
})
export class QcmTestListComponent implements OnChanges {
  @ViewChild('deleteDialog') private deleteDialog?: ElementRef<HTMLDialogElement>;
  @Input({ required: true }) skillId!: number;
  @Output() createRequested = new EventEmitter<void>();
  @Output() editRequested = new EventEmitter<number>();
  @Output() deleted = new EventEmitter<string>();


  private readonly destroyRef = inject(DestroyRef);
  private readonly api = inject(ApiService);
  private readonly testService = inject(TestService);
  private requestVersion = 0;

  readonly tests = signal<QuizResponse[]>([]);
  readonly loading = signal(false);
  readonly error = signal('');
  readonly deleteTarget = signal<QuizResponse | null>(null);
  readonly deleting = signal(false);
  readonly deleteError = signal('');

  ngOnChanges(): void {
    this.loadTests();
  }

  loadTests(): void {
    const skillId = this.skillId;
    const requestVersion = ++this.requestVersion;
    this.tests.set([]);
    this.error.set('');
    this.loading.set(true);

    this.testService.getBySkill(skillId)
      .pipe(
        finalize(() => {
          if (requestVersion === this.requestVersion) this.loading.set(false);
        }),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: (tests) => {
          if (requestVersion === this.requestVersion && skillId === this.skillId) this.tests.set(tests);
        },
        error: (error: unknown) => {
          if (requestVersion !== this.requestVersion || skillId !== this.skillId) return;
          const fallback = error instanceof HttpErrorResponse && error.status === 404
            ? 'This skill could not be found.'
            : 'Unable to load the QCM tests for this skill.';
          this.error.set(this.api.getErrorMessage(error, fallback));
        },
      });
  }

  openDelete(test: QuizResponse): void {
    if (this.deleting()) return;
    this.deleteTarget.set(test);
    this.deleteError.set('');
    this.deleteDialog?.nativeElement.showModal();
  }

  closeDelete(): void {
    if (!this.deleting()) this.deleteDialog?.nativeElement.close();
  }

  onDeleteDialogClick(event: MouseEvent): void {
    if (!this.deleting() && event.target === event.currentTarget) this.closeDelete();
  }

  onDeleteDialogCancel(event: Event): void {
    if (this.deleting()) event.preventDefault();
  }

  onDeleteDialogClose(): void {
    this.deleteTarget.set(null);
    this.deleteError.set('');
  }

  confirmDelete(): void {
    const test = this.deleteTarget();
    if (!test || this.deleting()) return;

    this.deleting.set(true);
    this.deleteError.set('');
    this.testService.delete(test.id)
      .pipe(
        finalize(() => this.deleting.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: () => {
          this.deleteDialog?.nativeElement.close();
          this.loadTests();
          this.deleted.emit(test.title);
        },
        error: (error: unknown) => {
          this.deleteError.set(this.api.getErrorMessage(error, 'Unable to delete this QCM test. Try again.'));
        },
      });
  }
}
