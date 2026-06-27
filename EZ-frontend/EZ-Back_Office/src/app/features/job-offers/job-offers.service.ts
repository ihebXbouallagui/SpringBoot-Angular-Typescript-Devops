import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { JobOffer } from './job-offers.model';

@Injectable({
  providedIn: 'root'
})
export class JobOffersService {

  // ✅ Correct backend endpoint
  private apiUrl = 'http://localhost:8888/joboffer-service/joboffer';

  constructor(private http: HttpClient) {}

  getAll(): Observable<JobOffer[]> {
    return this.http.get<JobOffer[]>(`${this.apiUrl}/all`);
  }

  getById(id: number): Observable<JobOffer> {
    return this.http.get<JobOffer>(`${this.apiUrl}/${id}`);
  }

  create(jobOffer: JobOffer): Observable<JobOffer> {
    return this.http.post<JobOffer>(`${this.apiUrl}/add`, jobOffer);
  }

  update(id: number, jobOffer: JobOffer): Observable<JobOffer> {
    return this.http.put<JobOffer>(`${this.apiUrl}/update/${id}`, jobOffer);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/delete/${id}`);
  }
}
