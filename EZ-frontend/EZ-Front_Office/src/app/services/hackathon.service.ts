import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Hackathon {
  id_hackathon?: number;
  name: string;
  description?: string;
  startDate?: string;
  endDate?: string;
  reward?: string;
  type?: 'INDIV' | 'EQUIPE';
  defis?: any[];
  equipes?: any[];
}

@Injectable({ providedIn: 'root' })
export class HackathonService {
  private apiUrl = 'http://localhost:8888/hackathons';

  constructor(private http: HttpClient) {}

  getAll(): Observable<Hackathon[]> {
    return this.http.get<Hackathon[]>(`${this.apiUrl}/all`);
  }

  getById(id: number) {
    return this.http.get<Hackathon>(`${this.apiUrl}/${id}`);
  }
}

