import { Component, Input, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { AvisService } from '../../services/avis.service';
import { AuthService } from '../../../../core/services/auth.service';
import { Avis } from '../../models/avis.model';

@Component({
  selector: 'app-reviews',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './reviews.component.html',
  styleUrls: ['./reviews.component.scss']
})
export class ReviewsComponent implements OnInit {
  @Input() formationId!: number;
  @Input() userEmail: string = '';
  
  Math = Math;
  
  reviews: Avis[] = [];
  averageRating: number = 0;
  isCollapsed: boolean = true;
  
  toggleCollapse(): void {
    this.isCollapsed = !this.isCollapsed;
  }
  
  newReview: Avis = {
    formationId: 0,
    studentEmail: '',
    studentName: '',
    rating: 5,
    comment: ''
  };
  
  isSubmitting = false;
  successMessage = '';
  errorMessage = '';

  constructor(
    private avisService: AvisService,
    private authService: AuthService
  ) {}

  ngOnInit(): void {
    if (!this.userEmail) {
      this.userEmail = this.authService.getUserEmail() || '';
      if (!this.userEmail) console.warn('ReviewsComponent initialized without email!');
    }
    if (this.formationId) {
      this.loadReviews();
      this.loadAverage();
      this.newReview.formationId = this.formationId;
      this.newReview.studentEmail = this.authService.getUserEmail();
    }
  }

  loadReviews(): void {
    this.avisService.getReviewsByFormation(this.formationId).subscribe({
      next: (data) => this.reviews = data,
      error: (err) => console.error('Error loading reviews:', err)
    });
  }

  loadAverage(): void {
    this.avisService.getAverageRating(this.formationId).subscribe({
      next: (data) => this.averageRating = data,
      error: (err) => console.error('Error loading average rating:', err)
    });
  }

  setRating(stars: number): void {
    this.newReview.rating = stars;
  }

  submitReview(): void {
    // Force set email and formationId from inputs before submission
    this.newReview.studentEmail = this.userEmail || this.authService.getUserEmail() || '';
    this.newReview.formationId = this.formationId;

    console.log('Tentative d\'envoi d\'avis:', this.newReview);

    if (!this.newReview.studentName || !this.newReview.comment || !this.newReview.studentEmail) {
      this.errorMessage = 'Veuillez remplir tous les champs (Nom, Commentaire et vérifiez votre session)';
      return;
    }

    this.isSubmitting = true;
    this.errorMessage = '';
    this.successMessage = '';

    this.avisService.addReview(this.newReview).subscribe({
      next: (res) => {
        this.successMessage = 'Avis ajouté avec succès !';
        this.reviews.unshift(res);
        this.loadAverage();
        this.resetForm();
        this.isSubmitting = false;
      },
      error: (err) => {
        this.errorMessage = 'Erreur lors de l’envoi de l’avis. Assurez-vous d’être inscrit au cours.';
        this.isSubmitting = false;
        console.error(err);
      }
    });
  }

  resetForm(): void {
    this.newReview = {
      formationId: this.formationId,
      studentEmail: this.authService.getUserEmail(),
      studentName: '',
      rating: 5,
      comment: ''
    };
  }

  getStars(rating: number): number[] {
    return Array(rating).fill(0);
  }

  getEmptyStars(rating: number): number[] {
    return Array(5 - rating).fill(0);
  }

  onLike(review: Avis): void {
    if (review.id) {
      this.avisService.likeReview(review.id).subscribe({
        next: (updatedReview) => {
          review.likes = updatedReview.likes;
        },
        error: (err) => console.error('Error liking review:', err)
      });
    }
  }

  onDislike(review: Avis): void {
    if (review.id) {
      this.avisService.dislikeReview(review.id).subscribe({
        next: (updatedReview) => {
          review.dislikes = updatedReview.dislikes;
        },
        error: (err) => console.error('Error disliking review:', err)
      });
    }
  }

  replyingToId: number | null = null;
  tempReply: string = '';

  onReply(review: Avis): void {
    this.replyingToId = review.id || null;
    this.tempReply = review.reponse || '';
  }

  cancelReply(): void {
    this.replyingToId = null;
    this.tempReply = '';
  }

  submitReply(review: Avis): void {
    if (review.id && this.tempReply.trim()) {
      this.avisService.replyToReview(review.id, this.tempReply).subscribe({
        next: (updatedReview) => {
          review.reponse = updatedReview.reponse;
          this.cancelReply();
        },
        error: (err) => console.error('Error replying to review:', err)
      });
    }
  }
}
