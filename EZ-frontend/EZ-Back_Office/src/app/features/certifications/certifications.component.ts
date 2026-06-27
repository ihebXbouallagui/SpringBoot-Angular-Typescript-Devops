import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { FormsModule } from '@angular/forms';
import { CertificationService, CertificationSummary, PageResult, CertificationAuditLog, NotificationRecord, QuizAttempt } from './services/certification.service';
import { Certification } from './models/certification';

@Component({
  selector: 'app-certifications',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, FormsModule],
  templateUrl: './certifications.component.html',
  styleUrls: ['./certifications.component.scss']
})
export class CertificationsComponent implements OnInit {

  certifications: Certification[] = [];

  selectedCertification: Certification | null = null;
  showDetailsModal = false;

  loading = false;
  error: string | null = null;

  showModal = false;
  isEditMode = false;

  certForm!: FormGroup;
  formModel: Certification = this.getEmptyCertification();
  apiValidationErrors: { [key: string]: string } = {};

  deleteConfirmId: number | null = null;
  deleteCertName: string | null = null;

  showAuditPanel = false;
  showNotificationsPanel = false;
  showAllNotificationsPanel = false;
  showQuizHistoryPanel = false;
  selectedCertForPanel: Certification | null = null;
  auditLogs: CertificationAuditLog[] = [];
  certNotifications: NotificationRecord[] = [];
  allNotifications: NotificationRecord[] = [];
  allQuizAttempts: QuizAttempt[] = [];
  certQuizAttempts: QuizAttempt[] = [];
  historiqueTab: 'audit' | 'quiz' = 'audit';
  successMessage: string | null = null;

  validCount = 0;
  expiredCount = 0;

  // advanced features
  summary: CertificationSummary | null = null;
  expiringSoon: Certification[] = [];
  searchTerm = '';

  // pagination & sorting
  page = 0;
  pageSize = 10;
  totalElements = 0;
  totalPages = 0;
  sortField: 'name' | 'issueDate' | 'expiryDate' = 'name';
  sortDir: 'asc' | 'desc' = 'asc';

  constructor(
    private certificationService: CertificationService,
    private fb: FormBuilder
  ) {}

  ngOnInit(): void {
    this.buildForm();
    this.loadCertifications();
    this.loadSummary();
    this.loadExpiringSoon();
  }

  private buildForm(): void {
    this.certForm = this.fb.group({
      name: ['', [Validators.required, Validators.maxLength(255)]],
      description: ['', [Validators.maxLength(1000)]],
      version: ['', [Validators.pattern(/^(\d+(\.\d+)*)?$/)]],
      validityDays: [365, [Validators.required, Validators.min(1)]],
      issueDate: [''],
      expiryDate: [''],
      ownerEmail: ['', [Validators.email]],
      quizTimeLimitMinutes: [10, [Validators.min(1)]],
      quizPassThreshold: [80, [Validators.min(1), Validators.max(100)]],
      quizMaxAttempts: [null, [Validators.min(1)]],
      quizCooldownMinutes: [null, [Validators.min(1)]],
      requireQuizForRenewal: [true],
      price: [0, [Validators.min(0)]],
      isPremium: [false]
    });
  }

  /* ================= DATA ================= */

  loadCertifications(): void {
    this.loading = true;

    const q = this.searchTerm.trim();
    if (q) {
      this.certificationService.searchCertifications(q).subscribe({
        next: data => {
          this.certifications = data || [];
          this.totalElements = this.certifications.length;
          this.totalPages = 1;
          this.calculateStats();
          this.loading = false;
        },
        error: () => {
          this.error = 'Erreur de recherche de certifications';
          this.loading = false;
        }
      });
      return;
    }

    const sort = `${this.sortField},${this.sortDir}`;
    this.certificationService.getCertificationsPage(this.page, this.pageSize, sort).subscribe({
      next: (pageResult: PageResult<Certification>) => {
        this.certifications = pageResult.content || [];
        this.totalElements = pageResult.totalElements;
        this.totalPages = pageResult.totalPages;
        this.calculateStats();
        this.loading = false;
      },
      error: () => {
        this.error = 'Erreur de chargement des certifications';
        this.loading = false;
      }
    });
  }

  loadSummary(days: number = 30): void {
    this.certificationService.getSummary(days).subscribe({
      next: (data) => this.summary = data,
      error: () => {} // keep silent in UI; fall back to local stats
    });
  }

  loadExpiringSoon(days: number = 30): void {
    this.certificationService.getExpiringSoon(days).subscribe({
      next: (data) => this.expiringSoon = data || [],
      error: () => {} // optional feature
    });
  }

  onSearchChange(): void {
    const q = this.searchTerm.trim();
    this.page = 0;
    this.loadCertifications();
  }

  calculateStats(): void {
    this.validCount =
      this.certifications.filter(c => !this.isExpired(c.expiryDate)).length;

    this.expiredCount =
      this.certifications.filter(c => this.isExpired(c.expiryDate)).length;
  }

  changePage(delta: number): void {
    const newPage = this.page + delta;
    if (newPage < 0 || newPage >= this.totalPages) {
      return;
    }
    this.page = newPage;
    this.loadCertifications();
  }

  setSort(field: 'name' | 'issueDate' | 'expiryDate'): void {
    if (this.sortField === field) {
      this.sortDir = this.sortDir === 'asc' ? 'desc' : 'asc';
    } else {
      this.sortField = field;
      this.sortDir = 'asc';
    }
    this.page = 0;
    this.loadCertifications();
  }

  /* ================= FORM ================= */

  getEmptyCertification(): Certification {
    return {
      name: '',
      description: '',
      version: '',
      validityDays: undefined,
      issueDate: '',
      expiryDate: '',
      ownerEmail: '',
      quizTimeLimitMinutes: 10,
      quizPassThreshold: 80,
      quizMaxAttempts: null ?? undefined,
      quizCooldownMinutes: null ?? undefined,
      requireQuizForRenewal: true,
      price: 0,
      isPremium: false
    };
  }

  openAddModal(): void {
    this.isEditMode = false;
    this.formModel = this.getEmptyCertification();
    this.certForm.reset({
      name: '',
      description: '',
      version: '',
      validityDays: 365,
      issueDate: '',
      expiryDate: '',
      ownerEmail: '',
      quizTimeLimitMinutes: 10,
      quizPassThreshold: 80,
      quizMaxAttempts: null,
      quizCooldownMinutes: null,
      requireQuizForRenewal: true,
      price: 0,
      isPremium: false
    });
    this.apiValidationErrors = {};
    this.showModal = true;
  }

  openEditModal(cert: Certification): void {
    this.isEditMode = true;
    this.formModel = { ...cert };
    this.certForm.patchValue({
      name: cert.name,
      description: cert.description || '',
      version: cert.version || '',
      validityDays: cert.validityDays ?? 365,
      issueDate: cert.issueDate || '',
      expiryDate: cert.expiryDate || '',
      ownerEmail: cert.ownerEmail || '',
      quizTimeLimitMinutes: cert.quizTimeLimitMinutes ?? 10,
      quizPassThreshold: cert.quizPassThreshold ?? 80,
      quizMaxAttempts: cert.quizMaxAttempts ?? null,
      quizCooldownMinutes: cert.quizCooldownMinutes ?? null,
      requireQuizForRenewal: cert.requireQuizForRenewal ?? true,
      price: cert.price ?? 0,
      isPremium: cert.isPremium ?? false
    });
    this.apiValidationErrors = {};
    this.showModal = true;
  }

  closeModal(): void {
    this.showModal = false;
    this.deleteConfirmId = null;
    this.deleteCertName = null;
    this.formModel = this.getEmptyCertification();
    this.apiValidationErrors = {};
  }

  saveCertification(): void {
    this.certForm.markAllAsTouched();
    if (this.certForm.invalid) return;

    this.formModel = { ...this.formModel, ...this.certForm.getRawValue() };
    this.apiValidationErrors = {};

    if (this.isEditMode && this.formModel.id) {
      this.updateCertification();
    } else {
      this.createCertification();
    }
  }

  createCertification(): void {
    this.certificationService.createCertification(this.formModel).subscribe({
      next: () => {
        this.loadCertifications();
        this.loadSummary();
        this.loadExpiringSoon();
        this.closeModal();
        this.showSuccess('Certification créée avec succès.');
      },
      error: (err) => {
        this.apiValidationErrors = err?.error?.errors || {};
        this.error = err?.error?.message || 'Erreur création certification';
      }
    });
  }

  updateCertification(): void {
    if (!this.formModel.id) return;

    this.certificationService
      .updateCertification(this.formModel.id, this.formModel)
      .subscribe({
        next: () => {
          this.loadCertifications();
          this.loadSummary();
          this.loadExpiringSoon();
          this.closeModal();
          this.showSuccess('Certification mise à jour.');
        },
        error: (err) => {
          this.apiValidationErrors = err?.error?.errors || {};
          this.error = err?.error?.message || 'Erreur mise à jour certification';
        }
      });
  }

  getFieldError(field: string): string {
    const ctrl = this.certForm?.get(field);
    if (!ctrl || !ctrl.touched || !ctrl.errors) return '';
    const err = ctrl.errors;
    if (err['required']) return 'Champ obligatoire';
    if (err['maxlength']) return `Max ${err['maxlength'].requiredLength} caractères`;
    if (err['min']) return `Minimum ${err['min'].min}`;
    if (err['email']) return 'Email invalide';
    if (err['pattern']) return 'Format invalide (ex: 1.0.0)';
    return '';
  }

  /* ================= DELETE ================= */

  confirmDelete(id: number, name?: string): void {
    this.deleteConfirmId = id;
    this.deleteCertName = name || null;
  }

  deleteCertification(id: number): void {
    this.certificationService.deleteCertification(id).subscribe({
      next: () => {
        this.loadCertifications();
        this.loadSummary();
        this.loadExpiringSoon();
        this.deleteConfirmId = null;
        this.deleteCertName = null;
        this.showSuccess('Certification supprimée avec succès.');
      },
      error: () => {
        this.error = 'Erreur suppression certification';
      }
    });
  }

  showSuccess(msg: string): void {
    this.successMessage = msg;
    setTimeout(() => this.successMessage = null, 4000);
  }

  /* ================= UTIL ================= */

  formatDate(date?: Date | string): string {
    if (!date) return '-';

    return new Date(date).toLocaleDateString('fr-FR');
  }

  isExpired(date?: Date | string): boolean {
    if (!date) return false;
    return new Date(date) < new Date();
  }

  trackById(index: number, cert: Certification): number {
    return cert.id ?? index;
  }

  /* ================= ACTIONS ================= */

  openDetails(cert: Certification): void {
    this.selectedCertification = cert;
    this.showDetailsModal = true;
  }

  closeDetails(): void {
    this.showDetailsModal = false;
    this.selectedCertification = null;
  }

  downloadDocument(id?: number): void {
    if (!id) return;

    this.certificationService.generateDocument(id).subscribe(blob => {
      const url = URL.createObjectURL(blob);
      const link = document.createElement('a');
      link.href = url;
      link.download = `certification-${id}.pdf`;
      link.click();
      URL.revokeObjectURL(url);
    });
  }

  renewCertification(id?: number): void {
    if (!id) return;

    this.certificationService.renewCertification(id).subscribe({
      next: () => {
        this.loadCertifications();
        this.loadSummary();
        this.loadExpiringSoon();
        this.showSuccess('Certification renouvelée.');
      },
      error: () => this.error = 'Erreur renouvellement'
    });
  }

  notifyExpiration(id?: number): void {
    if (!id) return;

    this.certificationService.sendExpirationNotification(id).subscribe({
      next: (msg) => {
        this.showSuccess(typeof msg === 'string' ? msg : 'Notification envoyée.');
        this.loadExpiringSoon();
        if (this.showNotificationsPanel && this.selectedCertForPanel?.id === id) {
          this.loadCertNotifications();
        }
        if (this.showAllNotificationsPanel) {
          this.loadAllNotifications();
        }
      },
      error: () => this.error = 'Erreur envoi notification'
    });
  }

  openHistorique(cert: Certification): void {
    this.selectedCertForPanel = cert;
    this.showAuditPanel = true;
    this.historiqueTab = 'audit';
    this.loadAuditLog();
    this.loadCertQuizAttempts();
  }

  closeHistorique(): void {
    this.showAuditPanel = false;
    this.selectedCertForPanel = null;
  }

  loadAuditLog(): void {
    if (!this.selectedCertForPanel?.id) return;
    this.certificationService.getAuditLog(this.selectedCertForPanel.id).subscribe({
      next: (logs) => this.auditLogs = logs || [],
      error: () => this.auditLogs = []
    });
  }

  loadCertQuizAttempts(): void {
    if (!this.selectedCertForPanel?.id) return;
    this.certificationService.getQuizAttemptsForCert(this.selectedCertForPanel.id).subscribe({
      next: (list) => this.certQuizAttempts = list || [],
      error: () => this.certQuizAttempts = []
    });
  }

  openQuizHistory(): void {
    this.showQuizHistoryPanel = true;
    this.loadAllQuizAttempts();
  }

  closeQuizHistory(): void {
    this.showQuizHistoryPanel = false;
  }

  loadAllQuizAttempts(): void {
    this.certificationService.getAllQuizAttempts().subscribe({
      next: (list) => this.allQuizAttempts = list || [],
      error: () => this.allQuizAttempts = []
    });
  }

  openNotifications(cert: Certification): void {
    this.selectedCertForPanel = cert;
    this.showNotificationsPanel = true;
    this.loadCertNotifications();
  }

  closeNotifications(): void {
    this.showNotificationsPanel = false;
    this.selectedCertForPanel = null;
  }

  loadCertNotifications(): void {
    if (!this.selectedCertForPanel?.id) return;
    this.certificationService.getNotificationsByCert(this.selectedCertForPanel.id).subscribe({
      next: (list) => this.certNotifications = list || [],
      error: () => this.certNotifications = []
    });
  }

  openAllNotifications(): void {
    this.showAllNotificationsPanel = true;
    this.loadAllNotifications();
  }

  closeAllNotifications(): void {
    this.showAllNotificationsPanel = false;
  }

  loadAllNotifications(): void {
    this.certificationService.getAllNotifications().subscribe({
      next: (list) => this.allNotifications = list || [],
      error: () => this.allNotifications = []
    });
  }
}
