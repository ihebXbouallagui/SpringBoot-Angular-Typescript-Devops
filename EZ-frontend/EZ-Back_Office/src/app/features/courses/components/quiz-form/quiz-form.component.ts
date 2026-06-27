// src/app/features/courses/components/quiz-form/quiz-form.component.ts
import { Component, EventEmitter, Input, Output, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { QuizService } from '../../services/quiz.service';
import { Quiz, Question } from '../../models/quiz';

@Component({
  selector: 'app-quiz-form',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './quiz-form.component.html',
  styleUrls: ['./quiz-form.component.scss']
})
export class QuizFormComponent implements OnInit {
  @Input() moduleId!: number;
  @Input() quiz: Quiz | null = null;
  @Input() isEditing = false;
  @Output() close = new EventEmitter<void>();

  quizForm: Quiz = {
    title: '',
    description: '',
    passingScore: 50,
    maxAttempts: 3,
    isPublished: false,
    moduleId: 0,
    questions: []
  };

  currentStep: 'info' | 'questions' = 'info';
  isLoading = false;
  error: string | null = null;

  questionTypes = [
    { value: 'SINGLE_CHOICE', label: 'Choix unique' },
    { value: 'MULTIPLE_CHOICE', label: 'Choix multiples' },
    { value: 'TRUE_FALSE', label: 'Vrai/Faux' }
  ];

  constructor(private quizService: QuizService) {}

  ngOnInit(): void {
    if (this.quiz) {
      this.quizForm = { ...this.quiz };
      this.quizForm.moduleId = this.moduleId;
    } else {
      this.quizForm.moduleId = this.moduleId;
      this.addQuestion();
    }
  }

  nextStep(): void {
    if (this.isInfoValid()) {
      this.currentStep = 'questions';
    }
  }

  prevStep(): void {
    this.currentStep = 'info';
  }

  isInfoValid(): boolean {
    return !!(this.quizForm.title && this.quizForm.description && this.quizForm.passingScore);
  }

  addQuestion(): void {
    const newQuestion: Question = {
      text: '',
      type: 'SINGLE_CHOICE',
      points: 1,
      orderIndex: (this.quizForm.questions?.length || 0) + 1,
      choices: [
        { text: '', isCorrect: false },
        { text: '', isCorrect: false }
      ]
    };
    
    if (!this.quizForm.questions) {
      this.quizForm.questions = [];
    }
    this.quizForm.questions.push(newQuestion);
  }

  removeQuestion(index: number): void {
    this.quizForm.questions?.splice(index, 1);
    this.quizForm.questions?.forEach((q, i) => q.orderIndex = i + 1);
  }

  addChoice(question: Question): void {
    if (!question.choices) {
      question.choices = [];
    }
    question.choices.push({ text: '', isCorrect: false });
  }

  removeChoice(question: Question, choiceIndex: number): void {
    question.choices.splice(choiceIndex, 1);
  }

  onQuestionTypeChange(question: Question): void {
    if (question.type === 'TRUE_FALSE') {
      question.choices = [
        { text: 'Vrai', isCorrect: false },
        { text: 'Faux', isCorrect: false }
      ];
    }
  }

  isQuizValid(): boolean {
    if (!this.quizForm.questions || this.quizForm.questions.length === 0) {
      return false;
    }

    for (const question of this.quizForm.questions) {
      if (!question.text) return false;
      if (!question.choices || question.choices.length < 2) return false;
      
      const hasCorrect = question.choices.some(c => c.isCorrect);
      if (!hasCorrect) return false;

      for (const choice of question.choices) {
        if (!choice.text) return false;
      }
    }
    return true;
  }

  // ============ MÉTHODE MODIFIÉE ============
  saveQuiz(): void {
    if (!this.isQuizValid()) {
      this.error = 'Veuillez remplir toutes les questions correctement';
      return;
    }

    this.isLoading = true;
    this.error = null;

    if (this.isEditing && this.quiz?.id) {
      // Mode édition - mettre à jour le quiz
      this.updateExistingQuiz();
    } else {
      // Mode création - créer d'abord le quiz, puis les questions
      this.createNewQuiz();
    }
  }

  // Nouvelle méthode pour créer un quiz
  private createNewQuiz(): void {
    // 1. Créer le quiz SANS les questions
    const quizToCreate = {
      title: this.quizForm.title,
      description: this.quizForm.description,
      passingScore: this.quizForm.passingScore,
      maxAttempts: this.quizForm.maxAttempts,
      timeLimit: this.quizForm.timeLimit,
      isPublished: this.quizForm.isPublished,
      moduleId: this.moduleId
    };

    console.log('Creating quiz:', quizToCreate);

    this.quizService.createQuiz(this.moduleId, quizToCreate).subscribe({
      next: (createdQuiz) => {
        console.log('Quiz created:', createdQuiz);
        
        // 2. Ajouter les questions une par une
        if (createdQuiz.id && this.quizForm.questions && this.quizForm.questions.length > 0) {
          this.addQuestionsToQuiz(createdQuiz.id, this.quizForm.questions, 0);
        } else {
          this.isLoading = false;
          this.close.emit();
        }
      },
      error: (err) => {
        console.error('Erreur création quiz:', err);
        this.error = 'Erreur lors de la création du quiz';
        this.isLoading = false;
      }
    });
  }

  // Nouvelle méthode pour mettre à jour un quiz existant
  private updateExistingQuiz(): void {
    if (!this.quiz?.id) return;

    // Mettre à jour le quiz
    this.quizService.updateQuiz(this.quiz.id, this.quizForm).subscribe({
      next: () => {
        // Note: La gestion des questions en mode édition est plus complexe
        // Pour l'instant, on ferme simplement et on recharge
        this.isLoading = false;
        this.close.emit();
      },
      error: (err) => {
        console.error('Erreur mise à jour:', err);
        this.error = 'Erreur lors de la mise à jour';
        this.isLoading = false;
      }
    });
  }

  // Nouvelle méthode pour ajouter les questions séquentiellement
  private addQuestionsToQuiz(quizId: number, questions: Question[], index: number): void {
    if (index >= questions.length) {
      // Toutes les questions ont été ajoutées
      console.log('All questions added successfully');
      this.isLoading = false;
      this.close.emit();
      return;
    }

    const question = questions[index];
    console.log(`Adding question ${index + 1}/${questions.length}:`, question);

    this.quizService.addQuestion(quizId, question).subscribe({
      next: (addedQuestion) => {
        console.log(`Question ${index + 1} added:`, addedQuestion);
        // Passer à la question suivante
        this.addQuestionsToQuiz(quizId, questions, index + 1);
      },
      error: (err) => {
        console.error(`Erreur ajout question ${index + 1}:`, err);
        this.error = `Erreur lors de l'ajout de la question ${index + 1}`;
        this.isLoading = false;
      }
    });
  }

  cancel(): void {
    this.close.emit();
  }
}
