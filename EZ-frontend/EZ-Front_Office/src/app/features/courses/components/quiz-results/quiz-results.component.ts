// src/app/features/courses/components/quiz-results/quiz-results.component.ts
import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { QuizResult, Quiz } from '../../models/quiz';

@Component({
  selector: 'app-quiz-results',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './quiz-results.component.html',
  styleUrls: ['./quiz-results.component.scss']
})
export class QuizResultsComponent {
  @Input() result!: QuizResult;
  @Input() quiz!: Quiz;
  @Output() close = new EventEmitter<void>();
  @Output() retry = new EventEmitter<void>();

  getScoreColor(): string {
    if (this.result.passed) return '#10b981';
    if (this.result.score >= 50) return '#f59e0b';
    return '#ef4444';
  }

  getScoreMessage(): string {
    if (this.result.passed) {
      return 'Félicitations ! Vous avez réussi le quiz.';
    } else if (this.result.attemptNumber < this.result.maxAttempts) {
      return `Vous n'avez pas atteint le score requis. Il vous reste ${this.result.maxAttempts - this.result.attemptNumber} tentative(s).`;
    } else {
      return 'Vous avez atteint le nombre maximum de tentatives.';
    }
  }

  retryQuiz(): void {
    this.retry.emit();
  }

  closeModal(): void {
    this.close.emit();
  }
}
