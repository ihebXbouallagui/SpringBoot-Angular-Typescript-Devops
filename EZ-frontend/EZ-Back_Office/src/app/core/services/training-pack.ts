import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, BehaviorSubject } from 'rxjs';
import { tap } from 'rxjs/operators';

export interface TrainingPackModel {
  idTrainingPack?: number;
  titlePack: string;
  descriptionPack?: string;
  createdDateP?: string;
  expireDate?: string;
  level?: 'Débutant' | 'Intermédiaire' | 'Avancé';
}

@Injectable({
  providedIn: 'root'
})
export class TrainingPackService {
  private readonly apiUrl = 'http://localhost:8888/api/training-packs';
  private cacheSubject = new BehaviorSubject<number>(0);

  constructor(private http: HttpClient) {}

  getAll(): Observable<TrainingPackModel[]> {
    return this.http.get<TrainingPackModel[]>(this.apiUrl);
  }

  getById(id: number): Observable<TrainingPackModel> {
    return this.http.get<TrainingPackModel>(`${this.apiUrl}/${id}`);
  }

  create(pack: TrainingPackModel): Observable<TrainingPackModel> {
    return this.http.post<TrainingPackModel>(this.apiUrl, pack).pipe(
      tap(() => this.invalidateCache())
    );
  }

  update(id: number, pack: TrainingPackModel): Observable<TrainingPackModel> {
    return this.http.put<TrainingPackModel>(`${this.apiUrl}/${id}`, pack).pipe(
      tap(() => this.invalidateCache())
    );
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`).pipe(
      tap(() => this.invalidateCache())
    );
  }

  invalidateCache(): void {
    this.cacheSubject.next(this.cacheSubject.value + 1);
  }

  getCacheObservable(): Observable<number> {
    return this.cacheSubject.asObservable();
  }
}
