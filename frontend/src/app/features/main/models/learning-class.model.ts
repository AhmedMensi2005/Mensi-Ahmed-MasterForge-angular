export type ClassVisibility = 'PUBLIC' | 'PRIVATE';

export interface LearningClassResponse {
  id: number;
  name: string;
  description: string | null;
  visibility: ClassVisibility;
  ownerId: number;
  createdAt: string;
  updatedAt: string;
  joinCode?: string | null;
}

export interface CreateLearningClassRequest {
  name: string;
  description: string;
  visibility: ClassVisibility;
}

export interface JoinLearningClassRequest {
  joinCode: string;
}
