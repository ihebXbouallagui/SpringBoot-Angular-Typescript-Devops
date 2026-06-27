import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { PortfolioCertificate, ManualPortfolioCreateDto, AdminStats } from '../models/portfolio.models';

@Injectable({
  providedIn: 'root'
})
export class AdminPortfolioService {

  private readonly apiUrl = 'http://localhost:8888/api/admin/portfolio';

  constructor(private http: HttpClient) { }

  getAllPortfolios(): Observable<PortfolioCertificate[]> {
    return this.http.get<PortfolioCertificate[]>(this.apiUrl);
  }

  getPortfolioById(id: number): Observable<PortfolioCertificate> {
    return this.http.get<PortfolioCertificate>(`${this.apiUrl}/${id}`);
  }

  getStats(): Observable<AdminStats> {
    return this.http.get<AdminStats>(`${this.apiUrl}/stats`);
  }

  manualCreate(payload: ManualPortfolioCreateDto): Observable<PortfolioCertificate> {
    return this.http.post<PortfolioCertificate>(`${this.apiUrl}/manual-create`, payload);
  }

  archivePortfolio(id: number): Observable<void> {
    return this.http.put<void>(`${this.apiUrl}/${id}/archive`, {});
  }

  restorePortfolio(id: number): Observable<PortfolioCertificate> {
    return this.http.put<PortfolioCertificate>(`${this.apiUrl}/${id}/restore`, {});
  }

  updateMetadata(id: number, payload: { visibility: string; featured: boolean; archived: boolean }): Observable<PortfolioCertificate> {
    return this.http.put<PortfolioCertificate>(`${this.apiUrl}/${id}/metadata`, payload);
  }
}
