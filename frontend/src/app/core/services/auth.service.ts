import { HttpErrorResponse } from '@angular/common/http';
import { computed, inject, Injectable, signal } from '@angular/core';
import { catchError, Observable, tap, throwError } from 'rxjs';
import { ApiService } from './api.service';
import { AuthTokenStorageService } from './auth-token-storage.service';
import { AuthResponse, LoginRequest, RegisterRequest, UserProfile } from '../models/auth.model';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly api = inject(ApiService);
  private readonly tokenStorage = inject(AuthTokenStorageService);
  private readonly accessToken = signal(this.tokenStorage.getAccessToken());

  readonly currentUser = signal<UserProfile | null>(null);
  readonly isAuthenticated = computed(() => this.accessToken() !== null);
  readonly displayName = computed(() => {
    const user = this.currentUser();
    return user ? `${user.name} ${user.lastName}` : '';
  });
  readonly initials = computed(() => {
    const user = this.currentUser();
    return user ? `${user.name.charAt(0)}${user.lastName.charAt(0)}`.toUpperCase() : '';
  });

  login(request: LoginRequest): Observable<AuthResponse> {
    return this.api.post<AuthResponse, LoginRequest>('/auth/login', request)
      .pipe(tap((response) => this.acceptAuthResponse(response)));
  }

  register(request: RegisterRequest): Observable<AuthResponse> {
    return this.api.post<AuthResponse, RegisterRequest>('/auth/register', request)
      .pipe(tap((response) => this.acceptAuthResponse(response)));
  }

  getCurrentUser(): Observable<UserProfile> {
    return this.api.get<UserProfile>('/auth/me').pipe(
      tap((user) => this.currentUser.set(user)),
      catchError((error: unknown) => {
        if (error instanceof HttpErrorResponse && [401, 404].includes(error.status)) {
          this.logout();
        }
        return throwError(() => error);
      }),
    );
  }

  restoreSession(): void {
    if (!this.accessToken()) return;
    this.getCurrentUser().subscribe({ error: () => undefined });
  }

  logout(): void {
    this.tokenStorage.clearAccessToken();
    this.accessToken.set(null);
    this.currentUser.set(null);
  }

  private acceptAuthResponse(response: AuthResponse): void {
    this.tokenStorage.saveAccessToken(response.accessToken);
    this.accessToken.set(response.accessToken);
    this.currentUser.set(response.user);
  }
}
