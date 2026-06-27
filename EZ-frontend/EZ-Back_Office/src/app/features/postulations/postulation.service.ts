import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Postulation {
  idPostulation?: number;
  nameEtudiantP: string;
  cvEtudiantP: string;
  coverLetterP: string;
  datePostulation?: Date;
  jobOfferId: number;
  jobOfferName?: string;
  companyName?: string;
}

@Injectable({
  providedIn: 'root'
})
export class PostulationService {
  private apiUrl = 'http://localhost:8888/postulation-service/postulation';

  constructor(private http: HttpClient) {}

  getAllPostulations(): Observable<Postulation[]> {
    return this.http.get<Postulation[]>(`${this.apiUrl}/all`);
  }

  getPostulationById(id: number): Observable<Postulation> {
    return this.http.get<Postulation>(`${this.apiUrl}/${id}`);
  }

  getPostulationsByJobOffer(jobOfferId: number): Observable<Postulation[]> {
    return this.http.get<Postulation[]>(`${this.apiUrl}/joboffer/${jobOfferId}`);
  }

  deletePostulation(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/delete/${id}`);
  }
}
