// src/app/features/suggestions/models/suggestion.model.ts
export interface Suggestion {
  id?: number;
  title: string;
  description: string;
  level: 'Beginner' | 'Intermediate' | 'Advanced' | '';
  price: number | null;
  reasons: string;
  prerequisites: string;
  clientName: string;
  clientEmail: string;
  clientPhone: string;
  status?: string;
  adminComment?: string;
  suggestedAt?: Date;
  processedAt?: Date;
}
