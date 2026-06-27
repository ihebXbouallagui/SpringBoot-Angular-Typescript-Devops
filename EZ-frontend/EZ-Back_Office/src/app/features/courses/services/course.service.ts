import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Formation, TrainingModule, Lesson } from '../models/formation';

export interface PageResponse<T> {
  content: T[];
  totalPages: number;
  totalElements: number;
  size: number;
  number: number;
}

@Injectable({
  providedIn: 'root'
})
export class CourseService {
  private apiUrl = 'http://localhost:8888/api';

  constructor(private http: HttpClient) { }

  // ============ FORMATION CRUD ============
  
  getFormations(): Observable<Formation[]> {
    return this.http.get<Formation[]>(`${this.apiUrl}/formations`);
  }

  getFormationsPaged(page: number, size: number): Observable<PageResponse<Formation>> {
    return this.http.get<PageResponse<Formation>>(
      `${this.apiUrl}/formations/paged?page=${page}&size=${size}&sortBy=id`
    );
  }

  getActiveFormations(): Observable<Formation[]> {
    return this.http.get<Formation[]>(`${this.apiUrl}/formations/active`);
  }

  getFormationById(id: number): Observable<Formation> {
    return this.http.get<Formation>(`${this.apiUrl}/formations/${id}`);
  }

  createFormation(formation: Formation): Observable<Formation> {
    return this.http.post<Formation>(`${this.apiUrl}/formations`, formation);
  }

  updateFormation(id: number, formation: Formation): Observable<Formation> {
    return this.http.put<Formation>(`${this.apiUrl}/formations/${id}`, formation);
  }

  deleteFormation(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/formations/${id}`);
  }

  // ============ MODULE CRUD ============
  
  getModulesByFormation(formationId: number): Observable<TrainingModule[]> {
    return this.http.get<TrainingModule[]>(`${this.apiUrl}/modules/formation/${formationId}`);
  }

  createModule(formationId: number, module: TrainingModule): Observable<TrainingModule> {
    return this.http.post<TrainingModule>(`${this.apiUrl}/modules/formation/${formationId}`, module);
  }

  updateModule(id: number, module: TrainingModule): Observable<TrainingModule> {
    return this.http.put<TrainingModule>(`${this.apiUrl}/modules/${id}`, module);
  }

  deleteModule(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/modules/${id}`);
  }

  // ============ LESSON CRUD ============
  
  getLessonsByModule(moduleId: number): Observable<Lesson[]> {
    return this.http.get<Lesson[]>(`${this.apiUrl}/lessons/module/${moduleId}`);
  }

  createLesson(moduleId: number, lesson: Lesson): Observable<Lesson> {
    return this.http.post<Lesson>(`${this.apiUrl}/lessons/module/${moduleId}`, lesson);
  }

  updateLesson(id: number, lesson: Lesson): Observable<Lesson> {
    return this.http.put<Lesson>(`${this.apiUrl}/lessons/${id}`, lesson);
  }

  deleteLesson(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/lessons/${id}`);
  }

  // ============ UPLOAD PDF ============
  
  uploadLessonPdf(lessonId: number, file: File): Observable<Lesson> {
    const formData = new FormData();
    formData.append('file', file);
    return this.http.post<Lesson>(`${this.apiUrl}/lessons/${lessonId}/upload-pdf`, formData);
  }
}
