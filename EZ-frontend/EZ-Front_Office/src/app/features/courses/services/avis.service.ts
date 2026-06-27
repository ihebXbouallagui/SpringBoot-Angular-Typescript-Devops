import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Avis } from '../models/avis.model';

@Injectable({
  providedIn: 'root'
})
export class AvisService {
  private apiUrl = 'http://localhost:8888/api/avis';

  constructor(private http: HttpClient) {}

  addReview(avis: Avis): Observable<Avis> {
    return this.http.post<Avis>(this.apiUrl, avis);
  }

  getReviewsByFormation(formationId: number): Observable<Avis[]> {
    return this.http.get<Avis[]>(`${this.apiUrl}/formation/${formationId}`);
  }

  getAverageRating(formationId: number): Observable<number> {
    return this.http.get<number>(`${this.apiUrl}/formation/${formationId}/average`);
  }

  getRatingDistribution(formationId: number): Observable<{[key: number]: number}> {
    return this.http.get<{[key: number]: number}>(`${this.apiUrl}/formation/${formationId}/distribution`);
  }

  deleteReview(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  likeReview(id: number): Observable<Avis> {
    return this.http.put<Avis>(`${this.apiUrl}/${id}/like`, {});
  }

  dislikeReview(id: number): Observable<Avis> {
    return this.http.put<Avis>(`${this.apiUrl}/${id}/dislike`, {});
  }

  replyToReview(id: number, reponse: string): Observable<Avis> {
    // Sending the string directly. 
    // Note: If the backend expects plain text, we might need to set responseType or headers.
    return this.http.put<Avis>(`${this.apiUrl}/${id}/reponse`, reponse);
  }
}

