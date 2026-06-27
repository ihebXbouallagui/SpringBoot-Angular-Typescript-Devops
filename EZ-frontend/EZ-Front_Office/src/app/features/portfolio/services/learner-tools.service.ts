import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { 
  PersonalNoteDto, NoteCreateDto, 
  CertificateRatingDto, RatingUpdateDto, 
  TodoDto, TodoCreateDto, TodoUpdateDto 
} from '../models/learner-tools.models';

@Injectable({
  providedIn: 'root'
})
export class LearnerToolsService {
  
  private apiUrl = 'http://localhost:8888/api/portfolio/learner'; // Configurable usually

  constructor(private http: HttpClient) {}

  // --- Notes ---
  getNotes(learnerId: number, portfolioId: number): Observable<PersonalNoteDto[]> {
    return this.http.get<PersonalNoteDto[]>(`${this.apiUrl}/${learnerId}/tools/notes/${portfolioId}`);
  }

  addNote(learnerId: number, portfolioId: number, dto: NoteCreateDto): Observable<PersonalNoteDto> {
    return this.http.post<PersonalNoteDto>(`${this.apiUrl}/${learnerId}/tools/notes/${portfolioId}`, dto);
  }

  updateNote(learnerId: number, noteId: number, dto: NoteCreateDto): Observable<PersonalNoteDto> {
    return this.http.put<PersonalNoteDto>(`${this.apiUrl}/${learnerId}/tools/notes/${noteId}`, dto);
  }

  deleteNote(learnerId: number, noteId: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${learnerId}/tools/notes/${noteId}`);
  }

  // --- Ratings ---
  getRating(learnerId: number, portfolioId: number): Observable<CertificateRatingDto | null> {
    return this.http.get<CertificateRatingDto>(`${this.apiUrl}/${learnerId}/tools/ratings/${portfolioId}`);
  }

  saveOrUpdateRating(learnerId: number, portfolioId: number, dto: RatingUpdateDto): Observable<CertificateRatingDto> {
    return this.http.put<CertificateRatingDto>(`${this.apiUrl}/${learnerId}/tools/ratings/${portfolioId}`, dto);
  }

  deleteRating(learnerId: number, portfolioId: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${learnerId}/tools/ratings/${portfolioId}`);
  }

  // --- Todos ---
  getTodos(learnerId: number): Observable<TodoDto[]> {
    return this.http.get<TodoDto[]>(`${this.apiUrl}/${learnerId}/tools/todos`);
  }

  addTodo(learnerId: number, dto: TodoCreateDto): Observable<TodoDto> {
    return this.http.post<TodoDto>(`${this.apiUrl}/${learnerId}/tools/todos`, dto);
  }

  updateTodo(learnerId: number, todoId: number, dto: TodoUpdateDto): Observable<TodoDto> {
    return this.http.put<TodoDto>(`${this.apiUrl}/${learnerId}/tools/todos/${todoId}`, dto);
  }

  deleteTodo(learnerId: number, todoId: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/${learnerId}/tools/todos/${todoId}`);
  }
}

