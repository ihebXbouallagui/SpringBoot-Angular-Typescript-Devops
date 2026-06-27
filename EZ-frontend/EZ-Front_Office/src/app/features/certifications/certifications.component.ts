import { Component, OnInit, ViewChild, ElementRef, AfterViewChecked } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { FormsModule } from '@angular/forms';
import { Certification } from './models/certification';
import { CertificationService, QuizQuestion, QuizAnswer, QuizResult, QuizAttempt, NotificationRecord, CertificationAuditLog } from './services/certification.service';
import { CourseService, Course } from '../../core/services/course.service';
import { forkJoin } from 'rxjs';
import { expiryAfterIssueValidator } from './validators/certification.validators';
import { CourseCardComponent } from '../../shared/course-card/course-card.component';

@Component({
  selector: 'app-certifications',
  templateUrl: './certifications.component.html',
  styleUrls: ['./certifications.component.scss'],
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, FormsModule, RouterLink, CourseCardComponent]
})
export class CertificationsComponent implements OnInit, AfterViewChecked {

  certifications: Certification[] = [];
  certForm!: FormGroup;
  formCertification: Certification = this.emptyCertification();
  showForm = false;
  isEditing = false;
  searchTerm = '';
  notificationMessage = '';
  apiValidationErrors: { [key: string]: string } = {};

  // "My Certifications" mode (simple user context using email stored locally)
  viewMode: 'all' | 'mine' = 'all';
  myEmail = '';
  myStats = { total: 0, active: 0, expired: 0, expiringSoon: 0 };
  myExpiringSoon: Certification[] = [];
  myAttempts: QuizAttempt[] = [];
  lastAttemptByCert: { [certId: number]: QuizAttempt } = {};
  canRenewByCert: { [certId: number]: boolean } = {};

  // My Certifications filters & sorting
  statusFilter: 'all' | 'active' | 'expiringSoon' | 'expired' = 'all';
  techFilter: 'all' | 'angular' | 'spring' | 'cpp' | 'c' | 'english' | 'french' | 'other' = 'all';
  languageFilter: 'all' | 'fr' | 'en' | 'other' = 'all';
  sortOption: 'name' | 'expiryDate' | 'lastAttempt' | 'difficulty' = 'expiryDate';

  // Quiz-related state
  selectedCertificationForQuiz: Certification | null = null;
  /** Full question bank for the certification (authoring view). */
  quizAllQuestions: QuizQuestion[] = [];
  /** Questions for the current quiz attempt (max N). */
  quizQuestions: QuizQuestion[] = [];
  quizAnswers: { [questionId: number]: string } = {};
  quizResult: QuizResult | null = null;
  isSubmittingQuiz = false;

  // Quiz timer
  quizDurationSeconds = 600;
  quizRemainingSeconds = 0;
  quizHasExpired = false;
  private quizTimerId: any = null;

  // Quiz navigation & feedback
  currentQuestionIndex = 0;
  shuffledOptions: { [questionId: number]: { key: string; text: string }[] } = {};
  quizFeedback: { [questionId: number]: 'correct' | 'wrong' | 'unanswered' } = {};

  // Quiz question authoring (admin-style) state
  isManagingQuestions = false;
  editingQuestion: QuizQuestion | null = null;

  // Suggested courses when user doesn't pass
  suggestedCourses: Course[] = [];
  suggestedCoursesLoading = false;

  // Notifications & History panels
  showNotifications = false;
  showHistory = false;
  notificationsList: NotificationRecord[] = [];
  historyTab: 'quiz' | 'audit' = 'quiz';
  auditLogs: CertificationAuditLog[] = [];
  auditSelectedCertId: number | null = null;
  // Per-cert notifications
  perCertNotificationsCert: Certification | null = null;
  perCertNotificationsList: NotificationRecord[] = [];

  private readonly DRAFT_KEY = 'certification_form_draft';
  private readonly USER_EMAIL_KEY = 'current_user_email';
  private scrollToCertificateOnce = false;
  private readonly MAX_QUIZ_QUESTIONS = 5;

  @ViewChild('certificateBlock') certificateBlockRef?: ElementRef<HTMLDivElement>;

  constructor(
    private certificationService: CertificationService,
    private courseService: CourseService,
    private fb: FormBuilder
  ) {}

  get effectivePassThreshold(): number {
    if (this.selectedCertificationForQuiz?.quizPassThreshold != null) {
      return this.selectedCertificationForQuiz.quizPassThreshold;
    }
    return 80;
  }

  get quizTimeDisplay(): string {
    const total = Math.max(0, this.quizRemainingSeconds);
    const minutes = Math.floor(total / 60);
    const seconds = total % 60;
    const mm = minutes.toString().padStart(2, '0');
    const ss = seconds.toString().padStart(2, '0');
    return `${mm}:${ss}`;
  }

  get quizProgressPercent(): number {
    if (this.quizDurationSeconds <= 0) {
      return 0;
    }
    const used = this.quizDurationSeconds - this.quizRemainingSeconds;
    const ratio = used / this.quizDurationSeconds;
    return Math.min(100, Math.max(0, Math.round(ratio * 100)));
  }

  ngOnInit(): void {
    this.buildForm();
    this.loadMyEmail();
    this.loadCertifications();
    this.loadDraftFromStorage();
  }

  ngAfterViewChecked(): void {
    if (this.quizResult?.passed && this.certificateBlockRef?.nativeElement && !this.scrollToCertificateOnce) {
      this.scrollToCertificateOnce = true;
      setTimeout(() => {
        this.certificateBlockRef?.nativeElement?.scrollIntoView({ behavior: 'smooth', block: 'start' });
      }, 100);
    }
    if (!this.quizResult?.passed) this.scrollToCertificateOnce = false;
  }

  private buildForm(): void {
    this.certForm = this.fb.group({
      name: ['', [Validators.required, Validators.maxLength(255)]],
      description: ['', [Validators.maxLength(1000)]],
      version: ['', [Validators.pattern(/^(\d+(\.\d+)*)?$/)]],
      validityDays: [365, [Validators.required, Validators.min(1)]],
      issueDate: [''],
      expiryDate: [''],
      ownerEmail: ['', [Validators.email]]
    }, { validators: expiryAfterIssueValidator() });
  }

  loadCertifications(): void {
    if (this.viewMode === 'mine' && !this.myEmail) {
      this.certifications = [];
      this.myStats = { total: 0, active: 0, expired: 0, expiringSoon: 0 };
      this.myExpiringSoon = [];
      this.notificationMessage = 'Enter your email to load "My Certifications".';
      return;
    }

    const req$ = this.viewMode === 'mine' && this.myEmail
      ? this.certificationService.getCertificationsByOwnerEmail(this.myEmail)
      : this.certificationService.getAllCertifications();

    req$.subscribe({
      next: (data) => {
        this.certifications = data;
        if (this.viewMode === 'mine') {
          this.computeMyStats();
          this.loadMyQuizHistory();
        }
      },
      error: (error) => {
        this.notificationMessage = 'Error loading certifications: ' + (error?.error?.message || error.message);
        console.error('Error loading certifications:', error);
      }
    });
  }

  setViewMode(mode: 'all' | 'mine'): void {
    this.viewMode = mode;
    this.loadCertifications();
  }

  saveMyEmail(): void {
    this.myEmail = (this.myEmail || '').trim();
    localStorage.setItem(this.USER_EMAIL_KEY, this.myEmail);
    if (this.viewMode === 'mine') {
      this.loadCertifications();
    }
  }

  private loadMyEmail(): void {
    const stored = localStorage.getItem(this.USER_EMAIL_KEY);
    this.myEmail = stored ? stored : '';
  }

  private computeMyStats(): void {
    const total = this.certifications.length;
    const expired = this.certifications.filter(c => this.isExpired(c.expiryDate)).length;
    const active = total - expired;

    const expiringSoonDays = 30;
    const now = new Date();
    const soon = new Date();
    soon.setDate(soon.getDate() + expiringSoonDays);

    const expiringSoon = this.certifications.filter(c => {
      if (!c.expiryDate) return false;
      const d = new Date(c.expiryDate);
      return d > now && d <= soon;
    });

    this.myStats = {
      total,
      active,
      expired,
      expiringSoon: expiringSoon.length
    };
    this.myExpiringSoon = expiringSoon.slice(0, 5);
  }

  private loadMyQuizHistory(): void {
    if (!this.myEmail) {
      this.myAttempts = [];
      this.lastAttemptByCert = {};
      return;
    }

    this.certificationService.getQuizHistoryForUser(this.myEmail).subscribe({
      next: (attempts) => {
        this.myAttempts = attempts || [];
        this.lastAttemptByCert = {};
        for (const att of this.myAttempts) {
          const certId = att.certification.id;
          if (certId != null && this.lastAttemptByCert[certId] == null) {
            this.lastAttemptByCert[certId] = att;
          }
        }
        this.loadCanRenewForAll();
      },
      error: (error) => {
        console.error('Error loading quiz history', error);
      }
    });
  }

  private loadCanRenewForAll(): void {
    this.canRenewByCert = {};
    if (!this.myEmail) return;
    for (const cert of this.certifications) {
      if (cert.id) {
        this.certificationService.canRenew(cert.id, this.myEmail).subscribe({
          next: (can) => { this.canRenewByCert[cert.id!] = can; },
          error: () => { this.canRenewByCert[cert.id!] = false; }
        });
      }
    }
  }

  getLastAttempt(certId?: number): QuizAttempt | null {
    if (!certId) return null;
    return this.lastAttemptByCert[certId] || null;
  }

  // ===== Derived helpers for filters / badges =====

  getDaysUntilExpiry(cert: Certification): number | null {
    if (!cert.expiryDate) return null;
    const today = new Date();
    const expiry = new Date(cert.expiryDate);
    const diffMs = expiry.getTime() - today.getTime();
    return Math.floor(diffMs / (1000 * 60 * 60 * 24));
  }

  getStatus(cert: Certification): 'active' | 'expiringSoon' | 'expired' | 'noDates' {
    if (!cert.expiryDate) return 'noDates';
    const days = this.getDaysUntilExpiry(cert);
    if (days === null) return 'noDates';
    if (days < 0) return 'expired';
    if (days <= 30) return 'expiringSoon';
    return 'active';
  }

  getTechnology(cert: Certification): 'angular' | 'spring' | 'cpp' | 'c' | 'english' | 'french' | 'other' {
    const text = `${cert.name || ''} ${cert.description || ''}`.toLowerCase();
    if (text.includes('angular')) return 'angular';
    if (text.includes('spring')) return 'spring';
    if (text.includes('c++')) return 'cpp';
    if (text === 'c' || text.includes(' c ')) return 'c';
    if (text.includes('english') || text.includes('anglais')) return 'english';
    if (text.includes('français') || text.includes('francais') || text.includes('franc')) return 'french';
    return 'other';
  }

  getLanguage(cert: Certification): 'fr' | 'en' | 'other' {
    const text = `${cert.name || ''} ${cert.description || ''}`.toLowerCase();
    if (text.includes('english') || text.includes('anglais')) return 'en';
    if (text.includes('français') || text.includes('francais') || text.includes('franc')) return 'fr';
    return 'other';
  }

  getDifficulty(cert: Certification): 'Beginner' | 'Intermediate' | 'Advanced' | 'Unspecified' {
    const text = `${cert.name || ''} ${cert.description || ''}`.toLowerCase();
    if (text.includes('beginner') || text.includes('débutant') || text.includes('debutant')) {
      return 'Beginner';
    }
    if (text.includes('intermediate') || text.includes('intermédiaire') || text.includes('intermediaire')) {
      return 'Intermediate';
    }
    if (text.includes('advanced') || text.includes('avancé') || text.includes('avance')) {
      return 'Advanced';
    }
    return 'Unspecified';
  }

  canRenew(cert: Certification): boolean {
    if (!cert.id) return false;
    if (this.viewMode !== 'mine') return true;
    return this.canRenewByCert[cert.id] ?? false;
  }

  // ===== Autosave for certification form =====

  onFormChange(): void {
    if (this.certForm) {
      this.formCertification = { ...this.formCertification, ...this.certForm.getRawValue() };
      this.saveDraftToStorage();
    }
  }

  private saveDraftToStorage(): void {
    try {
      const payload = this.certForm ? { ...this.formCertification, ...this.certForm.getRawValue() } : { ...this.formCertification };
      localStorage.setItem(this.DRAFT_KEY, JSON.stringify(payload));
    } catch (e) {
      console.error('Error saving certification draft', e);
    }
  }

  private loadDraftFromStorage(): void {
    try {
      const stored = localStorage.getItem(this.DRAFT_KEY);
      if (stored) {
        const draft: Certification = JSON.parse(stored);
        this.formCertification = draft;
        this.certForm?.patchValue({
          name: draft.name,
          description: draft.description || '',
          version: draft.version || '',
          validityDays: draft.validityDays ?? 365,
          issueDate: draft.issueDate || '',
          expiryDate: draft.expiryDate || '',
          ownerEmail: draft.ownerEmail || ''
        });
        this.showForm = true;
        this.isEditing = !!draft.id;
        this.notificationMessage = 'Restored unsaved certification draft.';
      }
    } catch (e) {
      console.error('Error loading certification draft', e);
    }
  }

  private clearDraftFromStorage(): void {
    localStorage.removeItem(this.DRAFT_KEY);
  }

  // ===== Quiz logic =====

  startQuiz(cert: Certification): void {
    const email = (this.myEmail || '').trim();
    if (!email) {
      this.notificationMessage = 'Please enter your email (top right) before starting the quiz.';
      return;
    }

    this.selectedCertificationForQuiz = cert;
    this.quizResult = null;
    this.quizAnswers = {};
    this.quizFeedback = {};
    this.currentQuestionIndex = 0;
    this.isManagingQuestions = false;
    this.editingQuestion = null;
    this.quizHasExpired = false;
    this.quizAllQuestions = [];
    const minutes = cert.quizTimeLimitMinutes != null ? cert.quizTimeLimitMinutes : 10;
    this.quizDurationSeconds = Math.max(60, minutes * 60);
    this.quizRemainingSeconds = this.quizDurationSeconds;
    this.clearQuizTimer();

    this.certificationService.getQuizQuestions(cert.id!).subscribe({
      next: (questions) => {
        if (!questions || questions.length === 0) {
          this.notificationMessage = 'No quiz questions configured for this certification yet. Creating default questions...';
          this.seedDefaultQuestions();
        } else {
          this.quizAllQuestions = [...questions];
          this.prepareQuizViewModel(questions);
          this.startQuizTimer();
        }
      },
      error: (error) => {
        this.notificationMessage = 'Error loading quiz questions: ' + (error?.error?.message || error.message);
        console.error('Error loading quiz questions:', error);
      }
    });
  }

  selectAnswer(questionId: number, optionKey: string): void {
    this.quizAnswers[questionId] = optionKey;
  }

  submitQuiz(): void {
    if (!this.selectedCertificationForQuiz?.id) {
      return;
    }

    const attemptQuestions = this.quizQuestions.filter(q => q.id != null);
    const answers: QuizAnswer[] = attemptQuestions.map(q => ({
      questionId: q.id as number,
      selectedOption: (this.quizAnswers[q.id as number] || '').trim().toUpperCase()
    }));

    const emailToSend = (this.myEmail || '').trim();
    if (!emailToSend) {
      this.notificationMessage = 'Please enter your email (top right) so we can record your quiz attempt.';
      return;
    }

    this.clearQuizTimer();
    this.quizHasExpired = false;
    this.isSubmittingQuiz = true;
    this.certificationService.submitQuiz(this.selectedCertificationForQuiz.id, answers, emailToSend).subscribe({
      next: (result) => {
        this.quizResult = result;
        this.isSubmittingQuiz = false;
        this.notificationMessage = result.passed
          ? 'Congratulations! You passed the quiz.'
          : `You did not reach ${this.effectivePassThreshold}%. You can review and try again.`;
        this.buildQuizFeedback();
        if (!result.passed) {
          this.loadSuggestedCourses();
        } else {
          this.suggestedCourses = [];
        }
      },
      error: (error) => {
        this.isSubmittingQuiz = false;
        this.notificationMessage = 'Error submitting quiz: ' + (error?.error?.message || error.message);
        console.error('Error submitting quiz:', error);
      }
    });
  }

  resetQuiz(): void {
    this.scrollToCertificateOnce = false;
    this.clearQuizTimer();
    this.quizHasExpired = false;
    this.quizRemainingSeconds = 0;
    this.selectedCertificationForQuiz = null;
    this.quizAllQuestions = [];
    this.quizQuestions = [];
    this.quizAnswers = {};
    this.quizResult = null;
    this.isSubmittingQuiz = false;
    this.isManagingQuestions = false;
    this.editingQuestion = null;
    this.shuffledOptions = {};
    this.quizFeedback = {};
    this.currentQuestionIndex = 0;
    this.suggestedCourses = [];
  }

  loadSuggestedCourses(): void {
    this.suggestedCoursesLoading = true;
    this.suggestedCourses = [];
    const cert = this.selectedCertificationForQuiz;
    const searchTerm = cert ? this.getSuggestedCourseSearchTerm(cert) : '';
    if (searchTerm) {
      this.courseService.searchCourses(searchTerm).subscribe({
        next: (courses: Course[]) => {
          this.suggestedCourses = courses.slice(0, 4);
          this.suggestedCoursesLoading = false;
          if (this.suggestedCourses.length === 0) {
            this.courseService.getCourses().subscribe({
              next: (all: Course[]) => {
                this.suggestedCourses = all.slice(0, 4);
                this.suggestedCoursesLoading = false;
              },
              error: () => { this.suggestedCoursesLoading = false; }
            });
          }
        },
        error: () => {
          this.courseService.getCourses().subscribe({
            next: (all: Course[]) => {
              this.suggestedCourses = all.slice(0, 4);
              this.suggestedCoursesLoading = false;
            },
            error: () => { this.suggestedCoursesLoading = false; }
          });
        }
      });
    } else {
      this.courseService.getCourses().subscribe({
        next: (all: Course[]) => {
          this.suggestedCourses = all.slice(0, 4);
          this.suggestedCoursesLoading = false;
        },
        error: () => { this.suggestedCoursesLoading = false; }
      });
    }
  }

  private getSuggestedCourseSearchTerm(cert: Certification): string {
    const tech = this.getTechnology(cert);
    const map: { [key: string]: string } = {
      angular: 'Angular',
      spring: 'Spring',
      cpp: 'C++',
      c: 'C',
      english: 'English',
      french: 'Français'
    };
    return map[tech] || cert.name || '';
  }

  private startQuizTimer(): void {
    if (this.quizDurationSeconds <= 0) {
      return;
    }
    this.clearQuizTimer();
    this.quizHasExpired = false;
    this.quizTimerId = setInterval(() => {
      if (this.quizRemainingSeconds > 0) {
        this.quizRemainingSeconds--;
      }
      if (this.quizRemainingSeconds <= 0) {
        this.handleQuizTimeout();
      }
    }, 1000);
  }

  private clearQuizTimer(): void {
    if (this.quizTimerId != null) {
      clearInterval(this.quizTimerId);
      this.quizTimerId = null;
    }
  }

  private handleQuizTimeout(): void {
    this.clearQuizTimer();
    if (this.quizResult || !this.selectedCertificationForQuiz) {
      return;
    }
    this.quizRemainingSeconds = 0;
    this.quizHasExpired = true;
    this.notificationMessage = 'Le temps du quiz est écoulé. Vos réponses sont envoyées automatiquement.';
    this.submitQuiz();
  }

  private prepareQuizViewModel(questions: QuizQuestion[]): void {
    const shuffled = this.shuffleArray([...questions]);
    const max = Math.max(1, this.MAX_QUIZ_QUESTIONS);
    this.quizQuestions = shuffled.slice(0, Math.min(max, shuffled.length));
    this.shuffledOptions = {};
    for (const q of this.quizQuestions) {
      if (!q.id) {
        continue;
      }
      const base = [
        { key: 'A', text: q.optionA },
        { key: 'B', text: q.optionB },
        { key: 'C', text: q.optionC },
        { key: 'D', text: q.optionD }
      ];
      this.shuffledOptions[q.id] = this.shuffleArray(base);
    }
    this.currentQuestionIndex = 0;
  }

  private shuffleArray<T>(arr: T[]): T[] {
    const copy = [...arr];
    for (let i = copy.length - 1; i > 0; i--) {
      const j = Math.floor(Math.random() * (i + 1));
      [copy[i], copy[j]] = [copy[j], copy[i]];
    }
    return copy;
  }

  private buildQuizFeedback(): void {
    this.quizFeedback = {};
    if (!this.quizQuestions || !this.quizQuestions.length) {
      return;
    }
    for (const q of this.quizQuestions) {
      if (!q.id) continue;
      const user = (this.quizAnswers[q.id] || '').trim().toUpperCase();
      const correct = (q.correctOption || '').trim().toUpperCase();
      if (!user) {
        this.quizFeedback[q.id] = 'unanswered';
      } else if (user === correct) {
        this.quizFeedback[q.id] = 'correct';
      } else {
        this.quizFeedback[q.id] = 'wrong';
      }
    }
  }

  // Quiz navigation helpers
  goToQuestion(index: number): void {
    if (index < 0 || index >= this.quizQuestions.length) return;
    this.currentQuestionIndex = index;
  }

  nextQuestion(): void {
    if (this.currentQuestionIndex + 1 < this.quizQuestions.length) {
      this.currentQuestionIndex++;
    }
  }

  prevQuestion(): void {
    if (this.currentQuestionIndex > 0) {
      this.currentQuestionIndex--;
    }
  }

  isQuestionAnswered(questionId: number): boolean {
    return !!this.quizAnswers[questionId];
  }

  getQuestionFeedbackClass(questionId: number): string {
    const status = this.quizFeedback[questionId];
    if (status === 'correct') return 'question-dot--correct';
    if (status === 'wrong') return 'question-dot--wrong';
    if (status === 'unanswered') return 'question-dot--unanswered';
    return '';
  }

  getOptionTextForKey(q: QuizQuestion, key: string): string {
    if (key === 'A') return q.optionA;
    if (key === 'B') return q.optionB;
    if (key === 'C') return q.optionC;
    if (key === 'D') return q.optionD;
    return '';
  }

  printCertificate(): void {
    window.print();
  }

  // ===== Default quiz questions seeding =====

  seedDefaultQuestions(): void {
    if (!this.selectedCertificationForQuiz?.id) {
      return;
    }

    const defaults = this.buildDefaultQuestions(this.selectedCertificationForQuiz);
    if (!defaults || defaults.length === 0) {
      this.notificationMessage = 'No default questions configured for this certification name.';
      return;
    }

    const certId = this.selectedCertificationForQuiz.id;
    const requests = defaults.map(q =>
      this.certificationService.createQuizQuestion(certId, q)
    );

    forkJoin(requests).subscribe({
      next: (created) => {
        this.quizAllQuestions = [...created];
        this.prepareQuizViewModel(created);
        this.quizRemainingSeconds = this.quizDurationSeconds;
        this.startQuizTimer();
        this.notificationMessage = 'Default quiz questions created successfully.';
      },
      error: (error) => {
        this.notificationMessage = 'Error creating default quiz questions: ' + (error?.error?.message || error.message);
        console.error('Error creating default quiz questions:', error);
      }
    });
  }

  private buildDefaultQuestions(cert: Certification): QuizQuestion[] {
    const name = (cert.name || '').toLowerCase();

    if (name.includes('angular')) {
      return [
        {
          questionText: 'What is the purpose of @Component in Angular?',
          optionA: 'To define a service',
          optionB: 'To define a module',
          optionC: 'To define a component with template, styles, and selector',
          optionD: 'To define a route',
          correctOption: 'C'
        },
        {
          questionText: 'Which command creates a new component with the Angular CLI?',
          optionA: 'ng new component',
          optionB: 'ng g c component-name',
          optionC: 'ng create component-name',
          optionD: 'ng add component-name',
          correctOption: 'B'
        },
        {
          questionText: 'Which directive is used for conditional rendering?',
          optionA: '*ngFor',
          optionB: '*ngIf',
          optionC: '[ngClass]',
          optionD: '[(ngModel)]',
          correctOption: 'B'
        },
        {
          questionText: 'What does [(ngModel)] provide?',
          optionA: 'One-way data binding',
          optionB: 'Event binding',
          optionC: 'Two-way data binding',
          optionD: 'Style binding',
          correctOption: 'C'
        },
        {
          questionText: 'Where are application routes usually defined in a standalone setup?',
          optionA: 'In main.ts only',
          optionB: 'In the component template',
          optionC: 'In a routes file like app.routes.ts',
          optionD: 'In index.html',
          correctOption: 'C'
        }
      ];
    }

    if (name.includes('spring')) {
      return [
        {
          questionText: 'What is the default embedded server for Spring Boot Web starter?',
          optionA: 'Jetty',
          optionB: 'Tomcat',
          optionC: 'Undertow',
          optionD: 'Netty',
          correctOption: 'B'
        },
        {
          questionText: 'Which annotation marks the main class of a Spring Boot application?',
          optionA: '@SpringApplication',
          optionB: '@SpringBoot',
          optionC: '@SpringBootApplication',
          optionD: '@EnableBoot',
          correctOption: 'C'
        },
        {
          questionText: 'Which annotation is used to expose a REST endpoint returning JSON?',
          optionA: '@Controller',
          optionB: '@RestController',
          optionC: '@Service',
          optionD: '@Repository',
          correctOption: 'B'
        },
        {
          questionText: 'Where do you usually configure application properties?',
          optionA: 'pom.xml only',
          optionB: 'application.properties or application.yml',
          optionC: 'server.properties',
          optionD: 'config.json',
          correctOption: 'B'
        },
        {
          questionText: 'Which annotation is used for dependency injection?',
          optionA: '@Autowired',
          optionB: '@InjectBean',
          optionC: '@Wire',
          optionD: '@ComponentScan',
          correctOption: 'A'
        }
      ];
    }

    if (name.includes('c++')) {
      return [
        {
          questionText: 'What does RAII stand for in C++?',
          optionA: 'Resource Allocation Is Immediate',
          optionB: 'Resource Acquisition Is Initialization',
          optionC: 'Runtime Allocation Is Initialization',
          optionD: 'Rapid Allocation Inheritance Interface',
          correctOption: 'B'
        },
        {
          questionText: 'Which keyword prevents a class from being inherited in modern C++?',
          optionA: 'private',
          optionB: 'sealed',
          optionC: 'final',
          optionD: 'static',
          correctOption: 'C'
        },
        {
          questionText: 'Which of these is a correct way to create a std::unique_ptr<int>?',
          optionA: 'std::unique_ptr<int> p(new int(5));',
          optionB: 'std::unique_ptr<int> p = make_unique(5);',
          optionC: 'unique<int> p(5);',
          optionD: 'std::smart_ptr<int> p(5);',
          correctOption: 'A'
        },
        {
          questionText: 'What is function overloading?',
          optionA: 'Having multiple functions with the same name but different parameters',
          optionB: 'Calling a function from another function',
          optionC: 'Using too much memory in a function',
          optionD: 'Defining a function inside a class',
          correctOption: 'A'
        },
        {
          questionText: 'Which container preserves insertion order and allows fast push_back?',
          optionA: 'std::vector',
          optionB: 'std::set',
          optionC: 'std::map',
          optionD: 'std::priority_queue',
          correctOption: 'A'
        }
      ];
    }

    if (name === 'c' || name.includes(' c ')) {
      return [
        {
          questionText: 'What does printf return on success?',
          optionA: 'Always 0',
          optionB: 'The number of characters printed',
          optionC: '1 on success, -1 on failure',
          optionD: 'Nothing (void)',
          correctOption: 'B'
        },
        {
          questionText: 'Which header is required for malloc?',
          optionA: 'stdio.h',
          optionB: 'stdlib.h',
          optionC: 'string.h',
          optionD: 'memory.h',
          correctOption: 'B'
        },
        {
          questionText: 'What is the result of sizeof(char) in C (on any standard platform)?',
          optionA: '1 bit',
          optionB: '2 bytes',
          optionC: '1 byte',
          optionD: 'Depends on the compiler',
          correctOption: 'C'
        },
        {
          questionText: 'Which of these correctly declares a pointer to int?',
          optionA: 'int p;',
          optionB: 'int *p;',
          optionC: 'int &p;',
          optionD: 'pointer int p;',
          correctOption: 'B'
        },
        {
          questionText: 'Which is true about standard C arrays?',
          optionA: 'They can change size at runtime',
          optionB: 'They are stored on disk',
          optionC: 'Their size must be known at compile time',
          optionD: 'They automatically resize when full',
          correctOption: 'C'
        }
      ];
    }

    if (name.includes('franc') || name.includes('français') || name.includes('francais')) {
      return [
        {
          questionText: 'Quel est le féminin de "acteur" ?',
          optionA: 'actrice',
          optionB: 'actricee',
          optionC: 'acteurre',
          optionD: 'actrisse',
          correctOption: 'A'
        },
        {
          questionText: 'Quelle phrase est correctement orthographiée ?',
          optionA: 'Ils ont manger au restaurant.',
          optionB: 'Ils on mangé au restaurant.',
          optionC: 'Ils ont mangé au restaurant.',
          optionD: 'Ils ont mangés au restaurant.',
          correctOption: 'C'
        },
        {
          questionText: 'Quel est le synonyme de "rapide" ?',
          optionA: 'lent',
          optionB: 'vif',
          optionC: 'lourd',
          optionD: 'faible',
          correctOption: 'B'
        },
        {
          questionText: 'Quel temps est utilisé dans la phrase "Quand j’etais petit, je jouais au foot." ?',
          optionA: 'Passé composé',
          optionB: 'Imparfait',
          optionC: 'Futur simple',
          optionD: 'Plus-que-parfait',
          correctOption: 'B'
        },
        {
          questionText: 'Quelle forme est correcte ?',
          optionA: 'Nous allions partir.',
          optionB: 'Nous allé partir.',
          optionC: 'Nous va partir.',
          optionD: 'Nous partirons aller.',
          correctOption: 'A'
        }
      ];
    }

    if (name.includes('english') || name.includes('anglais')) {
      return [
        {
          questionText: 'Choose the correct sentence.',
          optionA: 'He don’t like coffee.',
          optionB: 'He doesn’t likes coffee.',
          optionC: 'He doesn’t like coffee.',
          optionD: 'He not like coffee.',
          correctOption: 'C'
        },
        {
          questionText: 'What is the past simple of "go"?',
          optionA: 'goed',
          optionB: 'go',
          optionC: 'going',
          optionD: 'went',
          correctOption: 'D'
        },
        {
          questionText: 'Which word is a noun?',
          optionA: 'quickly',
          optionB: 'happiness',
          optionC: 'run',
          optionD: 'blue',
          correctOption: 'B'
        },
        {
          questionText: 'Choose the correct preposition: "I’m interested ___ programming."',
          optionA: 'on',
          optionB: 'in',
          optionC: 'at',
          optionD: 'about',
          correctOption: 'B'
        },
        {
          questionText: 'Which sentence uses the present perfect?',
          optionA: 'I have seen this movie.',
          optionB: 'I see this movie.',
          optionC: 'I am seeing this movie.',
          optionD: 'I saw this movie yesterday.',
          correctOption: 'A'
        }
      ];
    }

    return [];
  }

  // ===== Quiz question authoring (create / edit / delete) =====

  beginManageQuestions(): void {
    this.isManagingQuestions = true;
    if (!this.editingQuestion) {
      this.startNewQuestion();
    }
  }

  startNewQuestion(): void {
    this.editingQuestion = {
      questionText: '',
      optionA: '',
      optionB: '',
      optionC: '',
      optionD: '',
      correctOption: 'A'
    };
  }

  editExistingQuestion(q: QuizQuestion): void {
    this.isManagingQuestions = true;
    this.editingQuestion = { ...q };
  }

  saveQuestion(): void {
    if (!this.selectedCertificationForQuiz?.id || !this.editingQuestion) {
      return;
    }

    const payload: QuizQuestion = {
      ...this.editingQuestion,
      questionText: (this.editingQuestion.questionText || '').trim(),
      optionA: (this.editingQuestion.optionA || '').trim(),
      optionB: (this.editingQuestion.optionB || '').trim(),
      optionC: (this.editingQuestion.optionC || '').trim(),
      optionD: (this.editingQuestion.optionD || '').trim(),
      correctOption: this.editingQuestion.correctOption || 'A'
    };

    if (!payload.questionText || !payload.optionA || !payload.optionB || !payload.optionC || !payload.optionD) {
      this.notificationMessage = 'Please fill in the question text and all four options.';
      return;
    }

    const isUpdate = !!payload.id;
    const certId = this.selectedCertificationForQuiz.id;

    const req$ = isUpdate
      ? this.certificationService.updateQuizQuestion(certId, payload)
      : this.certificationService.createQuizQuestion(certId, payload);

    req$.subscribe({
      next: (saved) => {
        if (isUpdate) {
          const index = this.quizAllQuestions.findIndex(q => q.id === saved.id);
          if (index > -1) {
            this.quizAllQuestions[index] = saved;
          }
          this.notificationMessage = 'Quiz question updated successfully.';
        } else {
          this.quizAllQuestions = [...this.quizAllQuestions, saved];
          this.notificationMessage = 'Quiz question created successfully.';
        }
        this.startNewQuestion();
      },
      error: (error) => {
        this.notificationMessage = 'Error saving quiz question: ' + (error?.error?.message || error.message);
        console.error('Error saving quiz question:', error);
      }
    });
  }

  deleteQuestion(question: QuizQuestion): void {
    if (!this.selectedCertificationForQuiz?.id || !question.id) {
      return;
    }

    this.certificationService.deleteQuizQuestion(this.selectedCertificationForQuiz.id, question.id).subscribe({
      next: () => {
        this.quizAllQuestions = this.quizAllQuestions.filter(q => q.id !== question.id);
        this.quizQuestions = this.quizQuestions.filter(q => q.id !== question.id);
        this.notificationMessage = 'Quiz question deleted successfully.';
        if (this.editingQuestion?.id === question.id) {
          this.startNewQuestion();
        }
      },
      error: (error) => {
        this.notificationMessage = 'Error deleting quiz question: ' + (error?.error?.message || error.message);
        console.error('Error deleting quiz question:', error);
      }
    });
  }

  emptyCertification(): Certification {
    return {
      name: '',
      description: '',
      version: '',
      validityDays: 365,
      issueDate: '',
      expiryDate: '',
      ownerEmail: ''
    };
  }

  get filteredCertifications(): Certification[] {
    let list = [...this.certifications];

    // Search
    if (this.searchTerm) {
      const term = this.searchTerm.toLowerCase();
      list = list.filter(c =>
        c.name?.toLowerCase().includes(term) ||
        c.description?.toLowerCase().includes(term) ||
        c.version?.toLowerCase().includes(term) ||
        c.ownerEmail?.toLowerCase().includes(term)
      );
    }

    // Status filter (only really useful in "mine" mode, but applied in general)
    if (this.statusFilter !== 'all') {
      list = list.filter(c => this.getStatus(c) === this.statusFilter);
    }

    // Technology filter
    if (this.techFilter !== 'all') {
      list = list.filter(c => this.getTechnology(c) === this.techFilter);
    }

    // Language filter
    if (this.languageFilter !== 'all') {
      list = list.filter(c => this.getLanguage(c) === this.languageFilter);
    }

    // Sorting
    list.sort((a, b) => {
      if (this.sortOption === 'name') {
        return (a.name || '').localeCompare(b.name || '');
      }

      if (this.sortOption === 'expiryDate') {
        const da = a.expiryDate ? new Date(a.expiryDate).getTime() : 0;
        const db = b.expiryDate ? new Date(b.expiryDate).getTime() : 0;
        return da - db;
      }

      if (this.sortOption === 'lastAttempt') {
        const la = this.getLastAttempt(a.id || 0)?.attemptedAt
          ? new Date(this.getLastAttempt(a.id || 0)!.attemptedAt).getTime()
          : 0;
        const lb = this.getLastAttempt(b.id || 0)?.attemptedAt
          ? new Date(this.getLastAttempt(b.id || 0)!.attemptedAt).getTime()
          : 0;
        return lb - la; // most recent first
      }

      if (this.sortOption === 'difficulty') {
        const order: { [k: string]: number } = { 'Beginner': 1, 'Intermediate': 2, 'Advanced': 3, 'Unspecified': 4 };
        return (order[this.getDifficulty(a)] || 99) - (order[this.getDifficulty(b)] || 99);
      }

      return 0;
    });

    return list;
  }

  formatDate(date?: string): string {
    if (!date) return '';
    return new Date(date).toLocaleDateString();
  }

  isExpired(expiryDate?: string): boolean {
    if (!expiryDate) return false;
    return new Date(expiryDate) < new Date();
  }

  createCertification(): void {
    this.certForm.markAllAsTouched();
    if (this.certForm.invalid) return;
    this.formCertification = this.certForm.getRawValue() as Certification;
    this.apiValidationErrors = {};
    this.certificationService.createCertification(this.formCertification).subscribe({
      next: (newCert) => {
        this.certifications.push(newCert);
        this.notificationMessage = `Certification "${newCert.name}" created successfully!`;
        this.resetForm();
      },
      error: (error) => {
        this.handleApiError(error);
      }
    });
  }

  editCertification(cert: Certification): void {
    this.formCertification = { ...cert };
    this.certForm.patchValue({
      name: cert.name,
      description: cert.description || '',
      version: cert.version || '',
      validityDays: cert.validityDays ?? 365,
      issueDate: cert.issueDate || '',
      expiryDate: cert.expiryDate || '',
      ownerEmail: cert.ownerEmail || ''
    });
    this.isEditing = true;
    this.showForm = true;
    this.apiValidationErrors = {};
  }

  updateCertification(): void {
    this.certForm.markAllAsTouched();
    if (this.certForm.invalid || !this.formCertification.id) return;
    this.formCertification = { ...this.formCertification, ...this.certForm.getRawValue() };
    this.apiValidationErrors = {};
    const id = this.formCertification.id!;
    this.certificationService.updateCertification(id, this.formCertification).subscribe({
      next: (updatedCert) => {
        const index = this.certifications.findIndex(c => c.id === updatedCert.id);
        if (index > -1) {
          this.certifications[index] = updatedCert;
        }
        this.notificationMessage = `Certification "${updatedCert.name}" updated successfully!`;
        this.resetForm();
      },
      error: (error) => {
        this.handleApiError(error);
      }
    });
  }

  private handleApiError(error: any): void {
    this.apiValidationErrors = error?.error?.errors || {};
    const msg = error?.error?.message || error.message;
    const errStr = Object.keys(this.apiValidationErrors).length
      ? Object.entries(this.apiValidationErrors).map(([k, v]) => `${k}: ${v}`).join('; ')
      : msg;
    this.notificationMessage = 'Erreur: ' + errStr;
  }

  getFieldError(field: string): string {
    const ctrl = this.certForm?.get(field);
    if (!ctrl || !ctrl.touched || !ctrl.errors) return '';
    const err = ctrl.errors;
    if (err['required']) return 'Champ obligatoire';
    if (err['maxlength']) return `Max ${err['maxlength'].requiredLength} caractères`;
    if (err['min']) return `Minimum ${err['min'].min}`;
    if (err['email']) return 'Email invalide';
    if (err['pattern']) return 'Format invalide (ex: 1.0 ou 1.0.0)';
    return '';
  }

  getFormError(): string {
    const err = this.certForm?.errors;
    if (!err || !this.certForm?.touched) return '';
    return err['expiryAfterIssue'] || '';
  }

  deleteCertification(id: number): void {
    this.certificationService.deleteCertification(id).subscribe({
      next: () => {
        this.certifications = this.certifications.filter(c => c.id !== id);
        this.notificationMessage = 'Certification deleted successfully!';
      },
      error: (error) => {
        this.notificationMessage = 'Error deleting certification: ' + (error?.error?.message || error.message);
        console.error('Error deleting certification:', error);
      }
    });
  }

  openAddForm(): void {
    this.formCertification = this.emptyCertification();
    this.certForm?.reset({ name: '', description: '', version: '', validityDays: 365, issueDate: '', expiryDate: '', ownerEmail: '' });
    this.isEditing = false;
    this.showForm = true;
    this.apiValidationErrors = {};
  }

  resetForm(): void {
    this.formCertification = this.emptyCertification();
    this.certForm?.reset({ name: '', description: '', version: '', validityDays: 365, issueDate: '', expiryDate: '', ownerEmail: '' });
    this.isEditing = false;
    this.showForm = false;
    this.apiValidationErrors = {};
    this.clearDraftFromStorage();
  }

  downloadDocument(id: number, name: string): void {
    this.certificationService.downloadDocument(id).subscribe({
      next: (blob) => {
        const url = window.URL.createObjectURL(blob);
        const link = document.createElement('a');
        link.href = url;
        link.download = `${name}.pdf`;
        link.style.display = 'none';
        document.body.appendChild(link);
        link.click();
        document.body.removeChild(link);
        window.URL.revokeObjectURL(url);
        this.notificationMessage = `Document "${name}" downloaded successfully!`;
      },
      error: (error) => {
        this.notificationMessage = 'Error downloading document: ' + (error?.error?.message || error.message);
        console.error('Error downloading document:', error);
      }
    });
  }

  checkExpired(id: number): void {
    this.certificationService.checkIfExpired(id).subscribe({
      next: (isExpired) => {
        this.notificationMessage = isExpired ? 'This certification has expired' : 'This certification is still valid';
      },
      error: (error) => {
        this.notificationMessage = 'Error checking expiration: ' + (error?.error?.message || error.message);
        console.error('Error checking expiration:', error);
      }
    });
  }

  renewCertification(id: number): void {
    const email = this.viewMode === 'mine' ? this.myEmail : undefined;
    this.certificationService.renewCertification(id, email).subscribe({
      next: (renewedCert) => {
        const index = this.certifications.findIndex(c => c.id === renewedCert.id);
        if (index > -1) {
          this.certifications[index] = renewedCert;
        }
        if (this.viewMode === 'mine') this.loadCanRenewForAll();
        this.notificationMessage = `Certification "${renewedCert.name}" renewed successfully!`;
      },
      error: (error) => {
        this.notificationMessage = error?.error?.message || error.message || 'Error renewing certification';
      }
    });
  }

  notifyExpiration(id: number): void {
    this.certificationService.notifyExpiration(id).subscribe({
      next: (message) => {
        this.notificationMessage = typeof message === 'string' ? message : 'Notification enregistrée.';
        if (this.showNotifications) this.loadNotifications();
      },
      error: (error) => {
        this.notificationMessage = 'Erreur: ' + (error?.error?.message || error.message);
      }
    });
  }

  openNotifications(): void {
    if (!this.myEmail?.trim()) {
      this.notificationMessage = 'Entrez votre email pour voir les notifications.';
      return;
    }
    this.perCertNotificationsCert = null;
    this.showNotifications = true;
    this.loadNotifications();
  }

  closeNotifications(): void {
    this.showNotifications = false;
  }

  loadNotifications(): void {
    if (!this.myEmail?.trim()) return;
    this.certificationService.getNotificationsByEmail(this.myEmail).subscribe({
      next: (list) => { this.notificationsList = list || []; },
      error: () => { this.notificationsList = []; }
    });
  }

  openPerCertNotifications(cert: Certification): void {
    if (!cert.id) return;
    this.perCertNotificationsCert = cert;
    this.showNotifications = true;
    this.certificationService.getNotifications(cert.id).subscribe({
      next: (list) => { this.perCertNotificationsList = list || []; },
      error: () => { this.perCertNotificationsList = []; }
    });
  }

  closePerCertNotifications(): void {
    this.perCertNotificationsCert = null;
    this.showNotifications = false;
  }

  openHistory(): void {
    this.showHistory = true;
    if (this.myEmail?.trim()) {
      this.loadMyQuizHistory();
    }
    this.historyTab = 'quiz';
    this.auditSelectedCertId = null;
    this.auditLogs = [];
  }

  closeHistory(): void {
    this.showHistory = false;
  }

  loadAuditForSelectedCert(): void {
    if (!this.auditSelectedCertId) {
      this.auditLogs = [];
      return;
    }
    this.certificationService.getAuditLog(this.auditSelectedCertId).subscribe({
      next: (logs) => { this.auditLogs = logs || []; },
      error: () => { this.auditLogs = []; }
    });
  }

  openPerCertAudit(cert: Certification): void {
    this.showHistory = true;
    this.historyTab = 'audit';
    this.auditSelectedCertId = cert.id ?? null;
    this.loadAuditForSelectedCert();
  }
}
