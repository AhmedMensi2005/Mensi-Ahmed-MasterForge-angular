import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = '/api';

  get<TResponse>(path: string): Observable<TResponse> {
    return this.http.get<TResponse>(this.url(path));
  }

  post<TResponse, TRequest>(path: string, body: TRequest): Observable<TResponse> {
    return this.http.post<TResponse>(this.url(path), body);
  }

  put<TResponse, TRequest>(path: string, body: TRequest): Observable<TResponse> {
    return this.http.put<TResponse>(this.url(path), body);
  }

  patch<TResponse, TRequest>(path: string, body: TRequest): Observable<TResponse> {
    return this.http.patch<TResponse>(this.url(path), body);
  }

  delete<TResponse = void>(path: string): Observable<TResponse> {
    return this.http.delete<TResponse>(this.url(path));
  }

  getErrorMessage(error: unknown, fallback: string): string {
    if (!(error instanceof HttpErrorResponse)) return fallback;
    if (error.status === 0) return 'Unable to reach the MasterForge API. Check that the backend is running.';

    const genericStatusTexts = new Set([
      'Bad Request',
      'Conflict',
      'Forbidden',
      'Internal Server Error',
      'Not Found',
      'Unauthorized',
    ]);
    const isUsefulMessage = (value: unknown): value is string =>
      typeof value === 'string' && value.trim().length > 0 && !genericStatusTexts.has(value.trim());

    const body = error.error as {
      detail?: unknown;
      message?: unknown;
      error?: unknown;
      title?: unknown;
    } | string | null;
    if (isUsefulMessage(body)) return body;
    if (body && typeof body === 'object') {
      for (const value of [body.detail, body.message, body.error, body.title]) {
        if (isUsefulMessage(value)) return value;
      }
    }
    return fallback;
  }

  private url(path: string): string {
    return `${this.baseUrl}/${path.replace(/^\/+/, '')}`;
  }
}
