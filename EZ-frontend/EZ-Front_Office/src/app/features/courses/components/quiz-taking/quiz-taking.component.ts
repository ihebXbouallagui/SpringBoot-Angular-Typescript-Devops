// src/app/features/courses/components/quiz-taking/quiz-taking.component.ts
import { Component, EventEmitter, Input, Output, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { QuizService } from '../../services/quiz.service';
import { Quiz, Question, QuizSubmission, QuizResult } from '../../models/quiz';
import { QuizResultsComponent } from '../quiz-results/quiz-results.component';

@Component({
  selector: 'app-quiz-taking',
  standalone: true,
  imports: [CommonModule, FormsModule, QuizResultsComponent],
  templateUrl: './quiz-taking.component.html',
  styleUrls: ['./quiz-taking.component.scss']
})
export class QuizTakingComponent implements OnInit {
  @Input() quiz!: Quiz;
  @Input() userId: number = 1;
  @Output() close = new EventEmitter<void>();

  currentQuestionIndex = 0;
  answers: { [key: number]: number } = {};
  questions: Question[] = [];
  
  timeRemaining?: number;
  timerInterval: any;
  
  showResults = false;
  quizResult: QuizResult | null = null;
  
  isLoading = false;
  error: string | null = null;
  
  // ============ NOUVELLE PROPRIÉTÉ ============
  timeExpired = false;

  constructor(private quizService: QuizService) {}

  ngOnInit(): void {
    this.loadQuiz();
  }

  loadQuiz(): void {
    this.isLoading = true;
    this.quizService.getQuizById(this.quiz.id).subscribe({
      next: (quiz) => {
        this.questions = quiz.questions || [];
        this.initializeAnswers();
        
        if (quiz.timeLimit) {
          this.startTimer(quiz.timeLimit * 60);
        }
        
        this.isLoading = false;
      },
      error: (err) => {
        console.error('Erreur chargement quiz:', err);
        this.error = 'Impossible de charger le quiz';
        this.isLoading = false;
      }
    });
  }

  initializeAnswers(): void {
    this.questions.forEach(q => {
      this.answers[q.id] = -1;
    });
  }

  // ============ MÉTHODE MODIFIÉE ============
  startTimer(seconds: number): void {
    this.timeRemaining = seconds;
    this.timerInterval = setInterval(() => {
      if (this.timeRemaining && this.timeRemaining > 0) {
        this.timeRemaining--;
        
        // Quand il reste 10 secondes, le style warning est activé
      } else {
        // Temps écoulé
        this.timeExpired = true;
        this.submitQuiz(); // Soumettre automatiquement
      }
    }, 1000);
  }

  get currentQuestion(): Question {
    return this.questions[this.currentQuestionIndex];
  }

  selectAnswer(questionId: number, choiceId: number): void {
    console.log('✅ Sélection:', { 
      questionId, 
      choiceId, 
      type: this.currentQuestion.type,
      questionText: this.currentQuestion.text
    });
    
    this.answers[questionId] = choiceId;
    console.log('📊 Réponses actuelles:', this.answers);
  }

  nextQuestion(): void {
    if (this.currentQuestionIndex < this.questions.length - 1) {
      this.currentQuestionIndex++;
    }
  }

  previousQuestion(): void {
    if (this.currentQuestionIndex > 0) {
      this.currentQuestionIndex--;
    }
  }

  isLastQuestion(): boolean {
    return this.currentQuestionIndex === this.questions.length - 1;
  }

  hasAnsweredCurrent(): boolean {
    return this.answers[this.currentQuestion.id] !== -1;
  }

  getProgressPercentage(): number {
    const answered = Object.values(this.answers).filter(a => a !== -1).length;
    return (answered / this.questions.length) * 100;
  }

  submitQuiz(): void {
    if (this.timerInterval) {
      clearInterval(this.timerInterval);
    }

    // Vérifier que toutes les questions ont une réponse
    const unanswered = Object.values(this.answers).filter(a => a === -1).length;
    if (unanswered > 0 && !this.timeExpired) {  // Ne pas demander confirmation si temps écoulé
      if (!confirm(`Vous n'avez pas répondu à ${unanswered} question(s). Voulez-vous quand même soumettre ?`)) {
        return;
      }
    }

    this.isLoading = true;

    const submission: QuizSubmission = {
      quizId: this.quiz.id,
      userId: this.userId,
      answers: this.answers
    };

    this.quizService.submitQuiz(submission).subscribe({
      next: (result) => {
        this.quizResult = result;
        this.showResults = true;
        this.isLoading = false;
      },
      error: (err) => {
        console.error('Erreur soumission:', err);
        this.error = 'Erreur lors de la soumission du quiz';
        this.isLoading = false;
      }
    });
  }

  closeModal(): void {
    if (this.timerInterval) {
      clearInterval(this.timerInterval);
    }
    this.close.emit();
  }

  formatTime(seconds: number): string {
    const mins = Math.floor(seconds / 60);
    const secs = seconds % 60;
    return `${mins}:${secs < 10 ? '0' : ''}${secs}`;
  }

  getAnsweredCount(): number {
    return Object.values(this.answers).filter(a => a !== -1).length;
  }

  getChoiceLetter(index: number): string {
    return String.fromCharCode(65 + index);
  }
}
