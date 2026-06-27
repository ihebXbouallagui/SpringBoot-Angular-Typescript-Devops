// src/app/features/courses/models/courses.model.ts
export interface Lesson {
  id: number;
  title: string;
  content: string;
  pdfUrl: string;
  orderIndex: number;
  moduleId: number;
}

export interface TrainingModule {
  id: number;
  title: string;
  content: string;
  orderIndex: number;
  lessons: Lesson[];
}

export interface Formation {
  id: number;
  title: string;
  description: string;
  level: string;
  price: number;
  active: boolean;
  createdAt?: Date;
  modules: TrainingModule[];
  
  // Informations additionnelles
  duration?: string;
  prerequisites?: string;
  objectives?: string[];
  certificate?: boolean;
  project?: boolean;
}
