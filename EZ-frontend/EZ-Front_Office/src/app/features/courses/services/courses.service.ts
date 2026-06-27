import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Formation, TrainingModule, Lesson } from '../models/courses.model';

@Injectable({
  providedIn: 'root'
})
export class CoursesService {
  private readonly GW = 'http://localhost:8888/api';

  constructor(private http: HttpClient) {}

  // ============ FORMATIONS ============

  getActiveFormations(): Observable<Formation[]> {
    return this.http.get<Formation[]>(`${this.GW}/formations/active`);
  }

  getModulesByFormation(formationId: number): Observable<TrainingModule[]> {
    return this.http.get<TrainingModule[]>(`${this.GW}/modules/formation/${formationId}`);
  }

  getLessonsByModule(moduleId: number): Observable<Lesson[]> {
    return this.http.get<Lesson[]>(`${this.GW}/lessons/module/${moduleId}`);
  }

  downloadLessonPdf(lesson: Lesson): void {
    if (!lesson.pdfUrl) return;
    const link = document.createElement('a');
    link.href = lesson.pdfUrl;
    link.target = '_blank';
    link.download = `${lesson.title}.pdf`;
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
  }

  // ============ ENROLLMENT & PAYMENTS ============
  // Uses /api/course-payments/** → gateway rewrites to avis-service /api/payments/**
  // Uses /api/public/enrollments/** → gateway routes directly to avis-service

  checkEnrollment(email: string, formationId: number): Observable<boolean> {
    return this.http.get<boolean>(`${this.GW}/public/enrollments/check`, {
      params: { email, formationId: formationId.toString() }
    });
  }

  createCheckoutSession(email: string, formationId: number): Observable<{ url: string }> {
    return this.http.post<{ url: string }>(`${this.GW}/course-payments/create-checkout-session`, null, {
      params: { email, formationId: formationId.toString() }
    });
  }

  confirmPayment(sessionId: string): Observable<void> {
    return this.http.post<void>(`${this.GW}/course-payments/confirm`, null, {
      params: { sessionId }
    });
  }
}

