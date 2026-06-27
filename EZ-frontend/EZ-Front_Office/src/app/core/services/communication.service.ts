import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export type CommunicationType = 'ANNOUNCE' | 'MESSAGE' | 'ALERT';

export interface Communication {
  idCommunication: number;
  subject: string;
  message: string;
  senderName?: string;
  senderEmail?: string;
  type: CommunicationType;
  isRead: boolean;
  createdAt?: string;
}

export interface CommunicationRequest {
  subject: string;
  message: string;
  senderName?: string;
  senderEmail?: string;
  type: CommunicationType;
}

@Injectable({
  providedIn: 'root'
})
export class CommunicationService {
  private readonly apiUrl = 'http://localhost:8888/api/communications';

  constructor(private http: HttpClient) {}

  getAll(): Observable<Communication[]> {
    return this.http.get<Communication[]>(this.apiUrl);
  }

  getById(id: number): Observable<Communication> {
    return this.http.get<Communication>(`${this.apiUrl}/${id}`);
  }

  getByType(type: CommunicationType): Observable<Communication[]> {
    return this.http.get<Communication[]>(`${this.apiUrl}/by-type/${type}`);
  }

  getUnread(): Observable<Communication[]> {
    return this.http.get<Communication[]>(`${this.apiUrl}/unread`);
  }

  create(request: CommunicationRequest): Observable<Communication> {
    return this.http.post<Communication>(this.apiUrl, request);
  }

  update(id: number, request: CommunicationRequest): Observable<Communication> {
    return this.http.put<Communication>(`${this.apiUrl}/${id}`, request);
  }

  markAsRead(id: number): Observable<Communication> {
    return this.http.patch<Communication>(`${this.apiUrl}/${id}/read`, {});
  }

  delete(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}

