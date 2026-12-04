import { ClassVisibility } from './learning-class.model';

export interface MasterTreeResponse {
  id: number;
  classId: number;
  title: string;
  description: string | null;
  iconUrl: string | null;
  visibility: ClassVisibility;
  createdAt: string;
  updatedAt: string;
}

export interface MasterTreeRequest {
  title: string;
  description: string;
  iconUrl: string | null;
  visibility: ClassVisibility;
}

export interface PageResponse<T> {
  content: T[];
  number: number;
  totalPages: number;
  totalElements: number;
  first: boolean;
  last: boolean;
  empty: boolean;
}
