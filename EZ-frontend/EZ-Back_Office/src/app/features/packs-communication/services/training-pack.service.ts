import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map, tap } from 'rxjs';

/** Aligné sur TrainingPackRequest / TrainingPackResponse (backend Spring) */
export interface TrainingPackModel {
  idTrainingPack?: number;
  titlePack: string;
  descriptionPack?: string;
  createdDateP?: string;
  expireDate?: string;
}

const CACHE_TTL_MS = 2 * 60 * 1000;

@Injectable({
  providedIn: 'root',
})
export class TrainingPackService {
  private readonly baseUrl = 'http://localhost:8888/api/training-packs';
  private cache: TrainingPackModel[] | null = null;
  private cacheTime = 0;

  constructor(private readonly http: HttpClient) {}

  getCached(): TrainingPackModel[] | null {
    if (!this.cache || Date.now() - this.cacheTime > CACHE_TTL_MS) {
      return null;
    }
    return this.cache;
  }

  invalidateCache(): void {
    this.cache = null;
  }

  private normalizeResponse(res: unknown): TrainingPackModel[] {
    const raw = res as Record<string, unknown> | unknown[];
    const arr = Array.isArray(raw)
      ? raw
      : (raw?.['data'] ?? raw?.['content'] ?? []) as unknown[];
    return (arr as Record<string, unknown>[]).map((p) => ({
      idTrainingPack: Number(
        p['idTrainingPack'] ?? p['id_training_pack'] ?? p['id'] ?? 0
      ),
      titlePack:
        String(
          p['titlePack'] ?? p['title_pack'] ?? p['title'] ?? ''
        ).trim() || '(Sans titre)',
      descriptionPack: (p['descriptionPack'] ?? p['description_pack'] ?? p['description']) as string | undefined,
      createdDateP: (p['createdDateP'] ?? p['created_date_p']) as string | undefined,
      expireDate: (p['expireDate'] ?? p['expire_date']) as string | undefined,
    })) as TrainingPackModel[];
  }

  getAll(): Observable<TrainingPackModel[]> {
    return this.http.get<unknown>(this.baseUrl).pipe(
      map((res) => this.normalizeResponse(res)),
      tap((packs) => {
        this.cache = packs;
        this.cacheTime = Date.now();
      })
    );
  }

  getById(id: number): Observable<TrainingPackModel> {
    return this.http.get<TrainingPackModel>(`${this.baseUrl}/${id}`);
  }

  create(payload: TrainingPackModel): Observable<TrainingPackModel> {
    return this.http.post<TrainingPackModel>(this.baseUrl, payload);
  }

  update(id: number, payload: TrainingPackModel): Observable<TrainingPackModel> {
    return this.http.put<TrainingPackModel>(`${this.baseUrl}/${id}`, payload);
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.baseUrl}/${id}`);
  }
}
