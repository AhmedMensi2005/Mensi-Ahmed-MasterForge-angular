import { HttpErrorResponse } from '@angular/common/http';
import { Component, DestroyRef, ElementRef, OnInit, ViewChild, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, Validators } from '@angular/forms';
import { Observable, catchError, finalize, forkJoin, map, of, switchMap } from 'rxjs';
import { ApiService } from '../../../../core/services/api.service';
import { MyClassService } from '../../../../core/services/my-class.service';
import { LearningClassResponse } from '../../models/learning-class.model';
import { MasterTreeProgressResponse } from '../../models/learner-progress.model';
import { MasterTreeResponse } from '../../models/master-tree.model';

interface SkillTreeCardProgress {
  tree: MasterTreeResponse;
  progress: MasterTreeProgressResponse | null;
}

interface JoinedClassCard {
  classroom: LearningClassResponse;
  skillTrees: SkillTreeCardProgress[] | null;
}

@Component({
  selector: 'app-joined-classes-page',
  standalone: false,
  templateUrl: './joined-classes-page.component.html',
  styleUrl: './joined-classes-page.component.css',
})
export class JoinedClassesPageComponent implements OnInit {
  @ViewChild('joinDialog') private joinDialog?: ElementRef<HTMLDialogElement>;

  private readonly formBuilder = inject(FormBuilder);
  private readonly destroyRef = inject(DestroyRef);
  private readonly classesService = inject(MyClassService);
  private readonly api = inject(ApiService);

  readonly classes = signal<JoinedClassCard[]>([]);
  readonly loadingClasses = signal(false);
  readonly classesError = signal('');
  readonly joining = signal(false);
  readonly joinError = signal('');
  readonly joinSuccess = signal('');
  readonly submitted = signal(false);

  readonly joinForm = this.formBuilder.nonNullable.group({
    joinCode: ['', [Validators.required, Validators.maxLength(32)]],
  });

  ngOnInit(): void {
    this.loadJoinedClasses();
  }

  loadJoinedClasses(): void {
    this.loadingClasses.set(true);
    this.classesError.set('');
    this.classesService.listJoinedClasses()
      .pipe(
        switchMap((classes) => classes.length > 0
          ? forkJoin(classes.map((classroom) => this.loadClassCard(classroom)))
          : of([] as JoinedClassCard[])),
        finalize(() => this.loadingClasses.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: (classes) => this.classes.set(classes),
        error: (error: unknown) => this.classesError.set(
          this.api.getErrorMessage(error, 'Unable to load your joined classes.'),
        ),
      });
  }

  private loadClassCard(classroom: LearningClassResponse): Observable<JoinedClassCard> {
    return this.classesService.listClassMasterTrees(classroom.id).pipe(
      switchMap((trees) => trees.length === 0
        ? of({ classroom, skillTrees: [] })
        : forkJoin(trees.map((tree) => this.classesService.getMasterTreeProgress(tree.id).pipe(
          map((progress) => ({ tree, progress })),
          catchError(() => of({ tree, progress: null })),
        ))).pipe(map((skillTrees) => ({ classroom, skillTrees })))),
      catchError(() => of({ classroom, skillTrees: null })),
    );
  }

  openJoinDialog(): void {
    this.joinError.set('');
    this.joinSuccess.set('');
    this.submitted.set(false);
    this.joinDialog?.nativeElement.showModal();
  }

  closeJoinDialog(): void {
    if (!this.joining()) this.joinDialog?.nativeElement.close();
  }

  onJoinDialogClick(event: MouseEvent): void {
    if (event.target === event.currentTarget) this.closeJoinDialog();
  }

  onJoinDialogCancel(event: Event): void {
    if (this.joining()) event.preventDefault();
  }

  onJoinDialogClose(): void {
    this.joinForm.reset({ joinCode: '' });
    this.joinError.set('');
    this.submitted.set(false);
  }

  joinClass(): void {
    this.submitted.set(true);
    this.joinForm.markAllAsTouched();
    this.joinError.set('');
    if (this.joinForm.invalid || this.joining()) return;

    const joinCode = this.joinForm.controls.joinCode.value.trim().toUpperCase();
    this.joinForm.controls.joinCode.setValue(joinCode);
    if (!joinCode) {
      this.joinForm.controls.joinCode.setErrors({ required: true });
      return;
    }

    this.joining.set(true);
    this.classesService.joinClass({ joinCode })
      .pipe(
        finalize(() => this.joining.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: (classroom) => {
          this.joinSuccess.set(`You joined ${classroom.name}.`);
          this.joinDialog?.nativeElement.close();
          this.loadJoinedClasses();
        },
        error: (error: unknown) => this.joinError.set(this.getJoinError(error)),
      });
  }

  private getJoinError(error: unknown): string {
    if (error instanceof HttpErrorResponse) {
      if (error.status === 400) return this.api.getErrorMessage(error, 'That join code is not valid. Check the code and try again.');
      if (error.status === 404) return this.api.getErrorMessage(error, 'No class was found for that join code.');
      if (error.status === 409) return this.api.getErrorMessage(error, 'You already joined this class or you own it.');
    }
    return this.api.getErrorMessage(error, 'Unable to join this class. Try again.');
  }
}
