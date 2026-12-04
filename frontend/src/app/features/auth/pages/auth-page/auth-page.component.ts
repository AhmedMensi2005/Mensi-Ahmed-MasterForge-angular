import { Component, DestroyRef, OnInit, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormBuilder, Validators } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';

@Component({
  selector: 'app-auth-page',
  standalone: false,
  templateUrl: './auth-page.component.html',
  styleUrl: './auth-page.component.css',
})
export class AuthPageComponent implements OnInit {
  readonly mode = signal<'login' | 'register'>('login');
  readonly submitted = signal(false);
  private readonly formBuilder = inject(FormBuilder);
  private readonly route = inject(ActivatedRoute);
  private readonly destroyRef = inject(DestroyRef);
  readonly form = this.formBuilder.group({
    name: [''],
    email: ['', [Validators.required, Validators.email]],
    password: ['', [Validators.required, Validators.minLength(8)]],
  });

  ngOnInit(): void {
    this.route.data.pipe(takeUntilDestroyed(this.destroyRef)).subscribe((data) => {
      this.setMode(data['mode'] === 'register' ? 'register' : 'login');
    });
  }

  setMode(mode: 'login' | 'register'): void {
    this.mode.set(mode);
    const name = this.form.controls.name;
    if (mode === 'register') name.setValidators([Validators.required, Validators.minLength(2)]);
    else name.clearValidators();
    name.updateValueAndValidity();
    this.submitted.set(false);
  }

  submit(): void {
    this.submitted.set(true);
    this.form.markAllAsTouched();
  }
}
