import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';

export interface Equipe {
  id_equipe?: number;
  nom: string;
  teamCode?: string;
  leader_id: number;
  hackathon?: any;
  membres?: any[];
}

@Injectable({ providedIn: 'root' })
export class EquipeService {
  private apiUrl = 'http://localhost:8888/equipes';

  constructor(private http: HttpClient) {}

  createEquipeForUser(hackathonId: number, userId: number, teamName?: string): Observable<Equipe> {
    const body = teamName || '';
    return this.http.post<Equipe>(`${this.apiUrl}/hackathon/${hackathonId}/user/${userId}`, body);
  }

  joinEquipeByCode(teamCode: string, userId: number): Observable<Equipe> {
    return this.http.post<Equipe>(`${this.apiUrl}/join/${teamCode}/user/${userId}`, {});
  }

  getEquipesByHackathon(hackathonId: number): Observable<Equipe[]> {
    return this.http.get<Equipe[]>(`${this.apiUrl}/hackathon/${hackathonId}`);
  }

  getUserEquipe(userId: number): Observable<Equipe | null> {
    // Récupérer l'équipe de l'utilisateur via le user endpoint
    return this.http.get<any>(`http://localhost:8888/api/hackathon-service/users/${userId}`).pipe(
      map((user: any) => user?.equipe || null)
    );
  }
}

