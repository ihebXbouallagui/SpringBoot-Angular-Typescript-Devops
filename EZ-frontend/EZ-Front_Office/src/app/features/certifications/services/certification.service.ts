import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Certification } from '../models/certification';

export interface QuizQuestion {
  id?: number;
  questionText: string;
  optionA: string;
  optionB: string;
  optionC: string;
  optionD: string;
  correctOption?: string; // not needed from API for users, but useful for admins/testing
}

export interface QuizAnswer {
  questionId: number;
  selectedOption: string; // "A" | "B" | "C" | "D"
}

export interface QuizResult {
  totalQuestions: number;
  correctAnswers: number;
  scorePercentage: number;
  passed: boolean;
  successDocument?: string;
}

export interface CertificationSummary {
  total: number;
  active: number;
  expired: number;
  expiringSoon: number;
}

export interface QuizAttempt {
  id: number;
  certification: Certification;
  userEmail: string;
  totalQuestions: number;
  correctAnswers: number;
  scorePercentage: number;
  passed: boolean;
  attemptedAt: string;
}

export interface CertificationAuditLog {
  id: number;
  certificationId: number;
  action: string;
  oldValue?: string;
  newValue?: string;
  changedBy?: string;
  changedAt: string;
  documentVersion?: number;
}

export interface NotificationRecord {
  id: number;
  certificationId: number;
  message: string;
  recipientEmail?: string;
  sentAt: string;
  type?: string;
}

@Injectable({
  providedIn: 'root'
})
export class CertificationService {

  private apiUrl = 'http://localhost:8888/api/certifications';

  constructor(private http: HttpClient) {}

  getAllCertifications(): Observable<Certification[]> {
    return this.http.get<Certification[]>(this.apiUrl);
  }

  getCertificationsByOwnerEmail(email: string): Observable<Certification[]> {
    return this.http.get<Certification[]>(`${this.apiUrl}/by-owner`, {
      params: { email }
    });
  }

  getSummary(days: number = 30): Observable<CertificationSummary> {
    return this.http.get<CertificationSummary>(`${this.apiUrl}/summary`, {
      params: { days }
    });
  }

  getExpiringSoon(days: number = 30): Observable<Certification[]> {
    return this.http.get<Certification[]>(`${this.apiUrl}/expiring-soon`, {
      params: { days }
    });
  }

  searchCertifications(query: string): Observable<Certification[]> {
    return this.http.get<Certification[]>(`${this.apiUrl}/search`, {
      params: { q: query }
    });
  }

  createCertification(cert: Certification): Observable<Certification> {
    return this.http.post<Certification>(this.apiUrl, cert);
  }

  updateCertification(id: number, cert: Certification): Observable<Certification> {
    return this.http.put<Certification>(`${this.apiUrl}/${id}`, cert);
  }

  deleteCertification(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  checkIfExpired(id: number): Observable<boolean> {
    return this.http.get<boolean>(`${this.apiUrl}/${id}/expired`);
  }

  renewCertification(id: number, userEmail?: string): Observable<Certification> {
    const params = userEmail ? { params: { email: userEmail } } : {};
    return this.http.post<Certification>(`${this.apiUrl}/${id}/renew`, {}, params);
  }

  canRenew(id: number, email: string): Observable<boolean> {
    return this.http.get<boolean>(`${this.apiUrl}/${id}/can-renew`, {
      params: { email }
    });
  }

  getAuditLog(id: number, limit = 20): Observable<CertificationAuditLog[]> {
    return this.http.get<CertificationAuditLog[]>(`${this.apiUrl}/${id}/audit`, {
      params: { limit: limit.toString() }
    });
  }

  getNotifications(id: number, limit = 20): Observable<NotificationRecord[]> {
    return this.http.get<NotificationRecord[]>(`${this.apiUrl}/${id}/notifications`, {
      params: { limit: limit.toString() }
    });
  }

  notifyExpiration(id: number): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/${id}/notify-expiration`, {});
  }

  downloadDocument(id: number): Observable<Blob> {
    return this.http.get(`${this.apiUrl}/${id}/document`, {
      responseType: 'blob'
    });
  }

  // ===== Quiz endpoints =====

  getQuizQuestions(certificationId: number): Observable<QuizQuestion[]> {
    return this.http.get<QuizQuestion[]>(`${this.apiUrl}/${certificationId}/quiz/questions`);
  }

  createQuizQuestion(certificationId: number, question: QuizQuestion): Observable<QuizQuestion> {
    return this.http.post<QuizQuestion>(`${this.apiUrl}/${certificationId}/quiz/questions`, question);
  }

  updateQuizQuestion(certificationId: number, question: QuizQuestion): Observable<QuizQuestion> {
    if (!question.id) {
      throw new Error('Question ID is required to update a quiz question.');
    }
    return this.http.put<QuizQuestion>(`${this.apiUrl}/${certificationId}/quiz/questions/${question.id}`, question);
  }

  deleteQuizQuestion(certificationId: number, questionId: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${certificationId}/quiz/questions/${questionId}`);
  }

  submitQuiz(certificationId: number, answers: QuizAnswer[], userEmail?: string): Observable<QuizResult> {
    const url = `${this.apiUrl}/${certificationId}/quiz/submit`;
    if (userEmail && userEmail.trim()) {
      return this.http.post<QuizResult>(url, answers, {
        params: { email: userEmail.trim() }
      });
    }
    return this.http.post<QuizResult>(url, answers);
  }

  getQuizHistoryForUser(email: string): Observable<QuizAttempt[]> {
    return this.http.get<QuizAttempt[]>(`http://localhost:8888/api/quiz/history`, {
      params: { email }
    });
  }

  getNotificationsByEmail(email: string, limit = 50): Observable<NotificationRecord[]> {
    return this.http.get<NotificationRecord[]>(`http://localhost:8888/api/notifications`, {
      params: { email, limit: limit.toString() }
    });
  }
}

