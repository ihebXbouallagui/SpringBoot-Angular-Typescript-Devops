// src/app/features/courses/models/quiz.model.ts
export interface Quiz {
  id?: number;
  title: string;
  description: string;
  passingScore: number;
  timeLimit?: number;
  maxAttempts: number;
  isPublished: boolean;
  moduleId: number;
  moduleTitle?: string;
  questions?: Question[];
  totalQuestions?: number;
  totalPoints?: number;
  createdAt?: Date;
  updatedAt?: Date;
}

export interface Question {
  id?: number;
  text: string;
  type: 'SINGLE_CHOICE' | 'MULTIPLE_CHOICE' | 'TRUE_FALSE';
  points: number;
  explanation?: string;
  orderIndex: number;
  choices: Choice[];
}

export interface Choice {
  id?: number;
  text: string;
  isCorrect: boolean;
}
