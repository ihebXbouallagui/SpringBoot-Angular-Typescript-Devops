export interface Formation {
  id?: number;
  title: string;
  description: string;
  level: string;
  price: number;
  active: boolean;
  createdAt?: Date;
  updatedAt?: Date;
  modules?: TrainingModule[];
}

export interface TrainingModule {
  id?: number;
  title: string;
  content: string;
  orderIndex: number;
  createdAt?: Date;
  updatedAt?: Date;
  lessons?: Lesson[];
  formationId?: number;
}

export interface Lesson {
  id?: number;
  title: string;
  content: string;
  pdfUrl?: string;
  orderIndex: number;
  createdAt?: Date;
  updatedAt?: Date;
  moduleId?: number;
}
