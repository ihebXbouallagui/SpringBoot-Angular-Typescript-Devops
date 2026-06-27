import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Defi {
  id?: number;
  title: string;
  description: string;
  deadline: Date;
  hackathon?: any;
}

@Injectable({
  providedIn: 'root'
})
export class DefiService {

  private apiUrl = 'http://localhost:8888/hackathons/defis';

  constructor(private http: HttpClient) {}

  createDefi(defi: any): Observable<any> {
    return this.http.post<any>(`${this.apiUrl}/createDefi`, defi);
  }

  getAll(): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}`);
  }

  getDefiById(id: number): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/${id}`);
  }

  updateDefi(id: number, defi: any): Observable<any> {
    return this.http.put<any>(`${this.apiUrl}/${id}`, defi);
  }

  deleteDefi(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }

  getDefisByHackathonId(id: number): Observable<any[]> {
    return this.http.get<any[]>(`${this.apiUrl}/hackathon/${id}`);
  }
}
