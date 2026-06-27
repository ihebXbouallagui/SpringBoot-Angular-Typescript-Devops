// src/app/features/courses/services/quiz.service.ts
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Quiz, Question } from '../models/quiz';

@Injectable({
  providedIn: 'root'
})
export class QuizService {
  private apiUrl = 'http://localhost:8888/api';

  constructor(private http: HttpClient) {}

  // ============ GESTION DES QUIZ ============

  getQuizzesByModule(moduleId: number): Observable<Quiz[]> {
    return this.http.get<Quiz[]>(`${this.apiUrl}/quizzes/module/${moduleId}`);
  }

  getQuizById(id: number): Observable<Quiz> {
    return this.http.get<Quiz>(`${this.apiUrl}/quizzes/${id}`);
  }

  createQuiz(moduleId: number, quiz: Quiz): Observable<Quiz> {
    return this.http.post<Quiz>(`${this.apiUrl}/quizzes/module/${moduleId}`, quiz);
  }

  updateQuiz(id: number, quiz: Quiz): Observable<Quiz> {
    return this.http.put<Quiz>(`${this.apiUrl}/quizzes/${id}`, quiz);
  }

  deleteQuiz(id: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/quizzes/${id}`);
  }

  publishQuiz(id: number): Observable<Quiz> {
    return this.http.put<Quiz>(`${this.apiUrl}/quizzes/${id}/publish`, {});
  }

  // ============ GESTION DES QUESTIONS ============

  addQuestion(quizId: number, question: Question): Observable<Question> {
    return this.http.post<Question>(`${this.apiUrl}/quizzes/${quizId}/questions`, question);
  }

  deleteQuestion(questionId: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}/quizzes/questions/${questionId}`);
  }

  // ============ STATISTIQUES ============

  getQuizStatistics(quizId: number): Observable<any> {
    return this.http.get(`${this.apiUrl}/quizzes/${quizId}/statistics`);
  }
}
