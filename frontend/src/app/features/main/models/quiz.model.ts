export interface QuizOptionResponse {
  id: number;
  content: string;
  order: number;
  isCorrect: boolean;
}

export interface QuizQuestionResponse {
  id: number;
  content: string;
  order: number;
  options: QuizOptionResponse[];
}

export interface QuizResponse {
  id: number;
  skillId: number;
  title: string;
  description: string | null;
  questions: QuizQuestionResponse[];
  createdAt: string;
  updatedAt: string;
}

export interface QuizOptionRequest {
  content: string;
  order: number;
  isCorrect: boolean;
}

export interface QuizQuestionRequest {
  content: string;
  order: number;
  options: QuizOptionRequest[];
}

export interface CreateQuizRequest {
  title: string;
  description: string | null;
  questions: QuizQuestionRequest[];
}
