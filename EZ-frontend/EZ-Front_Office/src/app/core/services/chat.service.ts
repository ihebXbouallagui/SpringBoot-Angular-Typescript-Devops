import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export type Sender = 'USER' | 'BOT';

export interface ChatContent {
  idMessage?: number;
  idConversation?: number;
  senderMessage: Sender;
  messageText: string;
  timestamp?: string;
  sentAt?: string;
}

export interface ChatConversation {
  idConversation: number;
  idUser: number;
  title: string;
  startedAt: string;
  endedAt?: string;
  messages: ChatContent[];
}

@Injectable({
  providedIn: 'root'
})
export class ChatService {
  private readonly apiUrl = 'http://localhost:8888/api/chat/conversations';

  constructor(private http: HttpClient) {}

  startConversation(idUser: number): Observable<ChatConversation> {
    return this.http.post<ChatConversation>(`${this.apiUrl}?idUser=${idUser}`, {});
  }

  getConversationsByUser(idUser: number): Observable<ChatConversation[]> {
    return this.http.get<ChatConversation[]>(`${this.apiUrl}/user/${idUser}`);
  }

  getMessages(idConversation: number): Observable<ChatContent[]> {
    return this.http.get<ChatContent[]>(`${this.apiUrl}/${idConversation}/messages`);
  }

  addMessage(idConversation: number, messageText: string, sender: Sender): Observable<ChatContent> {
    const payload = {
      messageText,
      senderMessage: sender
    };
    return this.http.post<ChatContent>(`${this.apiUrl}/${idConversation}/messages`, payload);
  }

  deleteConversation(idConversation: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${idConversation}`);
  }
}

