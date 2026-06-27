import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { PortfolioService } from '../services/portfolio.service';
import { PortfolioCertificate, Visibility } from '../models/portfolio.models';
import { LearnerToolsService } from '../services/learner-tools.service';
import { TodoDto, TodoPriority, TodoStatus } from '../models/learner-tools.models';

type SortKey = 'certificateTitle' | 'issueDate' | 'publicViewCount';
type SortDir = 'asc' | 'desc';

@Component({
  selector: 'app-portfolio-list',
  standalone: true,
  imports: [CommonModule, RouterLink, FormsModule],
  templateUrl: './portfolio-list.component.html',
  styleUrls: ['./portfolio-list.component.scss']
})
export class PortfolioListComponent implements OnInit {
  learnerId = 0;
  currentEmail = '';
  searchTerm = '';
  statusFilter: 'ALL' | 'VALID' | 'REVOKED' | 'EXPIRED' = 'ALL';
  visibilityFilter: 'ALL' | 'PUBLIC' | 'PRIVATE' = 'ALL';
  sortKey: SortKey = 'issueDate';
  sortDir: SortDir = 'desc';
  loading = false;
  error = '';
  message = '';
  showArchived = false;
  certificates: PortfolioCertificate[] = [];

  // To-Do State
  todos: TodoDto[] = [];
  newTodoTitle = '';
  newTodoPriority: TodoPriority = TodoPriority.MEDIUM;
  showTodoPanel = false;
  confirmingDeleteTodoId: number | null = null;

  constructor(
    private portfolioService: PortfolioService,
    private learnerToolsService: LearnerToolsService
  ) {}

  ngOnInit(): void {
    this.currentEmail = localStorage.getItem('current_user_email') || '';
    this.learnerId = this.portfolioService.getCurrentLearnerId();
    this.loadCertificates();
    this.loadTodos();
  }

  loadCertificates(): void {
    this.loading = true;
    this.error = '';
    this.portfolioService.getLearnerCertificates(this.learnerId).subscribe({
      next: (data) => {
        this.certificates = data || [];
        this.loading = false;
      },
      error: (err) => {
        this.loading = false;
        this.error = err?.error?.message || 'Erreur lors du chargement du portfolio.';
      }
    });
  }

  saveLearnerId(): void {
    this.portfolioService.setCurrentLearnerId(this.learnerId);
    this.loadCertificates();
    this.loadTodos();
  }

  loadTodos(): void {
    this.learnerToolsService.getTodos(this.learnerId).subscribe(t => this.todos = t);
  }

  addTodo(): void {
    if (!this.newTodoTitle.trim()) return;
    this.learnerToolsService.addTodo(this.learnerId, {
      title: this.newTodoTitle,
      priority: this.newTodoPriority,
      status: TodoStatus.PENDING
    }).subscribe({
      next: (t) => {
        this.todos.unshift(t);
        this.newTodoTitle = '';
        this.newTodoPriority = TodoPriority.MEDIUM;
      },
      error: () => this.error = 'Erreur lors de l\'ajout du rappel'
    });
  }

  toggleTodoStatus(todo: TodoDto): void {
    const newStatus = todo.status === TodoStatus.DONE ? TodoStatus.PENDING : TodoStatus.DONE;
    this.learnerToolsService.updateTodo(this.learnerId, todo.id, {
      title: todo.title,
      description: todo.description,
      status: newStatus,
      priority: todo.priority,
      dueDate: todo.dueDate
    }).subscribe({
      next: (updated) => {
        const idx = this.todos.findIndex(t => t.id === todo.id);
        if (idx !== -1) this.todos[idx] = updated;
      },
      error: () => this.error = 'Erreur de mise à jour'
    });
  }

  confirmDeleteTodo(todoId: number): void {
    this.confirmingDeleteTodoId = todoId;
    setTimeout(() => {
      if (this.confirmingDeleteTodoId === todoId) {
        this.confirmingDeleteTodoId = null;
      }
    }, 3000);
  }

  deleteTodo(todoId: number): void {
    this.learnerToolsService.deleteTodo(this.learnerId, todoId).subscribe({
      next: () => {
        this.todos = this.todos.filter(t => t.id !== todoId);
        this.confirmingDeleteTodoId = null;
      },
      error: () => this.error = 'Erreur de suppression'
    });
  }

  get pendingTodos() { return this.todos.filter(t => t.status === TodoStatus.PENDING); }
  get completedTodos() { return this.todos.filter(t => t.status === TodoStatus.DONE); }

  applyEmailMapping(): void {
    if (!this.currentEmail?.trim()) {
      this.error = 'Veuillez saisir un email pour recalculer learnerId.';
      return;
    }
    this.portfolioService.setCurrentUserEmail(this.currentEmail.trim());
    this.learnerId = this.portfolioService.getCurrentLearnerId();
    this.message = 'Email enregistré et learnerId recalculé.';
    setTimeout(() => this.message = '', 3000);
    this.loadCertificates();
  }

  applyEmailAction(): void {
    this.applyEmailMapping();
  }

  createDevSample(): void {
    const now = new Date();
    const yyyy = now.getFullYear();
    const mm = String(now.getMonth() + 1).padStart(2, '0');
    const dd = String(now.getDate()).padStart(2, '0');
    const issueDate = `${yyyy}-${mm}-${dd}`;
    const certificateId = Number(`${yyyy}${mm}${dd}${Math.floor(Math.random() * 1000)}`);
    const payload = {
      learnerId: this.learnerId,
      certificateId,
      certificateTitle: 'Certification (dev)',
      courseTitle: 'Cours (dev)',
      issueDate,
      certificateStatus: 'VALID'
    };
    this.portfolioService.devSyncCertificate(payload).subscribe({
      next: () => {
        this.message = 'Entrée portfolio de test créée.';
        setTimeout(() => this.message = '', 3000);
        this.loadCertificates();
      },
      error: (err) => this.error = err?.error?.message || 'Impossible de créer une entrée de test.'
    });
  }

  replayPortfolioSync(): void {
    this.portfolioService.replayPortfolioSyncFromCertifications().subscribe({
      next: (msg) => {
        this.message = msg || 'Resync exécuté.';
        setTimeout(() => this.message = '', 3000);
        this.loadCertificates();
      },
      error: (err) => this.error = err?.error?.message || err?.message || 'Erreur lors du resync portfolio.'
    });
  }

  setVisibility(cert: PortfolioCertificate, visibility: Visibility): void {
    this.portfolioService.updateVisibility(cert.id, this.learnerId, { visibility }).subscribe({
      next: (updated) => {
        this.replaceOne(updated);
        this.message = `Visibilité mise à jour (${updated.visibility}).`;
        setTimeout(() => this.message = '', 3000);
      },
      error: (err) => this.error = err?.error?.message || 'Erreur de mise à jour de la visibilité.'
    });
  }

  generateShare(cert: PortfolioCertificate): void {
    this.portfolioService.generateShareLink(cert.id, this.learnerId).subscribe({
      next: (result) => {
        this.message = `Lien de partage généré avec succès.`;
        setTimeout(() => this.message = '', 3000);
        this.loadCertificates();
      },
      error: (err) => this.error = err?.error?.message || 'Impossible de générer le lien de partage.'
    });
  }

  revokeShare(cert: PortfolioCertificate): void {
    this.portfolioService.revokeShareLink(cert.id, this.learnerId).subscribe({
      next: () => {
        this.message = 'Lien de partage révoqué.';
        setTimeout(() => this.message = '', 3000);
        this.loadCertificates();
      },
      error: (err) => this.error = err?.error?.message || 'Impossible de révoquer le lien.'
    });
  }

  toggleFeatured(cert: PortfolioCertificate): void {
    this.portfolioService.updateFeatured(cert.id, this.learnerId, { featured: !cert.featured }).subscribe({
      next: (updated) => {
        this.replaceOne(updated);
        this.message = updated.featured ? 'Certificat mis en avant.' : 'Retiré des mis en avant.';
        setTimeout(() => this.message = '', 3000);
      },
      error: (err) => this.error = err?.error?.message || 'Impossible de modifier le statut mis en avant.'
    });
  }

  hideEntry(cert: PortfolioCertificate): void {
    this.portfolioService.hideFromPortfolio(cert.id, this.learnerId).subscribe({
      next: () => {
        this.message = 'Certificat archivé.';
        setTimeout(() => this.message = '', 3000);
        this.loadCertificates();
      },
      error: (err) => this.error = err?.error?.message || 'Impossible d\'archiver ce certificat.'
    });
  }

  restoreEntry(cert: PortfolioCertificate): void {
    this.portfolioService.restoreFromPortfolio(cert.id, this.learnerId).subscribe({
      next: () => {
        this.message = 'Certificat restauré dans le portfolio.';
        setTimeout(() => this.message = '', 3000);
        this.loadCertificates();
      },
      error: (err) => this.error = err?.error?.message || 'Impossible de restaurer ce certificat.'
    });
  }

  toggleArchived(): void {
    this.showArchived = !this.showArchived;
  }

  setSort(key: SortKey): void {
    if (this.sortKey === key) {
      this.sortDir = this.sortDir === 'asc' ? 'desc' : 'asc';
    } else {
      this.sortKey = key;
      this.sortDir = 'desc';
    }
  }

  sortIcon(key: SortKey): string {
    if (this.sortKey !== key) return 'bi-arrow-down-up';
    return this.sortDir === 'asc' ? 'bi-sort-up' : 'bi-sort-down';
  }

  clearFilters(): void {
    this.searchTerm = '';
    this.statusFilter = 'ALL';
    this.visibilityFilter = 'ALL';
  }

  get hasActiveFilters(): boolean {
    return this.searchTerm !== '' || this.statusFilter !== 'ALL' || this.visibilityFilter !== 'ALL';
  }

  private replaceOne(updated: PortfolioCertificate): void {
    const idx = this.certificates.findIndex(c => c.id === updated.id);
    if (idx > -1) this.certificates[idx] = updated;
  }

  private applySortToList(list: PortfolioCertificate[]): PortfolioCertificate[] {
    return [...list].sort((a, b) => {
      let valA: any = this.sortKey === 'publicViewCount' ? (a.publicViewCount ?? 0) : (a as any)[this.sortKey];
      let valB: any = this.sortKey === 'publicViewCount' ? (b.publicViewCount ?? 0) : (b as any)[this.sortKey];
      if (typeof valA === 'string') valA = valA.toLowerCase();
      if (typeof valB === 'string') valB = valB.toLowerCase();
      if (valA < valB) return this.sortDir === 'asc' ? -1 : 1;
      if (valA > valB) return this.sortDir === 'asc' ? 1 : -1;
      return 0;
    });
  }

  get featuredCertificates(): PortfolioCertificate[] {
    return this.certificates.filter(c => c.featured && !c.archived);
  }

  get displayedCertificates(): PortfolioCertificate[] {
    const q = this.searchTerm.trim().toLowerCase();
    const filtered = this.certificates.filter(c => {
      if (c.archived) return false;
      const matchStatus = this.statusFilter === 'ALL' || c.certificateStatus === this.statusFilter;
      const matchVisibility = this.visibilityFilter === 'ALL' || c.visibility === this.visibilityFilter;
      const matchSearch = !q
        || c.certificateTitle.toLowerCase().includes(q)
        || c.courseTitle.toLowerCase().includes(q);
      return matchStatus && matchVisibility && matchSearch;
    });
    return this.applySortToList(filtered);
  }

  get archivedCertificates(): PortfolioCertificate[] {
    return this.certificates.filter(c => c.archived);
  }

  get stats() {
    const active = this.certificates.filter(c => !c.archived);
    return {
      total: this.certificates.length,
      public: active.filter(c => c.visibility === 'PUBLIC').length,
      featured: active.filter(c => c.featured).length,
      archived: this.certificates.filter(c => c.archived).length,
      shared: active.filter(c => c.shareEnabled).length,
      totalViews: this.certificates.reduce((sum, c) => sum + (c.publicViewCount ?? 0), 0)
    };
  }
}
