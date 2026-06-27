import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

/** Aligné sur ContentPackRequest / ContentPackResponse (backend Spring) */
export interface PackContenuModel {
  idContentPack?: number;
  idTrainingPack: number;
  idFormation?: number;
  idCertification?: number;
  descriptionContent?: string;
}

@Injectable({
  providedIn: 'root',
})
export class PackContenuService {
  private readonly baseUrl = 'http://localhost:8888/api/content-packs';

  constructor(private readonly http: HttpClient) {}

  getAll(): Observable<PackContenuModel[]> {
    return this.http.get<PackContenuModel[]>(this.baseUrl);
  }

  getByTrainingPackId(trainingPackId: number): Observable<PackContenuModel[]> {
    return this.http.get<PackContenuModel[]>(`${this.baseUrl}/by-training-pack/${trainingPackId}`);
  }

  getById(id: number): Observable<PackContenuModel> {
    return this.http.get<PackContenuModel>(`${this.baseUrl}/${id}`);
  }

  create(payload: PackContenuModel): Observable<PackContenuModel> {
    return this.http.post<PackContenuModel>(this.baseUrl, payload);
  }

  update(id: number, payload: PackContenuModel): Observable<PackContenuModel> {
    return this.http.put<PackContenuModel>(`${this.baseUrl}/${id}`, payload);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
