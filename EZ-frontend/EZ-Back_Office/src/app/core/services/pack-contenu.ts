import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface PackContenuModel {
  idContentPack?: number;
  idTrainingPack: number;
  idFormation?: number;
  idCertification?: number;
  descriptionContent?: string;
}

@Injectable({
  providedIn: 'root'
})
export class PackContenuService {
  private readonly apiUrl = 'http://localhost:8888/api/content-packs';

  constructor(private http: HttpClient) {}

  getAll(): Observable<PackContenuModel[]> {
    return this.http.get<PackContenuModel[]>(this.apiUrl);
  }

  getById(id: number): Observable<PackContenuModel> {
    return this.http.get<PackContenuModel>(`${this.apiUrl}/${id}`);
  }

  getByTrainingPackId(trainingPackId: number): Observable<PackContenuModel[]> {
    return this.http.get<PackContenuModel[]>(`${this.apiUrl}/by-training-pack/${trainingPackId}`);
  }

  create(content: PackContenuModel): Observable<PackContenuModel> {
    return this.http.post<PackContenuModel>(this.apiUrl, content);
  }

  update(id: number, content: PackContenuModel): Observable<PackContenuModel> {
    return this.http.put<PackContenuModel>(`${this.apiUrl}/${id}`, content);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}
