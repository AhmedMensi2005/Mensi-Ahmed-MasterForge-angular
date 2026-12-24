import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { afterEach, beforeEach, describe, expect, it } from 'vitest';
import { ProfileOverview } from '../models/profile.model';
import { ProfileService } from './profile.service';

describe('ProfileService', () => {
  let service: ProfileService;
  let http: HttpTestingController;

  const overview: ProfileOverview = {
    user: {
      id: 7,
      name: 'Alex',
      lastName: 'Morgan',
      username: 'alexmorgan',
      email: 'alex@example.com',
      createdAt: '2026-01-01T00:00:00Z',
    },
    stats: { earnedSkills: 2, badgesEarned: 1, classesJoined: 2 },
    xp: { totalXp: 250, level: 3, xpIntoLevel: 50, xpForNextLevel: 100, levelProgressPercentage: 50 },
    badges: [],
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(ProfileService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('loads the profile overview including KPIs, XP and badges', () => {
    let actual: ProfileOverview | undefined;
    service.getOverview().subscribe((value) => actual = value);

    const request = http.expectOne('/api/profile/me');
    expect(request.request.method).toBe('GET');
    request.flush(overview);

    expect(actual).toEqual(overview);
  });

  it('updates profile details with PATCH', () => {
    let actualName = '';
    service.updateProfile({ name: 'Alex', lastName: 'Morgan', username: 'alex.new' }).subscribe((user) => {
      actualName = user.username;
    });

    const request = http.expectOne('/api/profile/me');
    expect(request.request.method).toBe('PATCH');
    expect(request.request.body).toEqual({ name: 'Alex', lastName: 'Morgan', username: 'alex.new' });
    request.flush({ ...overview.user, username: 'alex.new' });

    expect(actualName).toBe('alex.new');
  });

  it('changes the password with PATCH and completes on 204', () => {
    let completed = false;
    service.changePassword({ currentPassword: 'current-pass', newPassword: 'new-password' }).subscribe(() => {
      completed = true;
    });

    const request = http.expectOne('/api/profile/me/password');
    expect(request.request.method).toBe('PATCH');
    expect(request.request.body).toEqual({ currentPassword: 'current-pass', newPassword: 'new-password' });
    request.flush(null, { status: 204, statusText: 'No Content' });

    expect(completed).toBe(true);
  });
});
