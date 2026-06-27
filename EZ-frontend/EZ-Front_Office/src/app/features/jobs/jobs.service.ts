import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Company {
  idCompany?: number;
  nameCompany?: string;
  cityCompany?: string;
  locationCompany?: string;
  latitude?: number;
  longitude?: number;
  emailCompany?: string;
}

export interface JobOffer {
  idJoboffer?: number;
  nameJoboffer?: string;
  descriptionOffer?: string;
  contratTypeoffer?: string;
  offerSalary?: string;
  offerDate?: Date;
  deadlineOffer?: Date;
  skillsOffer?: string;
  postulationNumber?: number;
  offerStatus?: string;
  company?: Company;
}

@Injectable({
  providedIn: 'root'
})
export class JobsService {
  private apiUrl = 'http://localhost:8888/joboffer-service/joboffer';

  constructor(private http: HttpClient) {}

  getAllJobs(): Observable<JobOffer[]> {
    return this.http.get<JobOffer[]>(`${this.apiUrl}/all`);
  }

  getJobById(id: number): Observable<JobOffer> {
    return this.http.get<JobOffer>(`${this.apiUrl}/${id}`);
  }
}

