import { Injectable } from '@angular/core';

const ACCESS_TOKEN_KEY = 'masterforge.accessToken';

@Injectable({ providedIn: 'root' })
export class AuthTokenStorageService {
  getAccessToken(): string | null {
    return sessionStorage.getItem(ACCESS_TOKEN_KEY);
  }

  saveAccessToken(token: string): void {
    sessionStorage.setItem(ACCESS_TOKEN_KEY, token);
  }

  clearAccessToken(): void {
    sessionStorage.removeItem(ACCESS_TOKEN_KEY);
  }
}
