import { computed, signal } from '@angular/core';
import { TestBed } from '@angular/core/testing';
import { of } from 'rxjs';
import { beforeEach, describe, expect, it, vi } from 'vitest';
import { UserProfile } from '../../../../core/models/auth.model';
import { ProfileOverview } from '../../../../core/models/profile.model';
import { ApiService } from '../../../../core/services/api.service';
import { AuthService } from '../../../../core/services/auth.service';
import { ProfileService } from '../../../../core/services/profile.service';
import { ProfilePageComponent } from './profile-page.component';

describe('ProfilePageComponent', () => {
  const user: UserProfile = {
    id: 7,
    name: 'Alex',
    lastName: 'Morgan',
    username: 'alexmorgan',
    email: 'alex@example.com',
    createdAt: '2026-01-01T00:00:00Z',
  };
  const overview: ProfileOverview = {
    user,
    stats: { earnedSkills: 2, badgesEarned: 1, classesJoined: 2 },
    xp: { totalXp: 250, level: 3, xpIntoLevel: 50, xpForNextLevel: 100, levelProgressPercentage: 50 },
    badges: [{
      badgeId: 4,
      name: 'Spring Boot Master',
      description: 'Completed the Java roadmap.',
      masterSkillId: 11,
      masterSkillTitle: 'Spring Boot Master',
      earnedAt: '2026-02-03T00:00:00Z',
    }],
  };

  let component: ProfilePageComponent;
  let currentUser: ReturnType<typeof signal<UserProfile | null>>;
  let profileService: {
    getOverview: ReturnType<typeof vi.fn>;
    updateProfile: ReturnType<typeof vi.fn>;
    changePassword: ReturnType<typeof vi.fn>;
  };

  beforeEach(() => {
    currentUser = signal<UserProfile | null>(user);
    profileService = {
      getOverview: vi.fn(() => of(overview)),
      updateProfile: vi.fn(() => of({ ...user, name: 'Alexander', username: 'alex.new' })),
      changePassword: vi.fn(() => of(void 0)),
    };
    const auth = {
      currentUser,
      isAuthenticated: () => true,
      displayName: computed(() => {
        const value = currentUser();
        return value ? `${value.name} ${value.lastName}` : '';
      }),
      initials: computed(() => 'AM'),
    };
    TestBed.configureTestingModule({
      providers: [
        { provide: AuthService, useValue: auth },
        { provide: ProfileService, useValue: profileService },
        {
          provide: ApiService,
          useValue: { getErrorMessage: (_error: unknown, fallback: string) => fallback },
        },
      ],
    });
    component = TestBed.runInInjectionContext(() => new ProfilePageComponent());
  });

  it('loads the profile overview and exposes live KPIs and badges', () => {
    component.ngOnInit();

    expect(profileService.getOverview).toHaveBeenCalledTimes(1);
    expect(component.overview()).toEqual(overview);
    expect(component.kpis().map((kpi) => kpi.value)).toEqual(['250', '2', '1', '2']);
    expect(component.profileForm.getRawValue()).toEqual({
      name: 'Alex',
      lastName: 'Morgan',
      username: 'alexmorgan',
    });
    expect(component.loading()).toBe(false);
  });

  it('saves updated profile details and refreshes the current user', () => {
    component.ngOnInit();
    component.profileForm.setValue({
      name: ' Alexander ',
      lastName: ' Morgan ',
      username: 'alex.new',
    });

    component.saveProfile();

    expect(profileService.updateProfile).toHaveBeenCalledWith({
      name: 'Alexander',
      lastName: 'Morgan',
      username: 'alex.new',
    });
    expect(currentUser()?.name).toBe('Alexander');
    expect(component.overview()?.user.username).toBe('alex.new');
    expect(component.detailsSuccess()).toBe('Profile details saved.');
  });

  it('does not submit a password change when the confirmation does not match', () => {
    component.passwordForm.setValue({
      currentPassword: 'current-pass',
      newPassword: 'new-password',
      confirmPassword: 'different-password',
    });

    component.changePassword();

    expect(component.passwordForm.hasError('passwordMismatch')).toBe(true);
    expect(profileService.changePassword).not.toHaveBeenCalled();
  });

  it('changes the password when both entries match and resets the form', () => {
    component.passwordForm.setValue({
      currentPassword: 'current-pass',
      newPassword: 'new-password',
      confirmPassword: 'new-password',
    });

    component.changePassword();

    expect(profileService.changePassword).toHaveBeenCalledWith({
      currentPassword: 'current-pass',
      newPassword: 'new-password',
    });
    expect(component.passwordForm.getRawValue()).toEqual({
      currentPassword: '',
      newPassword: '',
      confirmPassword: '',
    });
    expect(component.passwordSuccess()).toBe('Password updated.');
  });
});
