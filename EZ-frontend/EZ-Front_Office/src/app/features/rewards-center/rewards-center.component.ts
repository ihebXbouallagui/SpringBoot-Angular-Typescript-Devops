import { Component, OnInit } from '@angular/core';
import { HttpClient, HttpClientModule } from '@angular/common/http';
import { CommonModule } from '@angular/common';
import { catchError, of } from 'rxjs';
import { Router } from '@angular/router';
import { UserService } from '../../core/services/user.service';

@Component({
  selector: 'app-rewards-center',
  standalone: true,
  templateUrl: './rewards-center.component.html',
  styleUrls: ['./rewards-center.component.scss'],
  imports: [CommonModule, HttpClientModule]
})
export class RewardsCenterComponent implements OnInit {

  quizzes: any[] = [];
  numericUserId: number | null = null;

  showModal: boolean = false;
  popupMessage: string = '';

  constructor(
    private http: HttpClient, 
    private router: Router,
    private userService: UserService
  ) {}

  ngOnInit(): void {
    this.loadUser();
  }

  loadUser() {
    this.userService.getCurrentUser().subscribe((user) => {
      if (user) {
        this.numericUserId = user.id || (user as any).idUser;
        this.loadQuizzes();
      }
    });
  }

  loadQuizzes() {
    const rewardsUrl = 'http://localhost:8888/api/rewards';
    this.http.get(`${rewardsUrl}/quizzes`)
      .pipe(catchError(err => {
        console.error('Erreur chargement quiz:', err);
        return of([]);
      }))
      .subscribe((res: any) => {
        this.quizzes = res;

        this.quizzes.forEach(q => {
          this.http.get<any>(
            `${rewardsUrl}/quizzes/${q.id}/status?userId=${this.numericUserId}`
          ).subscribe(status => {
            q.alreadyPassed = status.alreadyPassed;
          });
        });
      });
  }

  startQuiz(quiz: any) {
    if (quiz.alreadyPassed) {
      this.showPopup(
        "⚠️ Vous avez déjà réussi ce quiz et gagné la récompense. Essayez un autre quiz !"
      );
      return;
    }
    this.router.navigate(['/quiz', quiz.id]);
  }

  showPopup(message: string) {
    this.popupMessage = message;
    this.showModal = true;
  }

  closePopup() {
    this.showModal = false;
  }
}

