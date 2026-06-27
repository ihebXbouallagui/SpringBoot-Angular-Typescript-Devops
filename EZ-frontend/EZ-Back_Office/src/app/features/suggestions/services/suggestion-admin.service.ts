import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { SuggestionResponse, ProcessSuggestionData } from '../models/suggestion-response';

// ✅ Interface pagination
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
export class SuggestionAdminService {
  private apiUrl = 'http://localhost:8888/api/suggestions/admin';

  constructor(private http: HttpClient) {}

  getAllSuggestions(): Observable<SuggestionResponse[]> {
    return this.http.get<SuggestionResponse[]>(this.apiUrl);
  }

  // ✅ Méthode paginée
  getSuggestionsPaged(page: number, size: number): Observable<PageResponse<SuggestionResponse>> {
    return this.http.get<PageResponse<SuggestionResponse>>(
      `${this.apiUrl}/paged?page=${page}&size=${size}&sortBy=suggestedAt&direction=desc`
    );
  }

  getPendingSuggestions(): Observable<SuggestionResponse[]> {
    return this.http.get<SuggestionResponse[]>(`${this.apiUrl}/pending`);
  }

  getSuggestionById(id: number): Observable<SuggestionResponse> {
    return this.http.get<SuggestionResponse>(`${this.apiUrl}/${id}`);
  }

  processSuggestion(id: number, data: ProcessSuggestionData): Observable<SuggestionResponse> {
    return this.http.put<SuggestionResponse>(`${this.apiUrl}/${id}/process`, data);
  }

  deleteSuggestion(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  getSuggestionStats(): Observable<any> {
    return this.http.get(`${this.apiUrl}/stats`);
  }

  advancedSearchAndSort(
    title?: string,
    status?: string,
    clientName?: string,
    clientEmail?: string,
    sortField: string = 'date',
    sortDirection: string = 'desc'
  ): Observable<SuggestionResponse[]> {
    let params = new HttpParams()
      .set('sortField', sortField)
      .set('sortDirection', sortDirection);

    if (title) params = params.set('title', title);
    if (status) params = params.set('status', status);
    if (clientName) params = params.set('clientName', clientName);
    if (clientEmail) params = params.set('clientEmail', clientEmail);

    return this.http.get<SuggestionResponse[]>(`${this.apiUrl}/search`, { params });
  }

  searchByDateRange(startDate: Date, endDate: Date): Observable<SuggestionResponse[]> {
    const params = new HttpParams()
      .set('startDate', startDate.toISOString().split('T')[0])
      .set('endDate', endDate.toISOString().split('T')[0]);

    return this.http.get<SuggestionResponse[]>(`${this.apiUrl}/search/by-date`, { params });
  }

  getSortFields(): Observable<Map<string, string>> {
    return this.http.get<Map<string, string>>(`${this.apiUrl}/sort-fields`);
  }

  getAdvancedStats(): Observable<any> {
    return this.http.get(`${this.apiUrl}/stats/advanced`);
  }
}
