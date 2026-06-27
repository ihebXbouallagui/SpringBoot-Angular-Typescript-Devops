import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Avis {
  id?: number;
  studentName: string;
  comment: string;
  rating: number;
  formationId: number;
  createdAt?: string;
  reponse?: string;
}

@Injectable({
  providedIn: 'root'
})
export class AvisService {
  private apiUrl = 'http://localhost:8888/api/avis';

  constructor(private http: HttpClient) { }

  getAllReviews(): Observable<Avis[]> {
    return this.http.get<Avis[]>(this.apiUrl);
  }

  getReviewsByFormation(formationId: number): Observable<Avis[]> {
    return this.http.get<Avis[]>(`${this.apiUrl}/formation/${formationId}`);
  }

  getAverageRating(formationId: number): Observable<number> {
    return this.http.get<number>(`${this.apiUrl}/formation/${formationId}/average`);
  }

  deleteReview(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  addReply(id: number, reponse: string): Observable<Avis> {
    return this.http.put<Avis>(`${this.apiUrl}/${id}/reponse`, reponse);
  }
}
