import { Component, OnInit, ChangeDetectorRef, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { CommunicationService, Communication, CommunicationType } from '../../core/services/communication.service';
import { timeout, catchError, of } from 'rxjs';

@Component({
  standalone: true,
  selector: 'app-communication',
  imports: [CommonModule],
  templateUrl: './communication.component.html',
  styleUrl: './communication.component.scss'
})
export class CommunicationComponent implements OnInit {
  private readonly commService = inject(CommunicationService);
  private readonly cdr = inject(ChangeDetectorRef);

  communications: Communication[] = [];
  filtered: Communication[] = [];
  loading = true;
  error: string | null = null;
  activeFilter: CommunicationType | 'ALL' = 'ALL';

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.loading = true;
    this.error = null;
    this.commService.getAll().pipe(
      timeout(8000),
      catchError((err) => {
        console.error('Error loading communications:', err);
        this.error = 'Erreur lors du chargement des communications. Vérifiez que le backend est démarré.';
        return of([]);
      })
    ).subscribe({
      next: (data) => {
        this.communications = data.sort((a, b) => {
          const dateA = new Date(a.createdAt || 0).getTime();
          const dateB = new Date(b.createdAt || 0).getTime();
          return dateB - dateA;
        });
        this.applyFilter();
        this.loading = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.error = 'Impossible de contacter le serveur.';
        this.loading = false;
        this.cdr.detectChanges();
      }
    });
  }

  setFilter(filter: CommunicationType | 'ALL'): void {
    this.activeFilter = filter;
    this.applyFilter();
  }

  applyFilter(): void {
    if (this.activeFilter === 'ALL') {
      this.filtered = this.communications;
    } else {
      this.filtered = this.communications.filter(c => c.type === this.activeFilter);
    }
  }

  getTypeLabel(type: CommunicationType): string {
    switch (type) {
      case 'ANNOUNCE': return 'Annonce';
      case 'MESSAGE': return 'Message';
      case 'ALERT': return 'Alerte';
    }
  }

  getTypeIcon(type: CommunicationType): string {
    switch (type) {
      case 'ANNOUNCE': return '📢';
      case 'MESSAGE': return '💬';
      case 'ALERT': return '🚨';
    }
  }

  getTypeClass(type: CommunicationType): string {
    switch (type) {
      case 'ANNOUNCE': return 'announce';
      case 'MESSAGE': return 'message';
      case 'ALERT': return 'alert';
    }
  }

  formatDate(date: string | undefined): string {
    if (!date) return '';
    return new Date(date).toLocaleDateString('fr-FR', {
      day: '2-digit', month: 'long', year: 'numeric',
      hour: '2-digit', minute: '2-digit'
    });
  }
}
