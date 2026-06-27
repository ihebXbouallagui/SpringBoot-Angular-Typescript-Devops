import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AvisService, Avis } from '../../services/avis.service';
import { ActivatedRoute, Router } from '@angular/router';

import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-reviews-list',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="container-fluid py-4 min-vh-100 bg-light">
      <!-- Header Section -->
      <div class="d-flex justify-content-between align-items-center mb-5">
        <div class="d-flex align-items-center">
          <button (click)="goBack()" class="btn-back me-4">
             <i class="fas fa-chevron-left"></i>
          </button>
          <div>
            <h2 class="h3 fw-bold mb-1 text-dark">
              {{ formationId ? 'Avis pour la formation #' + formationId : 'Gestion des Avis & Notes' }}
            </h2>
            <p class="text-muted small mb-0">Consultez et répondez aux retours de vos étudiants</p>
          </div>
        </div>
        <div class="stats-badge">
          <span class="count">{{ reviews.length }}</span>
          <span class="label">Avis reçus</span>
        </div>
      </div>

      <!-- Search/Filter Placeholder if needed later -->

      <!-- Review Cards List -->
      <div class="reviews-grid">
        <div *ngFor="let review of reviews" class="review-premium-card">
          <div class="card-top">
            <div class="reviewer-profile">
              <div class="avatar-gradient">{{ review.studentName.charAt(0) }}</div>
              <div class="reviewer-meta">
                <h4 class="name">{{ review.studentName }}</h4>
                <span class="date">{{ review.createdAt | date:'longDate' }}</span>
              </div>
            </div>
            <div class="rating-box">
              <div class="stars">
                <i class="fa-star" *ngFor="let s of [1,2,3,4,5]" 
                   [ngClass]="review.rating >= s ? 'fas' : 'far'"></i>
              </div>
              <span class="rating-value">{{ review.rating }}.0</span>
            </div>
          </div>

          <div class="card-content">
            <p class="review-text">"{{ review.comment }}"</p>
            <div class="formation-tag">
              <i class="fas fa-bookmark me-2"></i> Formation #{{ review.formationId }}
            </div>
          </div>

          <!-- Existing Reply if any -->
          <div *ngIf="review.reponse" class="admin-reply-box">
            <div class="reply-header">
              <i class="fas fa-user-shield me-2"></i> Votre réponse
            </div>
            <p class="reply-text">{{ review.reponse }}</p>
          </div>

          <!-- Quick Actions / Reply Form -->
          <div class="card-actions">
            <button *ngIf="!review.reponse && !isReplying(review.id!)" 
                    (click)="startReply(review.id!)" 
                    class="btn-reply-action">
              <i class="fas fa-reply me-2"></i> Répondre
            </button>
            <button (click)="deleteReview(review.id!)" class="btn-delete-action">
              <i class="fas fa-trash-alt"></i>
            </button>
          </div>

          <!-- Expandable Reply Form -->
          <div *ngIf="isReplying(review.id!)" class="reply-form-container mt-3">
            <textarea [(ngModel)]="replyText" 
                      class="form-control premium-input" 
                      rows="3" 
                      placeholder="Écrivez votre réponse ici..."></textarea>
            <div class="d-flex justify-content-end gap-2 mt-2">
              <button (click)="cancelReply()" class="btn btn-sm btn-light">Annuler</button>
              <button (click)="submitReply(review.id!)" 
                      class="btn btn-sm btn-primary px-4"
                      [disabled]="!replyText.trim()">
                Envoyer <i class="fas fa-paper-plane ms-1"></i>
              </button>
            </div>
          </div>
        </div>

        <!-- Empty State -->
        <div *ngIf="reviews.length === 0" class="empty-state">
          <div class="empty-icon-wrapper">
             <i class="fas fa-comments"></i>
          </div>
          <h3>Aucun avis trouvé</h3>
          <p>Les retours de vos étudiants apparaîtront ici.</p>
          <button (click)="goBack()" class="btn btn-primary mt-3">Retour aux formations</button>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .btn-back {
      width: 40px;
      height: 40px;
      border-radius: 12px;
      border: 2px solid #e2e8f0;
      background: white;
      color: #64748b;
      display: flex;
      align-items: center;
      justify-content: center;
      transition: all 0.3s ease;
      &:hover {
        background: #f1f5f9;
        color: #2563eb;
        border-color: #2563eb;
        transform: translateX(-3px);
      }
    }

    .stats-badge {
      display: flex;
      flex-direction: column;
      align-items: center;
      background: white;
      padding: 0.75rem 1.5rem;
      border-radius: 16px;
      box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.05);
      border: 1px solid #e2e8f0;
      .count {
        font-size: 1.5rem;
        font-weight: 800;
        color: #2563eb;
        line-height: 1;
      }
      .label {
        font-size: 0.75rem;
        font-weight: 600;
        color: #94a3b8;
        text-transform: uppercase;
        margin-top: 0.25rem;
      }
    }

    .reviews-grid {
      display: grid;
      grid-template-columns: repeat(auto-fill, minmax(450px, 1fr));
      gap: 2rem;
      padding-bottom: 3rem;
    }

    .review-premium-card {
      background: white;
      border-radius: 20px;
      padding: 2rem;
      box-shadow: 0 4px 6px -1px rgba(0, 0, 0, 0.05);
      border: 1px solid #e2e8f0;
      transition: all 0.3s ease;
      &:hover {
        transform: translateY(-4px);
        box-shadow: 0 10px 15px -3px rgba(0, 0, 0, 0.1);
        border-color: #cbd5e1;
      }

      .card-top {
        display: flex;
        justify-content: space-between;
        align-items: flex-start;
        margin-bottom: 1.5rem;
      }

      .reviewer-profile {
        display: flex;
        align-items: center;
        gap: 1rem;
        .avatar-gradient {
          width: 50px;
          height: 50px;
          border-radius: 15px;
          background: linear-gradient(135deg, #2563eb 0%, #3b82f6 100%);
          color: white;
          display: flex;
          align-items: center;
          justify-content: center;
          font-weight: 700;
          font-size: 1.25rem;
        }
        .reviewer-meta {
          .name {
            font-size: 1.1rem;
            font-weight: 700;
            color: #1e293b;
            margin: 0;
          }
          .date {
            font-size: 0.8rem;
            color: #64748b;
          }
        }
      }

      .rating-box {
        text-align: right;
        .stars {
          color: #fbbf24;
          font-size: 1.1rem;
          margin-bottom: 0.25rem;
        }
        .rating-value {
          font-size: 0.9rem;
          font-weight: 700;
          color: #1e293b;
        }
      }

      .card-content {
        .review-text {
          font-size: 1.1rem;
          color: #4b5563;
          line-height: 1.6;
          font-style: italic;
          margin-bottom: 1rem;
        }
        .formation-tag {
          display: inline-flex;
          align-items: center;
          background: #f1f5f9;
          color: #475569;
          padding: 0.4rem 1rem;
          border-radius: 30px;
          font-size: 0.85rem;
          font-weight: 600;
        }
      }

      .admin-reply-box {
        margin-top: 1.5rem;
        background: #f8fafc;
        border-left: 4px solid #2563eb;
        padding: 1.25rem;
        border-radius: 8px;
        .reply-header {
          font-size: 0.85rem;
          font-weight: 700;
          color: #2563eb;
          margin-bottom: 0.5rem;
          text-transform: uppercase;
        }
        .reply-text {
          font-size: 0.95rem;
          color: #1e293b;
          margin: 0;
        }
      }

      .card-actions {
        display: flex;
        justify-content: flex-end;
        gap: 1rem;
        margin-top: 1.5rem;
        padding-top: 1.5rem;
        border-top: 1px solid #f1f5f9;

        .btn-reply-action {
          background: #eef2ff;
          color: #2563eb;
          border: none;
          padding: 0.6rem 1.25rem;
          border-radius: 10px;
          font-weight: 600;
          font-size: 0.9rem;
          transition: all 0.2s;
          &:hover {
            background: #2563eb;
            color: white;
          }
        }

        .btn-delete-action {
          background: #fee2e2;
          color: #ef4444;
          border: none;
          width: 40px;
          height: 40px;
          border-radius: 10px;
          display: flex;
          align-items: center;
          justify-content: center;
          transition: all 0.2s;
          &:hover {
            background: #ef4444;
            color: white;
          }
        }
      }
    }

    .premium-input {
      border: 2px solid #e2e8f0;
      border-radius: 12px;
      padding: 1rem;
      &:focus {
        border-color: #2563eb;
        box-shadow: 0 0 0 4px rgba(37, 99, 235, 0.1);
      }
    }

    .empty-state {
      text-align: center;
      padding: 5rem 2rem;
      .empty-icon-wrapper {
        width: 100px;
        height: 100px;
        background: #f1f5f9;
        color: #cbd5e1;
        border-radius: 50%;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 3rem;
        margin: 0 auto 2rem;
      }
      h3 { font-weight: 700; color: #1e293b; }
      p { color: #64748b; }
    }
  `]
})
export class ReviewsListComponent implements OnInit {
  reviews: Avis[] = [];
  formationId: number | null = null;
  
  // Reply Logic
  replyingToId: number | null = null;
  replyText: string = '';

  constructor(
    private avisService: AvisService,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.route.queryParams.subscribe(params => {
      this.formationId = params['formationId'] ? +params['formationId'] : null;
      this.loadReviews();
    });
  }

  loadReviews(): void {
    if (this.formationId) {
      this.avisService.getReviewsByFormation(this.formationId).subscribe({
        next: (data) => this.reviews = data,
        error: (err) => console.error('Erreur chargement avis:', err)
      });
    } else {
      this.avisService.getAllReviews().subscribe({
        next: (data) => this.reviews = data,
        error: (err) => console.error('Erreur chargement avis:', err)
      });
    }
  }

  goBack(): void {
    this.router.navigate(['/courses']);
  }

  // Reply Actions
  isReplying(id: number): boolean {
    return this.replyingToId === id;
  }

  startReply(id: number): void {
    this.replyingToId = id;
    this.replyText = '';
  }

  cancelReply(): void {
    this.replyingToId = null;
    this.replyText = '';
  }

  submitReply(id: number): void {
    if (!this.replyText.trim()) return;

    this.avisService.addReply(id, this.replyText).subscribe({
      next: (updatedAvis) => {
        // Update local review object
        const index = this.reviews.findIndex(r => r.id === id);
        if (index !== -1) {
          this.reviews[index] = updatedAvis;
        }
        this.cancelReply();
      },
      error: (err) => alert('Erreur lors de l\'envoi de la réponse')
    });
  }

  deleteReview(id: number): void {
    if (confirm('Voulez-vous vraiment supprimer cet avis ?')) {
      this.avisService.deleteReview(id).subscribe({
        next: () => {
          this.reviews = this.reviews.filter(r => r.id !== id);
        },
        error: (err) => alert('Erreur lors de la suppression')
      });
    }
  }
}
