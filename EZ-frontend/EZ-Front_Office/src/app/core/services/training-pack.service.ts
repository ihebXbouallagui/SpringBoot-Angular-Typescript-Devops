import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';

export interface TrainingPack {
  idTrainingPack: number;
  titlePack: string;
  descriptionPack?: string;
  createdDateP?: string;
  expireDate?: string;
  contentCount?: number;
  level?: 'Débutant' | 'Intermédiaire' | 'Avancé';
  isExpired?: boolean;
  isExpiringSoon?: boolean;
}

export interface ContentPack {
  idContentPack: number;
  idTrainingPack: number;
  idFormation?: number;
  idCertification?: number;
  descriptionContent?: string;
}

@Injectable({
  providedIn: 'root'
})
export class TrainingPackService {
  private readonly apiUrl = 'http://localhost:8888/api';

  constructor(private http: HttpClient) {}

  getAllPacks(): Observable<TrainingPack[]> {
    return this.http.get<TrainingPack[]>(`${this.apiUrl}/training-packs`).pipe(
      map(packs => packs.map(pack => this.enrichPackData(pack)))
    );
  }

  private enrichPackData(pack: TrainingPack): TrainingPack {
    const now = new Date();
    if (pack.expireDate) {
      const expireDate = new Date(pack.expireDate);
      pack.isExpired = expireDate < now;
      const diffDays = Math.ceil((expireDate.getTime() - now.getTime()) / (1000 * 60 * 60 * 24));
      pack.isExpiringSoon = diffDays <= 7 && diffDays > 0;
    }
    return pack;
  }

  getPackById(id: number): Observable<TrainingPack> {
    return this.http.get<TrainingPack>(`${this.apiUrl}/training-packs/${id}`).pipe(
      map(pack => this.enrichPackData(pack))
    );
  }

  getContentsByPackId(packId: number): Observable<ContentPack[]> {
    return this.http.get<ContentPack[]>(`${this.apiUrl}/content-packs/by-training-pack/${packId}`);
  }
}

