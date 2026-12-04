import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, ElementRef, OnInit, ViewChild, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
import { ApiService } from '../../../../services/api.service';
import { AuthService } from '../../../../services/auth.service';
import { ClassVisibility, LearningClassResponse } from '../../models/learning-class.models';
import { MyClassService } from '../../services/my-class.service';

@Component({
  selector: 'app-my-class-page',
  standalone: false,
  templateUrl: './my-class-page.component.html',
  styleUrl: './my-class-page.component.css',
})
export class MyClassPageComponent implements OnInit {
  @ViewChild('createDialog') private createDialog?: ElementRef<HTMLDialogElement>;

  private readonly formBuilder = inject(FormBuilder);
  private readonly destroyRef = inject(DestroyRef);
  private readonly api = inject(ApiService);
  private readonly myClassService = inject(MyClassService);
  readonly auth = inject(AuthService);

  readonly loading = signal(false);
  readonly saving = signal(false);
  readonly submitted = signal(false);
  readonly ownedClass = signal<LearningClassResponse | null>(null);
  readonly loadError = signal('');
  readonly formError = signal('');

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
        next: (classroom) => this.ownedClass.set(classroom),
        error: (error: unknown) => {
          if (error instanceof HttpErrorResponse && error.status === 404) {
            this.ownedClass.set(null);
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
          this.closeCreateDialog();
        },
        error: (error: unknown) => {
          this.formError.set(this.api.getErrorMessage(error, 'Unable to create your class.'));
        },
      });
  }
}
