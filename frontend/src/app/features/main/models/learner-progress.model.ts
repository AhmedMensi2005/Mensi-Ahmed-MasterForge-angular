export type SkillProgressStatus = 'EARNED' | 'AVAILABLE' | 'LOCKED';

export interface MasterTreeProgressResponse {
  masterTreeId: number;
  totalSkills: number;
  earnedSkillCount: number;
  progressPercentage: number;
  earnedSkillIds: number[];
  availableSkillIds: number[];
  lockedSkillIds: number[];
  finalMasterSkillId: number | null;
  finalMasterSkillStatus: SkillProgressStatus | null;
  skills: SkillProgressItemResponse[];
}

export interface SkillProgressItemResponse {
  skillId: number;
  title: string;
  description: string | null;
  position: number;
  finalMasterSkill: boolean;
  status: SkillProgressStatus;
  prerequisiteSkillIds: number[];
  dependentSkillIds: number[];
}
