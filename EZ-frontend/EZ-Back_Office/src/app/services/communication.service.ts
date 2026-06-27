import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class CommunicationService {
  private apiUrl = 'http://localhost:8888/api/communications';

  constructor(private http: HttpClient) {}

  getAllCommunications(): Observable<any[]> {
    return this.http.get<any[]>(this.apiUrl);
  }

  getCommunicationById(id: number): Observable<any> {
    return this.http.get<any>(`${this.apiUrl}/${id}`);
  }

  createCommunication(communication: any): Observable<any> {
    return this.http.post<any>(this.apiUrl, communication);
  }

  updateCommunication(id: number, communication: any): Observable<any> {
    return this.http.put<any>(`${this.apiUrl}/${id}`, communication);
  }

  deleteCommunication(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}
