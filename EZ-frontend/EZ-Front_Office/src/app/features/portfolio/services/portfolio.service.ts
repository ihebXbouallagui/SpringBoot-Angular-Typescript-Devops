import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  CertificateDetails,
  FeatureUpdateDto,
  PortfolioCertificate,
  PublicCertificateResponseDto,
  ShareLinkResponseDto,
  VisibilityUpdateDto
} from '../models/portfolio.models';

@Injectable({
  providedIn: 'root'
})
export class PortfolioService {

  private readonly apiUrl = 'http://localhost:8888/api/portfolio';
  private readonly publicApiUrl = 'http://localhost:8888/api/public/certificates';
  private readonly internalApiUrl = 'http://localhost:8888/api/internal/portfolio';
  private readonly certificationsApiUrl = 'http://localhost:8888/api/certifications';
  private readonly paymentApiUrl = 'http://localhost:8888/api/payments';
  private readonly learnerIdStorageKey = 'portfolio_learner_id';
  private readonly userEmailStorageKey = 'current_user_email';

  constructor(private http: HttpClient) {}

  getLearnerCertificates(learnerId: number): Observable<PortfolioCertificate[]> {
    return this.http.get<PortfolioCertificate[]>(`${this.apiUrl}/${learnerId}/certificates`);
  }

  getCertificateDetails(id: number, learnerId: number): Observable<CertificateDetails> {
    return this.http.get<CertificateDetails>(`${this.apiUrl}/certificates/${id}`, {
      params: { learnerId }
    });
  }

  updateVisibility(id: number, learnerId: number, payload: VisibilityUpdateDto): Observable<PortfolioCertificate> {
    return this.http.put<PortfolioCertificate>(`${this.apiUrl}/certificates/${id}/visibility`, payload, {
      params: { learnerId }
    });
  }

  generateShareLink(id: number, learnerId: number): Observable<ShareLinkResponseDto> {
    return this.http.post<ShareLinkResponseDto>(`${this.apiUrl}/certificates/${id}/share`, {}, {
      params: { learnerId }
    });
  }

  revokeShareLink(id: number, learnerId: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/certificates/${id}/share`, {
      params: { learnerId }
    });
  }

  updateFeatured(id: number, learnerId: number, payload: FeatureUpdateDto): Observable<PortfolioCertificate> {
    return this.http.put<PortfolioCertificate>(`${this.apiUrl}/certificates/${id}/featured`, payload, {
      params: { learnerId }
    });
  }

  hideFromPortfolio(id: number, learnerId: number): Observable<PortfolioCertificate> {
    return this.http.delete<PortfolioCertificate>(`${this.apiUrl}/certificates/${id}`, {
      params: { learnerId }
    });
  }

  restoreFromPortfolio(id: number, learnerId: number): Observable<PortfolioCertificate> {
    return this.http.put<PortfolioCertificate>(`${this.apiUrl}/certificates/${id}/restore`, {}, {
      params: { learnerId }
    });
  }

  rateCertificate(id: number, learnerId: number, rating: number, comment?: string): Observable<PortfolioCertificate> {
    return this.http.post<PortfolioCertificate>(`${this.apiUrl}/certificates/${id}/rate`, {}, {
      params: {
        learnerId,
        rating: rating.toString(),
        comment: comment || ''
      }
    });
  }

  getPublicCertificateByToken(token: string): Observable<PublicCertificateResponseDto> {
    return this.http.get<PublicCertificateResponseDto>(`${this.publicApiUrl}/share/${token}`);
  }

  // DEV ONLY: allows creating a portfolio entry without certifications-service.
  // TODO: remove when real authentication + issuance workflow is fully wired.
  devSyncCertificate(payload: any): Observable<any> {
    return this.http.post<any>(`${this.internalApiUrl}/sync-certificate`, payload);
  }

  // Recovery helper: replays sync from certifications-service to portfolio-service.
  replayPortfolioSyncFromCertifications(): Observable<string> {
    return this.http.post(`${this.certificationsApiUrl}/internal/portfolio-resync`, {}, { responseType: 'text' });
  }

  downloadCertificationPdf(id: number): Observable<Blob> {
    return this.http.get(`${this.certificationsApiUrl}/${id}/document`, { responseType: 'blob' });
  }

  initiatePayment(payload: { learnerId: number, certificationId: number, certificationName: string, price: number }): Observable<{ url: string }> {
    return this.http.post<{ url: string }>(`${this.paymentApiUrl}/create-checkout-session`, payload);
  }

  getCurrentLearnerId(): number {
    const stored = localStorage.getItem(this.learnerIdStorageKey);
    if (stored && !isNaN(Number(stored))) {
      return Number(stored);
    }

    const email = localStorage.getItem(this.userEmailStorageKey) || '';
    const digits = email.replace(/\D+/g, '');
    if (digits) {
      const parsed = Number(digits);
      if (!isNaN(parsed)) {
        return parsed;
      }
    }

    if (email) {
      return this.toJavaCompatiblePositiveHash(email.toLowerCase());
    }

    // TODO: replace local learner id resolution with authenticated user context.
    return 1001;
  }

  setCurrentLearnerId(learnerId: number): void {
    localStorage.setItem(this.learnerIdStorageKey, String(learnerId));
  }

  setCurrentUserEmail(email: string): void {
    localStorage.setItem(this.userEmailStorageKey, email);
    const recalculated = this.getCurrentLearnerId();
    this.setCurrentLearnerId(recalculated);
  }

  private toJavaCompatiblePositiveHash(value: string): number {
    let hash = 0;
    for (let i = 0; i < value.length; i++) {
      hash = ((hash * 31) + value.charCodeAt(i)) | 0;
    }
    if (hash === -2147483648) {
      return 2147483648;
    }
    return Math.abs(hash);
  }
}

