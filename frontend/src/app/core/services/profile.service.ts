import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { ApiService } from './api.service';
import { UserProfile } from '../models/auth.model';
import {
  ChangePasswordRequest,
  ProfileOverview,
  UpdateProfileRequest,
} from '../models/profile.model';

@Injectable({ providedIn: 'root' })
export class ProfileService {
  private readonly api = inject(ApiService);

  getOverview(): Observable<ProfileOverview> {
    return this.api.get<ProfileOverview>('/profile/me');
  }

  updateProfile(request: UpdateProfileRequest): Observable<UserProfile> {
    return this.api.patch<UserProfile, UpdateProfileRequest>('/profile/me', request);
  }

  changePassword(request: ChangePasswordRequest): Observable<void> {
    return this.api.patch<void, ChangePasswordRequest>('/profile/me/password', request);
  }
}
