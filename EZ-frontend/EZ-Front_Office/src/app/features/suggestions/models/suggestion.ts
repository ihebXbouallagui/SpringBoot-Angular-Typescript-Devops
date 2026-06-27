// src/app/features/suggestions/models/suggestion.ts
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
}

export interface SuggestionResponse {
  id: number;
  title: string;
  description: string;
  level: string;
  price: number;
  reasons: string;
  prerequisites: string;
  clientName: string;
  clientEmail: string;
  clientPhone: string;
  status: string;
  adminComment?: string;
  suggestedAt: Date;
  processedAt?: Date;
  createdFormation?: {
    id: number;
    title: string;
  };
}
