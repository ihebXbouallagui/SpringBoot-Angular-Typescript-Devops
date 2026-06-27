import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { PortfolioService } from '../services/portfolio.service';
import { CertificateDetails } from '../models/portfolio.models';
import { LearnerToolsService } from '../services/learner-tools.service';
import { PersonalNoteDto, CertificateRatingDto } from '../models/learner-tools.models';

@Component({
  selector: 'app-portfolio-details',
  standalone: true,
  imports: [CommonModule, RouterLink, FormsModule],
  templateUrl: './portfolio-details.component.html',
  styleUrls: ['./portfolio-details.component.scss']
})
export class PortfolioDetailsComponent implements OnInit {
  learnerId = 0;
  certificateId = 0;
  details: CertificateDetails | null = null;
  loading = false;
  error = '';
  message = '';
  showConfetti = false;

  // Tools state
  notes: PersonalNoteDto[] = [];
  newNoteContent = '';
  editingNoteId: number | null = null;
  editNoteContent = '';
  
  rating: CertificateRatingDto | null = null;
  hoverRating = 0;
  confirmingDeleteNoteId: number | null = null;
  
  // Premium / Payment / PDF states
  paying = false;
  downloadingPdf = false;
  tempReviewComment = '';
  showReviewEditor = false;

  constructor(
    private route: ActivatedRoute,
    private portfolioService: PortfolioService,
    private learnerToolsService: LearnerToolsService
  ) {}

  ngOnInit(): void {
    this.learnerId = this.portfolioService.getCurrentLearnerId();
    this.certificateId = Number(this.route.snapshot.paramMap.get('id'));
    
    // Check for payment success
    this.route.queryParams.subscribe(params => {
      if (params['payment'] === 'success') {
        this.message = 'Paiement réussi ! Votre certification est désormais vérifiée et disponible en PDF.';
        this.showConfetti = true;
        setTimeout(() => this.showConfetti = false, 5000);
      } else if (params['payment'] === 'cancel') {
        this.error = 'Le paiement a été annulé.';
      }
    });

    this.load();
  }

  load(): void {
    this.loading = true;
    this.error = '';
    this.portfolioService.getCertificateDetails(this.certificateId, this.learnerId).subscribe({
      next: (data) => {
        this.details = data;
        this.loadTools();
        this.loading = false;
      },
      error: (err) => {
        this.loading = false;
        this.error = err?.error?.message || 'Impossible de charger les détails.';
      }
    });
  }

  loadTools(): void {
    if (!this.details) return;
    this.learnerToolsService.getNotes(this.learnerId, this.details.id).subscribe(notes => this.notes = notes);
    this.learnerToolsService.getRating(this.learnerId, this.details.id).subscribe(r => {
      this.rating = r;
      if (r) this.tempReviewComment = r.reviewComment || '';
    });
  }

  // --- Ratings ---
  setHoverRating(val: number) { this.hoverRating = val; }
  
  rateCertificate(val: number): void {
    if (!this.details) return;
    this.learnerToolsService.saveOrUpdateRating(this.learnerId, this.details.id, { 
      ratingValue: val,
      reviewComment: this.tempReviewComment 
    }).subscribe({
      next: (r) => { 
        this.rating = r; 
        this.message = 'Évaluation enregistrée'; 
        setTimeout(()=>this.message='', 2000); 
      },
      error: () => this.error = 'Erreur lors de l\'évaluation'
    });
  }

  saveReview(): void {
    if (!this.rating) {
      this.rateCertificate(5); // Default 5 stars if only review is added
      return;
    }
    this.rateCertificate(this.rating.ratingValue);
    this.showReviewEditor = false;
  }

  // --- Notes ---
  addNote(): void {
    if (!this.details || !this.newNoteContent.trim()) return;
    this.learnerToolsService.addNote(this.learnerId, this.details.id, { content: this.newNoteContent }).subscribe({
      next: (n) => { this.notes.unshift(n); this.newNoteContent = ''; },
      error: () => this.error = 'Erreur lors de l\'ajout de la note'
    });
  }

  startEditNote(note: PersonalNoteDto): void {
    this.editingNoteId = note.id;
    this.editNoteContent = note.content;
  }

  cancelEditNote(): void {
    this.editingNoteId = null;
    this.editNoteContent = '';
  }

  saveNote(noteId: number): void {
    if (!this.editNoteContent.trim()) return;
    this.learnerToolsService.updateNote(this.learnerId, noteId, { content: this.editNoteContent }).subscribe({
      next: (updated) => {
        const idx = this.notes.findIndex(n => n.id === noteId);
        if (idx !== -1) this.notes[idx] = updated;
        this.cancelEditNote();
      },
      error: () => this.error = 'Erreur de modification'
    });
  }

  confirmDeleteNote(noteId: number): void {
    this.confirmingDeleteNoteId = noteId;
    // Auto-reset after 3 seconds if not confirmed
    setTimeout(() => {
      if (this.confirmingDeleteNoteId === noteId) {
        this.confirmingDeleteNoteId = null;
      }
    }, 3000);
  }

  deleteNote(noteId: number): void {
    this.learnerToolsService.deleteNote(this.learnerId, noteId).subscribe({
      next: () => {
        this.notes = this.notes.filter(n => n.id !== noteId);
        this.confirmingDeleteNoteId = null;
      },
      error: () => this.error = 'Erreur lors de la suppression'
    });
  }

  makePublic(): void {
    if (!this.details) return;
    this.portfolioService.updateVisibility(this.details.id, this.learnerId, { visibility: 'PUBLIC' }).subscribe({
      next: () => this.load(),
      error: (err) => this.error = err?.error?.message || 'Erreur de changement de visibilité.'
    });
  }

  makePrivate(): void {
    if (!this.details) return;
    this.portfolioService.updateVisibility(this.details.id, this.learnerId, { visibility: 'PRIVATE' }).subscribe({
      next: () => this.load(),
      error: (err) => this.error = err?.error?.message || 'Erreur de changement de visibilité.'
    });
  }

  generateShare(): void {
    if (!this.details) return;
    this.portfolioService.generateShareLink(this.details.id, this.learnerId).subscribe({
      next: (res) => {
        this.message = `Lien de partage généré avec succès !`;
        this.showConfetti = true;
        this.load();
        setTimeout(() => {
          this.showConfetti = false;
          this.message = '';
        }, 5000);
      },
      error: (err) => this.error = err?.error?.message || 'Erreur de génération du lien.'
    });
  }

  revokeShare(): void {
    if (!this.details) return;
    this.portfolioService.revokeShareLink(this.details.id, this.learnerId).subscribe({
      next: () => {
        this.message = 'Lien révoqué.';
        this.load();
      },
      error: (err) => this.error = err?.error?.message || 'Erreur de révocation du lien.'
    });
  }

  toggleFeatured(): void {
    if (!this.details) return;
    this.portfolioService.updateFeatured(this.details.id, this.learnerId, { featured: !this.details.featured }).subscribe({
      next: () => this.load(),
      error: (err) => this.error = err?.error?.message || 'Erreur de mise en avant.'
    });
  }

  hideEntry(): void {
    if (!this.details) return;
    this.portfolioService.hideFromPortfolio(this.details.id, this.learnerId).subscribe({
      next: () => {
        this.message = 'Entrée portfolio masquée.';
        this.load();
      },
      error: (err) => this.error = err?.error?.message || 'Erreur de masquage.'
    });
  }

  copyShareLink(): void {
    if (!this.details?.shareToken) return;
    const url = this.getPublicFrontUrl();
    navigator.clipboard.writeText(url).then(() => {
      this.message = 'Lien copié dans le presse-papiers avec succès !';
      setTimeout(() => this.message = '', 3000);
    }).catch(() => {
      this.error = 'Erreur lors de la copie du lien.';
      setTimeout(() => this.error = '', 3000);
    });
  }

  getPublicFrontUrl(): string {
    if (!this.details?.shareToken) return '';
    return `${window.location.origin}/public/certificates/share/${this.details.shareToken}`;
  }

  getQrCodeUrl(): string {
    const url = this.getPublicFrontUrl();
    if (!url) return '';
    return `https://api.qrserver.com/v1/create-qr-code/?size=200x200&data=${encodeURIComponent(url)}`;
  }

  shareToLinkedIn(): void {
    const url = this.getPublicFrontUrl();
    if (!url) return;
    const linkedInUrl = `https://www.linkedin.com/sharing/share-offsite/?url=${encodeURIComponent(url)}`;
    window.open(linkedInUrl, '_blank');
  }

  // --- Premium Actions ---
  payForCertificate(): void {
    if (!this.details || this.paying) return;
    this.paying = true;
    this.portfolioService.initiatePayment({
      learnerId: this.learnerId,
      certificationId: this.details.id,
      certificationName: this.details.certificateTitle,
      price: this.details.price || 9.99
    }).subscribe({
      next: (res) => {
        window.location.href = res.url;
      },
      error: (err) => {
        this.paying = false;
        this.error = 'Erreur lors de l\'initialisation du paiement Stripe.';
      }
    });
  }

  downloadPdf(): void {
    if (!this.details || this.downloadingPdf) return;
    this.downloadingPdf = true;
    this.portfolioService.downloadCertificationPdf(this.details.certificateId).subscribe({
      next: (blob) => {
        const url = window.URL.createObjectURL(blob);
        const a = document.createElement('a');
        a.href = url;
        a.download = `Certificat_${this.details?.certificateTitle.replace(/\s+/g, '_')}.pdf`;
        a.click();
        window.URL.revokeObjectURL(url);
        this.downloadingPdf = false;
      },
      error: () => {
        this.downloadingPdf = false;
        this.error = 'Erreur lors du téléchargement du PDF.';
      }
    });
  }
}
