export type SkillDifficulty = 'BEGINNER' | 'INTERMEDIATE' | 'ADVANCED';

export interface SkillRequest {
  title: string;
  description: string;
  difficulty: SkillDifficulty;
  xpReward: number;
  position: number;
  finalMasterSkill: boolean;
}

export interface SkillResponse {
  id: number;
  masterTreeId: number;
  title: string;
  description: string | null;
  difficulty: SkillDifficulty;
  xpReward: number;
  position: number;
  finalMasterSkill: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface SkillPrerequisiteLink {
  prerequisiteSkillId: number;
  skillId: number;
}

export interface SkillRoadmapData {
  skills: SkillResponse[];
  links: SkillPrerequisiteLink[];
}
