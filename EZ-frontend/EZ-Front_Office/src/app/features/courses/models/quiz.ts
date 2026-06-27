// src/app/features/courses/models/quiz.model.ts
export interface Quiz {
  id: number;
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
}

export interface Question {
  id: number;
  text: string;
  type: 'SINGLE_CHOICE' | 'MULTIPLE_CHOICE' | 'TRUE_FALSE';
  points: number;
  explanation?: string;
  orderIndex: number;
  choices: Choice[];
}

export interface Choice {
  id: number;
  text: string;
  // isCorrect n'est PAS inclus ici pour le front office
  // (les clients ne doivent pas voir la bonne réponse)
}

export interface QuizSubmission {
  quizId: number;
  userId: number;  // À remplacer par l'ID de l'utilisateur connecté
  answers: { [key: number]: number }; // questionId: choiceId
}

export interface QuizResult {
  attemptId: number;
  score: number;
  passed: boolean;
  attemptNumber: number;
  maxAttempts: number;
  totalPoints: number;
  earnedPoints: number;
  questionResults: { [key: number]: boolean }; // questionId -> correct?
  userAnswers: { [key: number]: number }; // questionId -> choiceId
  correctAnswers?: { [key: number]: number }; // questionId -> correctChoiceId
  message: string;
}
