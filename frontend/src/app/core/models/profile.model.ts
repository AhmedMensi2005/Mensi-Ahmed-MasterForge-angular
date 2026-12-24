import { UserProfile } from './auth.model';

export interface ProfileStats {
  earnedSkills: number;
  badgesEarned: number;
  classesJoined: number;
}

export interface ProfileXp {
  totalXp: number;
  level: number;
  xpIntoLevel: number;
  xpForNextLevel: number;
  levelProgressPercentage: number;
}

export interface EarnedBadge {
  badgeId: number;
  name: string;
  description: string | null;
  masterSkillId: number;
  masterSkillTitle: string;
  earnedAt: string;
}

export interface ProfileOverview {
  user: UserProfile;
  stats: ProfileStats;
  xp: ProfileXp;
  badges: EarnedBadge[];
}

export interface UpdateProfileRequest {
  name: string;
  lastName: string;
  username: string;
}

export interface ChangePasswordRequest {
  currentPassword: string;
  newPassword: string;
}
