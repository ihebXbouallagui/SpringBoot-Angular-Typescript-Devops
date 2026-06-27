// src/app/features/suggestions/services/suggestion.service.ts
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Suggestion, SuggestionResponse } from '../models/suggestion';

@Injectable({
  providedIn: 'root'
})
export class SuggestionService {
  private apiUrl = 'http://localhost:8888/api/suggestions/client';

  constructor(private http: HttpClient) {}

  submitSuggestion(suggestion: Suggestion): Observable<SuggestionResponse> {
    return this.http.post<SuggestionResponse>(this.apiUrl, suggestion);
  }
}

