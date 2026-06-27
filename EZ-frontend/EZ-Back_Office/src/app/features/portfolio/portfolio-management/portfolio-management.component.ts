import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AdminPortfolioService } from '../services/admin-portfolio.service';
import { PortfolioCertificate, AdminStats } from '../models/portfolio.models';
import { FormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';

type SortKey = 'certificateTitle' | 'issueDate' | 'publicViewCount' | 'learnerId' | 'completenessScore';
type SortDir = 'asc' | 'desc';

@Component({
  selector: 'app-portfolio-management',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterLink],
  templateUrl: './portfolio-management.component.html',
  styleUrls: ['./portfolio-management.component.scss']
})
export class PortfolioManagementComponent implements OnInit {

  portfolios: PortfolioCertificate[] = [];
  filteredPortfolios: PortfolioCertificate[] = [];
  searchTerm: string = '';
  statusFilter: string = 'ALL';
  visibilityFilter: string = 'ALL';
  featuredFilter: boolean = false;
  archivedFilter: string = 'ALL';

  loading: boolean = false;
  statsLoading: boolean = false;
  error: string = '';
  successMessage: string = '';

  // API-driven stats
  stats: AdminStats | null = null;

  // Sort state
  sortKey: SortKey = 'issueDate';
  sortDir: SortDir = 'desc';

  // Detail panel
  selectedPortfolio: PortfolioCertificate | null = null;
  detailLoading: boolean = false;
  editableMetadata: { visibility: string; featured: boolean; archived: boolean; skills: string } | null = null;

  constructor(private adminPortfolioService: AdminPortfolioService) { }

  ngOnInit(): void {
    this.loadPortfolios();
    this.loadStats();
  }

  loadPortfolios(): void {
    this.loading = true;
    this.error = '';
    this.adminPortfolioService.getAllPortfolios().subscribe({
      next: (data) => {
        this.portfolios = data;
        this.applyFiltersAndSort();
        this.loading = false;
      },
      error: (err) => {
        console.error('Error loading portfolios', err);
        this.error = 'Impossible de charger les portfolios. Vérifiez que le service est démarré.';
        this.loading = false;
      }
    });
  }

  loadStats(): void {
    this.statsLoading = true;
    this.adminPortfolioService.getStats().subscribe({
      next: (s) => {
        this.stats = s;
        this.statsLoading = false;
      },
      error: () => {
        this.statsLoading = false;
        // stats failure is non-blocking
      }
    });
  }

  filterPortfolios(): void {
    this.applyFiltersAndSort();
  }

  applyFiltersAndSort(): void {
    const term = this.searchTerm.toLowerCase().trim();
    let result = this.portfolios.filter(p => {
      const matchesSearch = !term ||
        p.certificateTitle.toLowerCase().includes(term) ||
        p.courseTitle.toLowerCase().includes(term) ||
        (p.learnerName?.toLowerCase().includes(term) ?? false) ||
        p.learnerId.toString().includes(term) ||
        (p.skills?.toLowerCase().includes(term) ?? false);

      const matchesStatus = this.statusFilter === 'ALL' || p.certificateStatus === this.statusFilter;
      const matchesVisibility = this.visibilityFilter === 'ALL' || p.visibility === this.visibilityFilter;
      
      const matchesArchived = this.archivedFilter === 'ALL'
        || (this.archivedFilter === 'ARCHIVED' && p.archived)
        || (this.archivedFilter === 'ACTIVE' && !p.archived);
        
      const matchesFeatured = !this.featuredFilter || p.featured;

      return matchesSearch && matchesStatus && matchesVisibility && matchesArchived && matchesFeatured;
    });

    // Apply sort
    result = result.sort((a, b) => {
      let valA: any = a[this.sortKey];
      let valB: any = b[this.sortKey];
      
      if (this.sortKey === 'publicViewCount') {
        valA = a.publicViewCount ?? 0;
        valB = b.publicViewCount ?? 0;
      }
      if (this.sortKey === 'completenessScore') {
        valA = a.completenessScore ?? 0;
        valB = b.completenessScore ?? 0;
      }

      if (typeof valA === 'string') valA = valA.toLowerCase();
      if (typeof valB === 'string') valB = valB.toLowerCase();
      
      if (valA < valB) return this.sortDir === 'asc' ? -1 : 1;
      if (valA > valB) return this.sortDir === 'asc' ? 1 : -1;
      return 0;
    });

    this.filteredPortfolios = result;
  }

  setSort(key: SortKey): void {
    if (this.sortKey === key) {
      this.sortDir = this.sortDir === 'asc' ? 'desc' : 'asc';
    } else {
      this.sortKey = key;
      this.sortDir = 'asc';
    }
    this.applyFiltersAndSort();
  }

  sortIcon(key: SortKey): string {
    if (this.sortKey !== key) return 'bi-arrow-down-up';
    return this.sortDir === 'asc' ? 'bi-sort-up' : 'bi-sort-down';
  }

  openDetail(p: PortfolioCertificate): void {
    this.selectedPortfolio = p;
    this.editableMetadata = {
      visibility: p.visibility,
      featured: p.featured,
      archived: p.archived,
      skills: p.skills || ''
    };
  }

  closeDetail(): void {
    this.selectedPortfolio = null;
    this.editableMetadata = null;
  }

  saveMetadata(): void {
    if (!this.selectedPortfolio || !this.editableMetadata) return;

    this.adminPortfolioService.updateMetadata(this.selectedPortfolio.id, this.editableMetadata).subscribe({
      next: (updated) => {
        this.successMessage = 'Entrée mise à jour avec succès.';
        this.selectedPortfolio = updated;
        const index = this.portfolios.findIndex(p => p.id === updated.id);
        if (index !== -1) {
          this.portfolios[index] = updated;
          this.applyFiltersAndSort();
        }
        this.loadStats();
        setTimeout(() => this.successMessage = '', 3000);
      },
      error: (err) => {
        this.error = err?.error?.message || 'Erreur lors de la mise à jour.';
        setTimeout(() => this.error = '', 5000);
      }
    });
  }

  onArchive(id: number): void {
    if (confirm('Voulez-vous vraiment archiver cette entrée ?')) {
      this.adminPortfolioService.archivePortfolio(id).subscribe({
        next: () => {
          this.successMessage = 'Entrée archivée avec succès.';
          this.selectedPortfolio = null;
          this.editableMetadata = null;
          this.loadPortfolios();
          this.loadStats();
          setTimeout(() => this.successMessage = '', 3000);
        },
        error: () => this.error = 'Erreur lors de l\'archivage.'
      });
    }
  }

  onRestore(id: number): void {
    this.adminPortfolioService.restorePortfolio(id).subscribe({
      next: () => {
        this.successMessage = 'Entrée restaurée avec succès.';
        this.selectedPortfolio = null;
        this.editableMetadata = null;
        this.loadPortfolios();
        this.loadStats();
        setTimeout(() => this.successMessage = '', 3000);
      },
      error: () => this.error = 'Erreur lors de la restauration.'
    });
  }

  onSearchChange(): void {
    this.applyFiltersAndSort();
  }

  clearFilters(): void {
    this.searchTerm = '';
    this.statusFilter = 'ALL';
    this.visibilityFilter = 'ALL';
    this.featuredFilter = false;
    this.archivedFilter = 'ALL';
    this.applyFiltersAndSort();
  }

  get hasActiveFilters(): boolean {
    return this.searchTerm !== '' || this.statusFilter !== 'ALL'
      || this.visibilityFilter !== 'ALL' || this.featuredFilter || this.archivedFilter !== 'ALL';
  }

  // Fallback computed stats
  get totalCount(): number { return this.stats?.total ?? this.portfolios.length; }
  get activeCount(): number { return this.stats?.active ?? this.portfolios.filter(p => !p.archived).length; }
  get archivedCount(): number { return this.stats?.archived ?? this.portfolios.filter(p => p.archived).length; }
  get publicCount(): number { return this.stats?.public ?? this.portfolios.filter(p => p.visibility === 'PUBLIC').length; }
  get featuredCount(): number { return this.stats?.featured ?? this.portfolios.filter(p => p.featured).length; }
  get activeSharesCount(): number { return this.stats?.activeShares ?? this.portfolios.filter(p => p.shareEnabled).length; }
  get totalViewsCount(): number { return this.stats?.totalViews ?? 0; }
  get topViewedList(): PortfolioCertificate[] { return this.stats?.topViewed ?? []; }
}
