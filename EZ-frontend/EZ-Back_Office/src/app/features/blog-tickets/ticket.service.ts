import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Ticket } from './ticket.model';
import { TicketPriority, TicketStatus, TicketType } from './ticket.enums';
import { TicketComment } from './ticket-comment.model';


@Injectable({
  providedIn: 'root',
})
export class TicketService {
  // ✅ API Gateway base
  private readonly GATEWAY_URL = 'http://localhost:8888/api';
  private readonly BASE = `${this.GATEWAY_URL}/ticket-service/api/tickets`;

  constructor(private http: HttpClient) {}

  // ---------------- Tickets ----------------

  getAllTickets(): Observable<Ticket[]> {
    return this.http.get<Ticket[]>(this.BASE);
  }

  getTicketById(id: number): Observable<Ticket> {
    return this.http.get<Ticket>(`${this.BASE}/${id}`);
  }

  createTicket(payload: {
    title: string;
    description: string;
    ticketType: TicketType;
    createdById: number;
  }): Observable<any> {
    return this.http.post(`${this.BASE}`, payload);
  }

  updateTicket(id: number, payload: Partial<Ticket>): Observable<any> {
    return this.http.put(`${this.BASE}/${id}`, payload);
  }

  deleteTicket(id: number): Observable<void> {
    return this.http.delete<void>(`${this.BASE}/${id}`);
  }

  // Filters (your controller endpoints)
  getTicketsCreatedBy(createdById: number): Observable<Ticket[]> {
    return this.http.get<Ticket[]>(`${this.BASE}/created-by/${createdById}`);
  }

  getTicketsAssignedTo(assignedToId: number): Observable<Ticket[]> {
    return this.http.get<Ticket[]>(`${this.BASE}/assigned-to/${assignedToId}`);
  }

  getTicketsByStatus(status: TicketStatus): Observable<Ticket[]> {
    return this.http.get<Ticket[]>(`${this.BASE}/status/${status}`);
  }

  // ---------------- Responses (Comments) ----------------

  addResponse(ticketId: number, payload: {
    authorId: number;
    message: string;
    newStatus?: TicketStatus;
  }): Observable<TicketComment> {
    return this.http.post<TicketComment>(`${this.BASE}/${ticketId}/responses`, payload);
  }

  getResponsesByTicket(ticketId: number): Observable<TicketComment[]> {
    return this.http.get<TicketComment[]>(`${this.BASE}/${ticketId}/responses`);
  }

  getResponse(ticketId: number, responseId: number): Observable<TicketComment> {
    return this.http.get<TicketComment>(`${this.BASE}/${ticketId}/responses/${responseId}`);
  }

  updateResponse(ticketId: number, responseId: number, payload: {
    authorId?: number;
    message?: string;
    newStatus?: TicketStatus;
  }): Observable<TicketComment> {
    return this.http.put<TicketComment>(`${this.BASE}/${ticketId}/responses/${responseId}`, payload);
  }

  deleteResponse(ticketId: number, responseId: number): Observable<void> {
    return this.http.delete<void>(`${this.BASE}/${ticketId}/responses/${responseId}`);
  }
}
