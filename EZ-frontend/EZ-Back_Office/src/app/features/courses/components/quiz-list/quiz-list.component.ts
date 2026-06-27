// src/app/features/courses/components/quiz-list/quiz-list.component.ts
import { Component, Input, OnInit, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';
import { QuizService } from '../../services/quiz.service';
import { Quiz } from '../../models/quiz';
import { QuizFormComponent } from '../quiz-form/quiz-form.component';



@Component({
  selector: 'app-quiz-list',
  standalone: true,
  imports: [CommonModule, QuizFormComponent],
  templateUrl: './quiz-list.component.html',
  styleUrls: ['./quiz-list.component.scss']
})
export class QuizListComponent implements OnInit {
  @Input() moduleId!: number;
  @Input() moduleTitle!: string;
  @Output() close = new EventEmitter<void>();

  quizzes: Quiz[] = [];
  isLoading = false;
  error: string | null = null;

  showQuizForm = false;
  selectedQuiz: Quiz | null = null;
  isEditing = false;

  constructor(private quizService: QuizService) {}

  ngOnInit(): void {
    this.loadQuizzes();
  }

  loadQuizzes(): void {
    this.isLoading = true;
    this.quizService.getQuizzesByModule(this.moduleId).subscribe({
      next: (data) => {
        this.quizzes = data;
        this.isLoading = false;
      },
      error: (err) => {
        console.error('Erreur chargement quiz:', err);
        this.error = 'Impossible de charger les quiz';
        this.isLoading = false;
      }
    });
  }

  openCreateQuizModal(): void {
    this.selectedQuiz = null;
    this.isEditing = false;
    this.showQuizForm = true;
  }

  openEditQuizModal(quiz: Quiz): void {
    this.selectedQuiz = quiz;
    this.isEditing = true;
    this.showQuizForm = true;
  }

  closeQuizForm(): void {
    this.showQuizForm = false;
    this.selectedQuiz = null;
    this.loadQuizzes();
  }

  deleteQuiz(id: number): void {
    if (confirm('Êtes-vous sûr de vouloir supprimer ce quiz ?')) {
      this.quizService.deleteQuiz(id).subscribe({
        next: () => {
          this.loadQuizzes();
        },
        error: (err) => {
          console.error('Erreur suppression:', err);
          alert('Erreur lors de la suppression');
        }
      });
    }
  }

  publishQuiz(id: number): void {
    this.quizService.publishQuiz(id).subscribe({
      next: () => {
        this.loadQuizzes();
      },
      error: (err) => {
        console.error('Erreur publication:', err);
        alert('Erreur lors de la publication');
      }
    });
  }

  closeModal(): void {
    this.close.emit();
  }

  getTotalQuestions(quiz: Quiz): number {
    return quiz.questions?.length || 0;
  }

  getStatusClass(quiz: Quiz): string {
    return quiz.isPublished ? 'published' : 'draft';
  }

  getStatusText(quiz: Quiz): string {
    return quiz.isPublished ? 'Publié' : 'Brouillon';
  }
}
