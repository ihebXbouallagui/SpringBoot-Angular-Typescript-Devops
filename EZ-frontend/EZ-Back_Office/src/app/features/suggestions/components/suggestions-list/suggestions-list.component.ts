import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { SuggestionAdminService, PageResponse } from '../../services/suggestion-admin.service';
import { SuggestionResponse } from '../../models/suggestion-response';
import { SuggestionProcessModalComponent } from '../suggestion-process-modal/suggestion-process-modal.component';

@Component({
  selector: 'app-suggestions-list',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule, SuggestionProcessModalComponent],
  templateUrl: './suggestions-list.component.html',
  styleUrls: ['./suggestions-list.component.scss']
})
export class SuggestionsListComponent implements OnInit {
  suggestions: SuggestionResponse[] = [];
  filteredSuggestions: SuggestionResponse[] = [];
  stats: any = {};

  isLoading = false;
  error: string | null = null;

  // Filtres
  selectedStatus: string = 'all';
  searchTerm: string = '';

  // ✅ Pagination
  currentPage = 0;
  pageSize = 2;
  totalPages = 0;
  totalElements = 0;
  pages: number[] = [];

  // Modal process
  showProcessModal = false;
  selectedSuggestion: SuggestionResponse | null = null;

  // Modal suppression
  showDeleteModal = false;
  suggestionToDelete: SuggestionResponse | null = null;

  constructor(private suggestionAdminService: SuggestionAdminService) {}

  ngOnInit(): void {
    this.loadSuggestions();
    this.loadStats();
  }

  // ✅ Chargement paginé avec fallback
  loadSuggestions(): void {
    this.isLoading = true;
    this.suggestionAdminService.getSuggestionsPaged(this.currentPage, this.pageSize).subscribe({
      next: (data: PageResponse<SuggestionResponse>) => {
        this.suggestions = data.content;
        this.totalPages = data.totalPages;
        this.totalElements = data.totalElements;
        this.pages = Array.from({ length: this.totalPages }, (_, i) => i);
        this.applyFilters();
        this.isLoading = false;
      },
      error: (err: any) => {
        console.warn('Fallback sur getAllSuggestions:', err);
        // ✅ Fallback pagination côté client
        this.suggestionAdminService.getAllSuggestions().subscribe({
          next: (data: SuggestionResponse[]) => {
            this.totalElements = data.length;
            this.totalPages = Math.ceil(data.length / this.pageSize);
            this.pages = Array.from({ length: this.totalPages }, (_, i) => i);
            const start = this.currentPage * this.pageSize;
            this.suggestions = data.slice(start, start + this.pageSize);
            this.applyFilters();
            this.isLoading = false;
          },
          error: (err2: any) => {
            console.error('Erreur chargement:', err2);
            this.error = 'Erreur lors du chargement des suggestions';
            this.isLoading = false;
          }
        });
      }
    });
  }

  // ✅ Navigation pagination
  goToPage(page: number): void {
    if (page < 0 || page >= this.totalPages) return;
    this.currentPage = page;
    this.loadSuggestions();
  }

  previousPage(): void { this.goToPage(this.currentPage - 1); }
  nextPage(): void { this.goToPage(this.currentPage + 1); }

  loadStats(): void {
    this.suggestionAdminService.getSuggestionStats().subscribe({
      next: (data) => { this.stats = data; },
      error: (err: any) => console.error('Erreur stats:', err)
    });
  }

  applyFilters(): void {
    let filtered = this.suggestions;

    if (this.selectedStatus !== 'all') {
      filtered = filtered.filter(s => s.status === this.selectedStatus);
    }

    if (this.searchTerm) {
      const term = this.searchTerm.toLowerCase();
      filtered = filtered.filter(s =>
        s.title.toLowerCase().includes(term) ||
        s.clientName.toLowerCase().includes(term) ||
        s.clientEmail.toLowerCase().includes(term)
      );
    }

    this.filteredSuggestions = filtered;
  }

  openProcessModal(suggestion: SuggestionResponse): void {
    this.selectedSuggestion = suggestion;
    this.showProcessModal = true;
  }

  closeProcessModal(): void {
    this.showProcessModal = false;
    this.selectedSuggestion = null;
    this.loadSuggestions();
    this.loadStats();
  }

  confirmDelete(suggestion: SuggestionResponse): void {
    this.suggestionToDelete = suggestion;
    this.showDeleteModal = true;
  }

  cancelDelete(): void {
    this.showDeleteModal = false;
    this.suggestionToDelete = null;
  }

  deleteConfirmed(): void {
    if (!this.suggestionToDelete) return;

    this.suggestionAdminService.deleteSuggestion(this.suggestionToDelete.id).subscribe({
      next: () => {
        // ✅ Retour page précédente si dernière suggestion supprimée
        if (this.suggestions.length === 1 && this.currentPage > 0) {
          this.currentPage--;
        }
        this.cancelDelete();
        this.loadSuggestions();
        this.loadStats();
      },
      error: (err: any) => console.error('Erreur suppression:', err)
    });
  }

  getStatusLabel(status: string): string {
    const labels: {[key: string]: string} = {
      'PENDING': 'En attente',
      'APPROVED': 'Approuvée',
      'REJECTED': 'Rejetée',
      'IN_PROGRESS': 'En cours',
      'IMPLEMENTED': 'Implémentée'
    };
    return labels[status] || status;
  }

  getStatusClass(status: string): string { return status.toLowerCase(); }

  getStatusIcon(status: string): string {
    const icons: {[key: string]: string} = {
      'PENDING': '⏳',
      'APPROVED': '✅',
      'REJECTED': '❌',
      'IN_PROGRESS': '🔄',
      'IMPLEMENTED': '🎉'
    };
    return icons[status] || '📝';
  }
}
