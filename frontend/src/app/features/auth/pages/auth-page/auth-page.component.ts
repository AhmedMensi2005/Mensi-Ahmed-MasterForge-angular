import { Component, DestroyRef, OnInit, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { finalize } from 'rxjs';
import { ApiService } from '../../../../core/services/api.service';
import { AuthService } from '../../../../core/services/auth.service';

@Component({
  selector: 'app-auth-page',
  standalone: false,
  templateUrl: './auth-page.component.html',
  styleUrl: './auth-page.component.css',
})
export class AuthPageComponent implements OnInit {
  readonly mode = signal<'login' | 'register'>('login');
  readonly submitted = signal(false);
  readonly loading = signal(false);
  readonly requestError = signal('');
  private readonly formBuilder = inject(FormBuilder);
  private readonly route = inject(ActivatedRoute);
  private readonly destroyRef = inject(DestroyRef);
  private readonly authService = inject(AuthService);
  private readonly api = inject(ApiService);
  private readonly router = inject(Router);
  readonly form = this.formBuilder.nonNullable.group({
    name: ['', [Validators.maxLength(100)]],
    lastName: ['', [Validators.maxLength(100)]],
    username: ['', [Validators.minLength(3), Validators.maxLength(50), Validators.pattern(/^[A-Za-z0-9._-]+$/)]],
    email: ['', [Validators.required, Validators.email, Validators.maxLength(254)]],
    password: ['', [Validators.required, Validators.minLength(8), Validators.maxLength(72)]],
  });

  ngOnInit(): void {
    this.route.data.pipe(takeUntilDestroyed(this.destroyRef)).subscribe((data) => {
      this.setMode(data['mode'] === 'register' ? 'register' : 'login');
    });
  }

  setMode(mode: 'login' | 'register'): void {
    this.mode.set(mode);
    const registrationValidators = [Validators.required, Validators.pattern(/\S/), Validators.maxLength(100)];
    const usernameValidators = [
      Validators.required,
      Validators.minLength(3),
      Validators.maxLength(50),
      Validators.pattern(/^[A-Za-z0-9._-]+$/),
    ];

    for (const control of [this.form.controls.name, this.form.controls.lastName]) {
      control.setValidators(mode === 'register' ? registrationValidators : []);
      control.updateValueAndValidity();
    }
    this.form.controls.username.setValidators(mode === 'register' ? usernameValidators : []);
    this.form.controls.username.updateValueAndValidity();
    this.submitted.set(false);
    this.requestError.set('');
  }

  submit(): void {
    this.submitted.set(true);
    this.form.markAllAsTouched();
    this.requestError.set('');
    if (this.form.invalid || this.loading()) return;

    const values = this.form.getRawValue();
    const request = this.mode() === 'login'
      ? this.authService.login({ email: values.email.trim(), password: values.password })
      : this.authService.register({
          name: values.name.trim(),
          lastName: values.lastName.trim(),
          username: values.username.trim(),
          email: values.email.trim(),
          password: values.password,
        });

    this.loading.set(true);
    request
      .pipe(
        finalize(() => this.loading.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: () => void this.router.navigateByUrl('/main/master'),
        error: (error: unknown) => {
          this.requestError.set(this.api.getErrorMessage(
            error,
            this.mode() === 'login' ? 'Unable to sign in.' : 'Unable to create your account.',
          ));
        },
      });
  }
}
