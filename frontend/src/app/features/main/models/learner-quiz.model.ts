export interface LearnerQuizOptionResponse {
  id: number;
  content: string;
  order: number;
}

export interface LearnerQuizQuestionResponse {
  id: number;
  content: string;
  order: number;
  options: LearnerQuizOptionResponse[];
}

export interface LearnerQuizResponse {
  id: number;
  title: string;
  description: string | null;
  questions: LearnerQuizQuestionResponse[];
}

export interface SubmittedQuestionAnswer {
  questionId: number;
  selectedOptionIds: number[];
}

export interface SubmitQuizAttemptRequest {
  answers: SubmittedQuestionAnswer[];
}

export interface QuizAttemptResultResponse {
  attemptId: number;
  scorePercentage: number;
  correctQuestions: number;
  totalQuestions: number;
  passed: boolean;
  newSkillAwarded: boolean;
  earnedSkillId: number | null;
  skillEarnedAt: string | null;
  newBadgeAwarded: boolean;
  awardedBadgeId: number | null;
  badgeEarnedAt: string | null;
}
