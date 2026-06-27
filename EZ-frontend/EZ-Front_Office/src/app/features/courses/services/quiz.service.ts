// src/app/features/courses/services/quiz.service.ts
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';
import { Quiz, QuizSubmission, QuizResult } from '../models/quiz';

@Injectable({
  providedIn: 'root'
})
export class QuizService {
  private apiUrl = 'http://localhost:8888/api';

  constructor(private http: HttpClient) {}

  // ============ VERSION CORRIGÉE AVEC FILTRAGE ============
  getPublishedQuizzesByModule(moduleId: number): Observable<Quiz[]> {
    console.log(`📡 Appel API pour module ${moduleId}`);
    
    return this.http.get<Quiz[]>(`${this.apiUrl}/quizzes/module/${moduleId}`).pipe(
      map(quizzes => {
        console.log(`📦 Quiz bruts pour module ${moduleId}:`, quizzes);
        
        // Filtrer pour ne garder que les quiz publiés
        const published = quizzes.filter(q => q.isPublished === true);
        console.log(`✅ Quiz publiés pour module ${moduleId}:`, published);
        
        // Vérifier que chaque quiz a bien un tableau questions
        const validQuizzes = published.map(quiz => ({
          ...quiz,
          questions: quiz.questions || []
        }));
        
        return validQuizzes;
      })
    );
  }

  // ============ VERSION CORRIGÉE POUR getQuizById ============
  getQuizById(id: number): Observable<Quiz> {
    console.log(`📡 Chargement du quiz ${id}...`);
    
    // Utiliser l'endpoint standard au lieu de /take
    return this.http.get<Quiz>(`${this.apiUrl}/quizzes/${id}`).pipe(
      map(quiz => {
        console.log('✅ Quiz chargé:', quiz);
        
        // S'assurer que questions existe
        if (quiz.questions) {
          // Optionnel: Enlever les bonnes réponses pour le front office
          quiz.questions.forEach(q => {
            if (q.choices) {
              q.choices.forEach(c => {
                // Ne pas envoyer isCorrect au client
                // (c.isCorrect = undefined)
              });
            }
          });
        }
        
        return quiz;
      })
    );
  }

  // Soumettre un quiz
  submitQuiz(submission: QuizSubmission): Observable<QuizResult> {
    console.log('📡 Soumission du quiz:', submission);
    return this.http.post<QuizResult>(`${this.apiUrl}/quiz-attempts/submit`, submission);
  }

  // Récupérer la dernière tentative d'un utilisateur
  getLastAttempt(userId: number, quizId: number): Observable<QuizResult> {
    return this.http.get<QuizResult>(`${this.apiUrl}/quiz-attempts/last/${userId}/${quizId}`);
  }
}

