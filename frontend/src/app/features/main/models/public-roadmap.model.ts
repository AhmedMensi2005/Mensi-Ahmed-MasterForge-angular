import { ClassVisibility } from './learning-class.model';

export type RoadmapCompletionStatus = 'NOT_STARTED' | 'IN_PROGRESS' | 'COMPLETED';

export interface PublicRoadmapResponse {
  id: number;
  classId: number;
  title: string;
  description: string | null;
  iconUrl: string | null;
  visibility: ClassVisibility;
  skillCount: number;
  earnedSkillCount: number;
  progressPercentage: number;
  progressStatus: RoadmapCompletionStatus;
}

export type PublicRoadmapSort =
  | 'progress,desc'
  | 'progress,asc'
  | 'title,asc'
  | 'title,desc'
  | 'createdAt,asc'
  | 'createdAt,desc';

export interface PublicRoadmapQuery {
  search?: string;
  minSkills?: number;
  maxSkills?: number;
  status?: RoadmapCompletionStatus;
  sort?: PublicRoadmapSort;
}
