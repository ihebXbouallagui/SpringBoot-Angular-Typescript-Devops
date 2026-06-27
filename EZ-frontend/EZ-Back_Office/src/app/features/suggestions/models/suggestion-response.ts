// src/app/features/suggestions/models/suggestion-response.model.ts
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
  status: 'PENDING' | 'APPROVED' | 'REJECTED' | 'IN_PROGRESS' | 'IMPLEMENTED';
  adminComment?: string;
  suggestedAt: Date;
  processedAt?: Date;
  createdFormation?: {
    id: number;
    title: string;
  };
}

export interface ProcessSuggestionData {
  status: string;
  adminComment: string;
  createdFormationId?: number | null;
}
