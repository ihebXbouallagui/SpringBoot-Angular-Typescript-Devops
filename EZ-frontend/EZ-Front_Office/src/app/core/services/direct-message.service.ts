import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface DirectMessage {
  idMessage?: number;
  senderId: number;
  receiverId: number;
  messageText: string;
  sentAt?: string;
  readAt?: string;
  isRead?: boolean;
  senderName: string;
  receiverName: string;
}

@Injectable({
  providedIn: 'root'
})
export class DirectMessageService {
  private readonly apiUrl = 'http://localhost:8888/api/messages';

  constructor(private http: HttpClient) {}

  sendMessage(senderId: number, receiverId: number, messageText: string, senderName: string, receiverName: string): Observable<DirectMessage> {
    const params = new HttpParams()
      .set('senderId', senderId.toString())
      .set('receiverId', receiverId.toString())
      .set('messageText', messageText)
      .set('senderName', senderName)
      .set('receiverName', receiverName);
    
    return this.http.post<DirectMessage>(`${this.apiUrl}/send`, {}, { params });
  }

  getConversation(userId1: number, userId2: number): Observable<DirectMessage[]> {
    const params = new HttpParams()
      .set('userId1', userId1.toString())
      .set('userId2', userId2.toString());
    
    return this.http.get<DirectMessage[]>(`${this.apiUrl}/conversation`, { params });
  }

  getReceivedMessages(userId: number): Observable<DirectMessage[]> {
    return this.http.get<DirectMessage[]>(`${this.apiUrl}/received/${userId}`);
  }

  getSentMessages(userId: number): Observable<DirectMessage[]> {
    return this.http.get<DirectMessage[]>(`${this.apiUrl}/sent/${userId}`);
  }

  getUnreadMessages(userId: number): Observable<DirectMessage[]> {
    return this.http.get<DirectMessage[]>(`${this.apiUrl}/unread/${userId}`);
  }

  countUnreadMessages(userId: number): Observable<{ unreadCount: number }> {
    return this.http.get<{ unreadCount: number }>(`${this.apiUrl}/unread-count/${userId}`);
  }

  markAsRead(messageId: number): Observable<DirectMessage> {
    return this.http.put<DirectMessage>(`${this.apiUrl}/${messageId}/read`, {});
  }

  deleteMessage(messageId: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${messageId}`);
  }
}

