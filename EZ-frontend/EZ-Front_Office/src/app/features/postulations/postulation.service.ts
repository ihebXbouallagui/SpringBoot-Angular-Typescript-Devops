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
}

@Injectable({
  providedIn: 'root'
})
export class PostulationService {
  private apiUrl = 'http://localhost:8888/postulation';

  constructor(private http: HttpClient) {}

  addPostulation(postulation: Postulation): Observable<Postulation> {
    return this.http.post<Postulation>(`${this.apiUrl}/add`, postulation);
  }

  getPostulationsByJobOffer(jobOfferId: number): Observable<Postulation[]> {
    return this.http.get<Postulation[]>(`${this.apiUrl}/joboffer/${jobOfferId}`);
  }
}

