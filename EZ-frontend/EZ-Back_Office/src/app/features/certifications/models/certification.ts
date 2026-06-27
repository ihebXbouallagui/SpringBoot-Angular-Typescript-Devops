export interface Certification {
  id?: number;
  name: string;
  description?: string;
  version?: string;
  validityDays?: number;
  issueDate?: Date | string;
  expiryDate?: Date | string;
  ownerEmail?: string;
  quizTimeLimitMinutes?: number;
  quizPassThreshold?: number;
  quizMaxAttempts?: number;
  quizCooldownMinutes?: number;
  requireQuizForRenewal?: boolean;
  price?: number;
  isPremium?: boolean;
}
