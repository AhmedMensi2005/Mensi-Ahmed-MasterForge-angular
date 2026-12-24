import { Component, DestroyRef, OnInit, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { AbstractControl, FormBuilder, ValidationErrors, ValidatorFn, Validators } from '@angular/forms';
import { finalize } from 'rxjs';
import { UserProfile } from '../../../../core/models/auth.model';
import { EarnedBadge, ProfileOverview } from '../../../../core/models/profile.model';
import { ApiService } from '../../../../core/services/api.service';
import { AuthService } from '../../../../core/services/auth.service';
import { ProfileService } from '../../../../core/services/profile.service';

interface ProfileKpi {
  label: string;
  value: string;
  detail: string;
}

export const passwordsMatchValidator: ValidatorFn = (control: AbstractControl): ValidationErrors | null => {
  const newPassword = control.get('newPassword')?.value;
  const confirmPassword = control.get('confirmPassword')?.value;
  return newPassword === confirmPassword ? null : { passwordMismatch: true };
};

@Component({
  selector: 'app-profile-page',
  standalone: false,
  templateUrl: './profile-page.component.html',
  styleUrl: './profile-page.component.css',
})
export class ProfilePageComponent implements OnInit {
  readonly auth = inject(AuthService);
  private readonly profileService = inject(ProfileService);
  private readonly api = inject(ApiService);
  private readonly formBuilder = inject(FormBuilder);
  private readonly destroyRef = inject(DestroyRef);

  readonly overview = signal<ProfileOverview | null>(null);
  readonly loading = signal(false);
  readonly loadError = signal('');

  readonly detailsSaving = signal(false);
  readonly detailsError = signal('');
  readonly detailsSuccess = signal('');
  readonly passwordSaving = signal(false);
  readonly passwordError = signal('');
  readonly passwordSuccess = signal('');

  readonly kpis = computed<ProfileKpi[]>(() => {
    const data = this.overview();
    return [
      {
        label: 'TOTAL XP',
        value: data ? data.xp.totalXp.toLocaleString('en-US') : '—',
        detail: data ? `Level ${data.xp.level} learner` : 'Earn XP from completed skills',
      },
      {
        label: 'SKILLS EARNED',
        value: data ? String(data.stats.earnedSkills) : '—',
        detail: 'Validated by passing QCMs',
      },
      {
        label: 'BADGES EARNED',
        value: data ? String(data.stats.badgesEarned) : '—',
        detail: 'MasterSkill milestones unlocked',
      },
      {
        label: 'CLASSES JOINED',
        value: data ? String(data.stats.classesJoined) : '—',
        detail: 'Learning communities',
      },
    ];
  });

  readonly profileForm = this.formBuilder.nonNullable.group({
    name: ['', [Validators.required, Validators.pattern(/\S/), Validators.maxLength(100)]],
    lastName: ['', [Validators.required, Validators.pattern(/\S/), Validators.maxLength(100)]],
    username: ['', [
      Validators.required,
      Validators.minLength(3),
      Validators.maxLength(50),
      Validators.pattern(/^[A-Za-z0-9._-]+$/),
    ]],
  });

  readonly passwordForm = this.formBuilder.nonNullable.group({
    currentPassword: ['', [Validators.required]],
    newPassword: ['', [Validators.required, Validators.minLength(8), Validators.maxLength(72)]],
    confirmPassword: ['', [Validators.required]],
  }, { validators: passwordsMatchValidator });

  ngOnInit(): void {
    this.patchProfileForm(this.auth.currentUser());
    if (this.auth.isAuthenticated()) {
      this.loadProfile();
    }
  }

  loadProfile(): void {
    if (!this.auth.isAuthenticated()) return;
    this.loading.set(true);
    this.loadError.set('');
    this.profileService.getOverview().pipe(
      finalize(() => this.loading.set(false)),
      takeUntilDestroyed(this.destroyRef),
    ).subscribe({
      next: (overview) => {
        this.overview.set(overview);
        this.auth.currentUser.set(overview.user);
        this.patchProfileForm(overview.user);
      },
      error: (error: unknown) => this.loadError.set(
        this.api.getErrorMessage(error, 'Unable to load your profile overview.'),
      ),
    });
  }

  saveProfile(): void {
    this.profileForm.markAllAsTouched();
    this.detailsError.set('');
    this.detailsSuccess.set('');
    if (this.profileForm.invalid || this.detailsSaving()) return;

    const values = this.profileForm.getRawValue();
    this.detailsSaving.set(true);
    this.profileService.updateProfile({
      name: values.name.trim(),
      lastName: values.lastName.trim(),
      username: values.username.trim(),
    }).pipe(
      finalize(() => this.detailsSaving.set(false)),
      takeUntilDestroyed(this.destroyRef),
    ).subscribe({
      next: (user) => {
        this.auth.currentUser.set(user);
        this.overview.update((data) => data ? { ...data, user } : data);
        this.patchProfileForm(user);
        this.detailsSuccess.set('Profile details saved.');
      },
      error: (error: unknown) => this.detailsError.set(
        this.api.getErrorMessage(error, 'Unable to save your profile details.'),
      ),
    });
  }

  resetProfileDetails(): void {
    this.patchProfileForm(this.auth.currentUser());
    this.detailsError.set('');
    this.detailsSuccess.set('');
  }

  changePassword(): void {
    this.passwordForm.markAllAsTouched();
    this.passwordError.set('');
    this.passwordSuccess.set('');
    if (this.passwordForm.invalid || this.passwordSaving()) return;

    const values = this.passwordForm.getRawValue();
    this.passwordSaving.set(true);
    this.profileService.changePassword({
      currentPassword: values.currentPassword,
      newPassword: values.newPassword,
    }).pipe(
      finalize(() => this.passwordSaving.set(false)),
      takeUntilDestroyed(this.destroyRef),
    ).subscribe({
      next: () => {
        this.passwordForm.reset({ currentPassword: '', newPassword: '', confirmPassword: '' });
        this.passwordSuccess.set('Password updated.');
      },
      error: (error: unknown) => this.passwordError.set(
        this.api.getErrorMessage(error, 'Unable to update your password.'),
      ),
    });
  }

  resetPasswordForm(): void {
    this.passwordForm.reset({ currentPassword: '', newPassword: '', confirmPassword: '' });
    this.passwordError.set('');
    this.passwordSuccess.set('');
  }

  trackBadge(_index: number, badge: EarnedBadge): number {
    return badge.badgeId;
  }

  private patchProfileForm(user: UserProfile | null): void {
    this.profileForm.reset({
      name: user?.name ?? '',
      lastName: user?.lastName ?? '',
      username: user?.username ?? '',
    });
  }
}
