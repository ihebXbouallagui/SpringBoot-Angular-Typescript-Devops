import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class TrainingPackService {
  private apiUrl = 'http://localhost:8888/api/training-packs';

  constructor(private http: HttpClient) {}

  getAllPacks(): Observable<any[]> {
    return this.http.get<any[]>(this.apiUrl);
  }

  getPackById(id: number): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/${id}`);
  }

  createPack(pack: any): Observable<any> {
    return this.http.post<any>(this.apiUrl, pack);
  }

  updatePack(id: number, pack: any): Observable<any> {
    return this.http.put<any>(`${this.apiUrl}/${id}`, pack);
  }

  deletePack(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}
