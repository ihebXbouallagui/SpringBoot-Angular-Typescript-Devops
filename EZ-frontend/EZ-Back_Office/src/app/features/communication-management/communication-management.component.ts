import { Component, OnInit, ChangeDetectorRef, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import {
  CommunicationService,
  Communication,
  CommunicationRequest,
  CommunicationType
} from '../../core/services/communication.service';
import { timeout, catchError, of } from 'rxjs';

@Component({
  standalone: true,
  selector: 'app-communication-management',
  imports: [CommonModule, FormsModule],
  templateUrl: './communication-management.component.html',
  styleUrl: './communication-management.component.scss'
})
export class CommunicationManagementComponent implements OnInit {
  private readonly commService = inject(CommunicationService);
  private readonly cdr = inject(ChangeDetectorRef);

  communications: Communication[] = [];
  filtered: Communication[] = [];
  loading = false;
  error: string | null = null;
  success: string | null = null;
  searchQuery = '';
  activeFilter: CommunicationType | 'ALL' = 'ALL';

  // Modal
  showModal = false;
  isEditMode = false;
  saving = false;
  editingId: number | null = null;

  form: CommunicationRequest = {
    subject: '',
    message: '',
    senderName: '',
    senderEmail: '',
    type: 'MESSAGE'
  };

  // Delete confirm
  showDeleteConfirm = false;
  deletingId: number | null = null;
  deleting = false;

  readonly types: CommunicationType[] = ['ANNOUNCE', 'MESSAGE', 'ALERT'];

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading = true;
    this.error = null;
    this.commService.getAll().pipe(
      timeout(8000),
      catchError(() => {
        this.error = 'Impossible de charger les communications. Vérifiez que le backend est démarré.';
        return of([]);
      })
    ).subscribe({
      next: (data) => {
        this.communications = data;
        this.applyFilter();
        this.loading = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.loading = false;
        this.error = 'Erreur serveur.';
        this.cdr.detectChanges();
      }
    });
  }

  applyFilter(): void {
    let result = this.communications;
    if (this.activeFilter !== 'ALL') {
      result = result.filter(c => c.type === this.activeFilter);
    }
    if (this.searchQuery.trim()) {
      const q = this.searchQuery.trim().toLowerCase();
      result = result.filter(c =>
        c.subject.toLowerCase().includes(q) ||
        c.message.toLowerCase().includes(q) ||
        (c.senderName ?? '').toLowerCase().includes(q)
      );
    }
    this.filtered = result;
  }

  setFilter(f: CommunicationType | 'ALL'): void {
    this.activeFilter = f;
    this.applyFilter();
  }

  onSearch(): void {
    this.applyFilter();
  }

  // Modal
  openCreate(): void {
    console.log('Opening Create Modal');
    this.isEditMode = false;
    this.editingId = null;
    this.form = { subject: '', message: '', senderName: '', senderEmail: '', type: 'MESSAGE' };
    this.showModal = true;
    this.cdr.detectChanges();
  }

  openEdit(comm: Communication): void {
    console.log('Opening Edit Modal for', comm.idCommunication);
    this.isEditMode = true;
    this.editingId = comm.idCommunication;
    this.form = {
      subject: comm.subject,
      message: comm.message,
      senderName: comm.senderName ?? '',
      senderEmail: comm.senderEmail ?? '',
      type: comm.type
    };
    this.showModal = true;
    this.cdr.detectChanges();
  }

  closeModal(): void {
    console.log('Closing Modal');
    this.showModal = false;
    this.cdr.detectChanges();
  }

  save(): void {
    this.error = null;
    
    // Validation du sujet
    if (!this.form.subject.trim()) {
      this.error = 'Le sujet est obligatoire.';
      this.cdr.detectChanges();
      return;
    }
    if (this.form.subject.trim().length < 3) {
      this.error = 'Le sujet doit contenir au moins 3 caractères.';
      this.cdr.detectChanges();
      return;
    }
    
    // Validation du message
    if (!this.form.message.trim()) {
      this.error = 'Le message est obligatoire.';
      this.cdr.detectChanges();
      return;
    }
    if (this.form.message.trim().length < 10) {
      this.error = 'Le message doit contenir au moins 10 caractères.';
      this.cdr.detectChanges();
      return;
    }
    
    // Validation de l'email si fourni
    if (this.form.senderEmail && this.form.senderEmail.trim() && !this.isValidEmail(this.form.senderEmail)) {
      this.error = 'Le format de l\'email est invalide.';
      this.cdr.detectChanges();
      return;
    }
    
    this.saving = true;

    const payload = { ...this.form };
    if (!payload.senderEmail?.trim()) {
      delete payload.senderEmail;
    }
    if (!payload.senderName?.trim()) {
      delete payload.senderName;
    }

    const obs$ = this.isEditMode && this.editingId
      ? this.commService.update(this.editingId, payload)
      : this.commService.create(payload);

    obs$.subscribe({
      next: () => {
        this.saving = false;
        this.showModal = false;
        this.success = this.isEditMode ? 'Communication modifiée avec succès !' : 'Communication créée avec succès !';
        this.load();
        setTimeout(() => { this.success = null; this.cdr.detectChanges(); }, 3000);
      },
      error: () => {
        this.saving = false;
        this.error = 'Erreur lors de l\'enregistrement.';
        this.cdr.detectChanges();
      }
    });
  }

  // Validation de l'email
  isValidEmail(email: string): boolean {
    if (!email) return true;
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    return emailRegex.test(email.trim());
  }

  // Mark as read
  markAsRead(comm: Communication): void {
    if (comm.isRead) return;
    this.commService.markAsRead(comm.idCommunication).subscribe({
      next: (updated) => {
        const idx = this.communications.findIndex(c => c.idCommunication === comm.idCommunication);
        if (idx > -1) this.communications[idx] = updated;
        this.applyFilter();
        this.cdr.detectChanges();
      }
    });
  }

  // Delete
  confirmDelete(id: number): void {
    console.log('Confirm Delete for', id);
    this.deletingId = id;
    this.showDeleteConfirm = true;
    this.cdr.detectChanges();
  }

  closeDeleteConfirm(): void {
    console.log('Closing Delete Confirm');
    this.showDeleteConfirm = false;
    this.deletingId = null;
    this.cdr.detectChanges();
  }

  executeDelete(): void {
    if (!this.deletingId) return;
    this.deleting = true;
    this.commService.delete(this.deletingId).subscribe({
      next: () => {
        this.deleting = false;
        this.showDeleteConfirm = false;
        this.deletingId = null;
        this.success = 'Communication supprimée.';
        this.load();
        setTimeout(() => { this.success = null; this.cdr.detectChanges(); }, 3000);
      },
      error: (err) => {
        this.deleting = false;
        console.error('Delete error', err);
        this.error = 'Erreur lors de la suppression.';
        this.cdr.detectChanges();
      }
    });
  }

  getTypeLabel(type: CommunicationType): string {
    const map: Record<CommunicationType, string> = { ANNOUNCE: 'Annonce', MESSAGE: 'Message', ALERT: 'Alerte' };
    return map[type];
  }

  getTypeIcon(type: CommunicationType): string {
    const map: Record<CommunicationType, string> = { ANNOUNCE: '📢', MESSAGE: '💬', ALERT: '🚨' };
    return map[type];
  }

  formatDate(date: string | undefined): string {
    if (!date) return '—';
    return new Date(date).toLocaleDateString('fr-FR', { day: '2-digit', month: 'short', year: 'numeric', hour: '2-digit', minute: '2-digit' });
  }

  get unreadCount(): number {
    return this.communications.filter(c => !c.isRead).length;
  }
}
