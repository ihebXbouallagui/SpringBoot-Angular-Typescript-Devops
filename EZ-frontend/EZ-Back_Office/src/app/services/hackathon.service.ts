import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})

export class HackathonService {

  private apiUrl = "http://localhost:8888/hackathons";

  constructor(private http: HttpClient){}

  getAll(): Observable<any[]> {
    console.log('📞 getAll() called - Fetching from:', `${this.apiUrl}/all`);
    return this.http.get<any[]>(`${this.apiUrl}/all`);
  }
  create(hackathon: any): Observable<any>{
    return this.http.post(`${this.apiUrl}/createHackathon`,hackathon);
  }
  update(id:number , hackathon:any):Observable<any>{
    return this.http.put(`${this.apiUrl}/${id}`,hackathon);
  }
  delete(id:number):Observable<any>{
    return this.http.delete(`${this.apiUrl}/${id}`);
  }
  getById(id:number):Observable<any>{
    return this.http.get(`${this.apiUrl}/${id}`);
  }
}
