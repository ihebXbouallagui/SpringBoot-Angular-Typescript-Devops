export interface PersonalNoteDto {
  id: number;
  portfolioCertificateId: number;
  content: string;
  createdAt: string;
  updatedAt: string;
}

export interface NoteCreateDto {
  content: string;
}

export interface CertificateRatingDto {
  id: number;
  portfolioCertificateId: number;
  ratingValue: number;
  reviewComment?: string;
  createdAt?: string;
}

export interface RatingUpdateDto {
  ratingValue: number;
  reviewComment?: string;
}

export enum TodoPriority {
  LOW = 'LOW',
  MEDIUM = 'MEDIUM',
  HIGH = 'HIGH'
}

export enum TodoStatus {
  PENDING = 'PENDING',
  DONE = 'DONE'
}

export interface TodoDto {
  id: number;
  title: string;
  description?: string;
  status: TodoStatus;
  priority: TodoPriority;
  dueDate?: string;
  createdAt: string;
}

export interface TodoCreateDto {
  title: string;
  description?: string;
  status?: TodoStatus;
  priority: TodoPriority;
  dueDate?: string;
}

export interface TodoUpdateDto {
  title: string;
  description?: string;
  status: TodoStatus;
  priority: TodoPriority;
  dueDate?: string;
}
