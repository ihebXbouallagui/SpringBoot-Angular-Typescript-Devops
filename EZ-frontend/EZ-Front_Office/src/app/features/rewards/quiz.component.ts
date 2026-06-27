import { Component, OnInit } from '@angular/core';
import { HttpClient, HttpClientModule } from '@angular/common/http';
import { catchError, of } from 'rxjs';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { UserService } from '../../core/services/user.service';
import { ActivatedRoute, Router } from '@angular/router';

@Component({
  selector: 'app-quiz',
  standalone: true,
  templateUrl: './quiz.component.html',
  styleUrls: ['./quiz.component.scss'],
  imports: [CommonModule, HttpClientModule, FormsModule]
})
export class QuizComponent implements OnInit {

  quiz: any;
  answers: any = {};
  result: any;

  numericUserId: number | null = null;
  quizId!: number;

  message: string = '';
  messageType: 'success' | 'error' | 'warning' = 'success';

  constructor(
    private http: HttpClient,
    private userService: UserService,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.quizId = Number(this.route.snapshot.paramMap.get('id'));

    this.userService.getCurrentUser().subscribe((user) => {
      if (user) {
        this.numericUserId = user.id || (user as any).idUser;
        this.loadQuiz();
      }
    });
  }

  loadQuiz() {
    this.http.get(`http://localhost:8888/api/rewards/quizzes/${this.quizId}`)
      .pipe(catchError(err => {
        console.error('Failed to load quiz:', err);
        return of(null);
      }))
      .subscribe((res: any) => {
        if (res) {
          this.quiz = res;
          res.questions.forEach((q: any) => this.answers[q.id] = '');
        }
      });
  }

  submitQuiz() {
    if (!this.numericUserId) {
      alert("Utilisateur non chargé, impossible de soumettre le quiz !");
      return;
    }

    this.http.post(
      `http://localhost:8888/api/rewards/quizzes/${this.quizId}/submit?userId=${this.numericUserId}`,
      this.answers
    ).subscribe({
      next: (res: any) => {
        this.result = res;
        if (res.passed) {
          this.message = "🎉 Félicitations ! Quiz réussi. Redirection...";
          this.messageType = 'success';
          setTimeout(() => {
            this.router.navigate(['/rewards']);
          }, 2000);
        } else {
          this.message = "❌ Échec du quiz. " + (res.message || "Réessayez !");
          this.messageType = 'error';
        }
      },
      error: err => {
        console.error('Error submitting quiz:', err);
        this.message = "⚠️ Échec de la soumission du quiz.";
        this.messageType = 'warning';
      }
    });
  }
}

