export interface Certification {
  id?: number;
  name: string;
  description: string;
  version: string;
  validityDays: number;
  issueDate: string;  // Use string for date inputs
  expiryDate: string; // Use string for date inputs
  ownerEmail: string;
  quizTimeLimitMinutes?: number;
  quizPassThreshold?: number;
  quizMaxAttempts?: number;
  quizCooldownMinutes?: number;
  requireQuizForRenewal?: boolean;
}
