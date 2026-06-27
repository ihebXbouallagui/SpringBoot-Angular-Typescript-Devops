import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Certification } from '../models/certification';

export interface CertificationSummary {
  total: number;
  active: number;
  expired: number;
  expiringSoon: number;
}

export interface PageResult<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
}

@Injectable({
  providedIn: 'root'
})
export class CertificationService {
  private apiUrl = 'http://localhost:8888/api/certifications';

  constructor(private http: HttpClient) { }

  // CRUD Operations
  getAllCertifications(): Observable<Certification[]> {
    return this.http.get<Certification[]>(this.apiUrl);
  }

  getCertificationsPage(page: number, size: number, sort?: string): Observable<PageResult<Certification>> {
    const params: any = { page, size };
    if (sort) {
      params.sort = sort;
    }
    return this.http.get<PageResult<Certification>>(`${this.apiUrl}/page`, { params });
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

  getCertificationById(id: number): Observable<Certification> {
    return this.http.get<Certification>(`${this.apiUrl}/${id}`);
  }

  createCertification(certification: Certification): Observable<Certification> {
    return this.http.post<Certification>(this.apiUrl, certification);
  }

  updateCertification(id: number, certification: Certification): Observable<Certification> {
    return this.http.put<Certification>(`${this.apiUrl}/${id}`, certification);
  }

  deleteCertification(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  // Additional Operations
  generateDocument(id: number): Observable<Blob> {
    return this.http.get(`${this.apiUrl}/${id}/document`, {
      responseType: 'blob'
    });
  }

  checkIfExpired(id: number): Observable<boolean> {
    return this.http.get<boolean>(`${this.apiUrl}/${id}/expired`);
  }

  renewCertification(id: number, userEmail?: string): Observable<Certification> {
    const params = userEmail ? { params: { email: userEmail } } : {};
    return this.http.post<Certification>(`${this.apiUrl}/${id}/renew`, {}, params);
  }

  sendExpirationNotification(id: number): Observable<string> {
    return this.http.post<string>(`${this.apiUrl}/${id}/notify-expiration`, {});
  }

  getAuditLog(certificationId: number, limit = 50): Observable<CertificationAuditLog[]> {
    return this.http.get<CertificationAuditLog[]>(`${this.apiUrl}/${certificationId}/audit`, {
      params: { limit: limit.toString() }
    });
  }

  getNotificationsByCert(certificationId: number, limit = 50): Observable<NotificationRecord[]> {
    return this.http.get<NotificationRecord[]>(`${this.apiUrl}/${certificationId}/notifications`, {
      params: { limit: limit.toString() }
    });
  }

  getAllNotifications(limit = 100): Observable<NotificationRecord[]> {
    return this.http.get<NotificationRecord[]>('http://localhost:8888/api/notifications/all', {
      params: { limit: limit.toString() }
    });
  }

  getAllQuizAttempts(limit = 200): Observable<QuizAttempt[]> {
    return this.http.get<QuizAttempt[]>(`http://localhost:8888/api/quiz/history/all`, {
      params: { limit: limit.toString() }
    });
  }

  getQuizAttemptsForCert(certificationId: number, limit = 100): Observable<QuizAttempt[]> {
    return this.http.get<QuizAttempt[]>(`${this.apiUrl}/${certificationId}/quiz/attempts/all`, {
      params: { limit: limit.toString() }
    });
  }
}

export interface QuizAttempt {
  id: number;
  certification: { id: number; name?: string };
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
