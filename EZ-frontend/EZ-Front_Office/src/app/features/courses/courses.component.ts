// src/app/features/courses/courses.component.ts - FRONT OFFICE
import { Component, OnInit, AfterViewInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { BehaviorSubject, Observable, forkJoin } from 'rxjs';
import { CoursesService } from './services/courses.service';
import { AuthService } from '../../core/services/auth.service';
import { Formation, TrainingModule, Lesson } from './models/courses.model';

import { SuggestionButtonComponent } from '../suggestions/components/suggestion-button/suggestion-button.component';
import { SuggestionModalComponent } from '../suggestions/components/suggestion-modal/suggestion-modal.component';

import { QuizService } from './services/quiz.service';
import { Quiz } from './models/quiz';
import { QuizTakingComponent } from './components/quiz-taking/quiz-taking.component';
import { ReviewsComponent } from './components/reviews/reviews.component';
import { AvisService } from './services/avis.service';

@Component({
  selector: 'app-courses',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    SuggestionButtonComponent,
    SuggestionModalComponent,
    QuizTakingComponent,
    ReviewsComponent
  ],
  templateUrl: './courses.component.html',
  styleUrls: ['./courses.component.scss']
})
export class CoursesComponent implements OnInit, AfterViewInit {
  formations: Formation[] = [];

  // Ratings
  averageRatings: Map<number, number> = new Map();
  reviewCounts: Map<number, number> = new Map();

  showModal = false;
  selectedFormation: Formation | null = null;
  modules: TrainingModule[] = [];
  selectedModule: TrainingModule | null = null;
  lessons: Lesson[] = [];

  showQuizModal = false;
  selectedQuiz: Quiz | null = null;
  moduleQuizzes: Map<number, Quiz[]> = new Map();
  isLoadingQuizzes = false;

  showSuggestionModal = false;

  sortBy: string = 'default';
  isLoading = false;
  isLoadingModules = false;
  error: string | null = null;

  // Properties pour le PDF
  downloadError: string | null = null;
  downloadingPdfId: number | null = null;

  // Properties pour le Paiement
  isEnrolled = false;
  isProcessingPayment = false;
  paymentError: string | null = null;
  userEmail: string = '';

  // Notification modal (replaces native alert)
  notification = {
    visible: false,
    type: 'success' as 'success' | 'error' | 'warning',
    title: '',
    message: ''
  };
  private notifTimeout: any = null;

  constructor(
    private coursesService: CoursesService,
    private quizService: QuizService,
    private avisService: AvisService,
    private authService: AuthService,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.userEmail = this.normalizeEmail(this.authService.getUserEmail());
    this.loadFormations();
    this.checkStripeResult();
  }

  checkStripeResult(): void {
    this.route.queryParams.subscribe(params => {
      const success = params['success'];
      const sessionId = params['session_id'];
      const formationId = params['formationId'];
      
      if (success === 'true' && sessionId) {
        console.log('✅ Tentative de confirmation du paiement Stripe...');
        this.coursesService.confirmPayment(sessionId).subscribe({
          next: () => {
            console.log('🎉 Paiement confirmé et inscription activée !');
            const fid = formationId || localStorage.getItem('checkout_formationId');
            if (fid) {
              this.isLoading = true;
              this.coursesService.getActiveFormations().subscribe({
                next: (data) => {
                  this.formations = data.map((f) => ({
                    ...f,
                    duration: this.getDurationByLevel(f.level),
                    prerequisites: this.getPrerequisitesByTitle(f.title),
                    objectives: this.getObjectivesByTitle(f.title),
                    certificate: true,
                    project: f.level === 'Advanced'
                  }));
                  this.isLoading = false;

                  const formation = this.formations.find(f => f.id === +fid);
                  if (formation) {
                    this.openModal(formation);
                    this.checkEnrollment(+fid);
                    this.showNotification('success', '🎉 Paiement validé !', 'Félicitations ! Votre accès au cours a été débloqué avec succès.');
                  }

                  // Clean URL
                  this.router.navigate([], {
                    relativeTo: this.route,
                    queryParams: { success: null, session_id: null, formationId: null },
                    queryParamsHandling: 'merge'
                  });
                },
                error: () => { this.isLoading = false; }
              });
            }
          },
          error: (err) => {
            console.error('❌ Erreur lors de la confirmation du paiement:', err);
          }
        });
      }
    });
  }

  ngAfterViewInit(): void {
  }

  loadFormations(): void {
    this.isLoading = true;
    this.coursesService.getActiveFormations().subscribe({
      next: (data) => {
        this.formations = data.map((f) => ({
          ...f,
          duration: this.getDurationByLevel(f.level),
          prerequisites: this.getPrerequisitesByTitle(f.title),
          objectives: this.getObjectivesByTitle(f.title),
          certificate: true,
          project: f.level === 'Advanced'
        }));
        this.loadModulesAndLessons(() => {
          this.loadQuizzesForModules();
          this.loadAvisStats();
        });
        this.isLoading = false;
      },
      error: (err) => {
        console.error('❌ Erreur chargement formations:', err);
        this.error = 'Erreur de chargement des formations';
        this.isLoading = false;
      }
    });
  }

  loadModulesAndLessons(callback: () => void): void {
    let completedRequests = 0;
    let totalRequests = 0;

    this.formations.forEach(f => { if (f.id) totalRequests++; });

    if (totalRequests === 0) { callback(); return; }

    this.formations.forEach(formation => {
      if (formation.id) {
        this.coursesService.getModulesByFormation(formation.id).subscribe({
          next: (modules) => {
            formation.modules = modules;
            let lessonRequests = 0;
            let completedLessonRequests = 0;

            modules.forEach(module => {
              if (module.id) {
                lessonRequests++;
                this.coursesService.getLessonsByModule(module.id).subscribe({
                  next: (lessons) => {
                    module.lessons = lessons;
                    completedLessonRequests++;
                    if (completedLessonRequests === lessonRequests) {
                      completedRequests++;
                      if (completedRequests === totalRequests) callback();
                    }
                  },
                  error: () => {
                    completedLessonRequests++;
                    if (completedLessonRequests === lessonRequests) {
                      completedRequests++;
                      if (completedRequests === totalRequests) callback();
                    }
                  }
                });
              }
            });

            if (lessonRequests === 0) {
              completedRequests++;
              if (completedRequests === totalRequests) callback();
            }
          },
          error: () => {
            completedRequests++;
            if (completedRequests === totalRequests) callback();
          }
        });
      }
    });
  }

  loadQuizzesForModules(): void {
    this.isLoadingQuizzes = true;
    this.formations.forEach(formation => {
      (formation.modules || []).forEach(module => {
        if (module.id) {
          this.quizService.getPublishedQuizzesByModule(module.id).subscribe({
            next: (quizzes) => {
              const valid = quizzes.filter(q => q.questions && q.questions.length > 0);
              this.moduleQuizzes.set(module.id, valid);
            },
            error: (err) => console.error(`❌ Module ${module.id}:`, err)
          });
        }
      });
    });
    this.isLoadingQuizzes = false;
  }

  // ============ AVIS STATS ============

  loadAvisStats(): void {
    const ratingRequests: Observable<any>[] = [];
    
    this.formations.forEach(f => {
      if (f.id) {
        ratingRequests.push(this.avisService.getAverageRating(f.id));
        ratingRequests.push(this.avisService.getReviewsByFormation(f.id));
      }
    });

    if (ratingRequests.length > 0) {
      forkJoin(ratingRequests).subscribe({
        next: (results) => {
          let resIdx = 0;
          this.formations.forEach(f => {
            if (f.id) {
              const avg = results[resIdx++];
              const reviews = results[resIdx++];
              this.averageRatings.set(f.id, avg || 0);
              this.reviewCounts.set(f.id, reviews.length);
            }
          });
          if (this.sortBy === 'rating') {
            this.sortCourses('rating');
          }
        }
      });
    }
  }

  sortCourses(criteria: string): void {
    this.sortBy = criteria;
    if (criteria === 'rating') {
      this.formations.sort((a, b) => {
        const ratingA = this.averageRatings.get(a.id!) || 0;
        const ratingB = this.averageRatings.get(b.id!) || 0;
        return ratingB - ratingA;
      });
    } else {
      this.formations.sort((a, b) => (a.id || 0) - (b.id || 0));
    }
  }

  getRating(id: number): number {
    return Math.round((this.averageRatings.get(id) || 0) * 10) / 10;
  }

  getReviewCount(id: number): number {
    return this.reviewCounts.get(id) || 0;
  }

  // ============ QUIZ ============

  openQuiz(quiz: Quiz): void {
    this.selectedQuiz = quiz;
    this.showQuizModal = true;
  }

  closeQuizModal(): void {
    this.showQuizModal = false;
    this.selectedQuiz = null;
  }

  hasQuizzes(moduleId: number): boolean {
    return (this.moduleQuizzes.get(moduleId) || [])
      .filter(q => q.questions && q.questions.length > 0).length > 0;
  }

  getModuleQuizzes(moduleId: number): Quiz[] {
    return (this.moduleQuizzes.get(moduleId) || [])
      .filter(q => q.questions && q.questions.length > 0);
  }

  // ============ PDF ============

  hasPdf(lesson: Lesson): boolean {
    return !!(lesson.pdfUrl && lesson.pdfUrl.trim() !== '' && lesson.pdfUrl !== 'null');
  }

  getFileName(url: string): string {
    if (!url || url === 'null') return 'document.pdf';
    try {
      const parts = url.split('/');
      let fileName = parts[parts.length - 1] || 'document.pdf';
      const uuidRegex = /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}_/i;
      fileName = fileName.replace(uuidRegex, '');
      return fileName;
    } catch {
      return 'document.pdf';
    }
  }

  openPdf(lesson: Lesson): void {
    if (!this.hasPdf(lesson)) {
      this.downloadError = 'Aucun PDF disponible';
      return;
    }
    window.open(lesson.pdfUrl, '_blank');
  }

  downloadPdf(lesson: Lesson): void {
    if (!this.hasPdf(lesson)) {
      this.downloadError = 'Aucun PDF disponible';
      return;
    }
    
    this.downloadingPdfId = lesson.id || null;
    this.downloadError = null;
    
    const link = document.createElement('a');
    link.href = lesson.pdfUrl;
    link.download = this.getFileName(lesson.pdfUrl);
    link.target = '_blank';
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);
    
    setTimeout(() => {
      this.downloadingPdfId = null;
    }, 1000);
  }

  // ============ ENRICHISSEMENT ============

  private getDurationByLevel(level: string): string {
    switch (level?.toLowerCase()) {
      case 'beginner':     return '4 semaines';
      case 'intermediate': return '8 semaines';
      case 'advanced':     return '12 semaines';
      default:             return '6 semaines';
    }
  }

  private getPrerequisitesByTitle(title: string): string {
    if (title.toLowerCase().includes('spring'))  return 'Connaissances de base en Java';
    if (title.toLowerCase().includes('angular')) return 'Connaissances en JavaScript/TypeScript';
    if (title.toLowerCase().includes('docker'))  return 'Notions de base en Linux';
    return 'Aucun prérequis spécifique';
  }

  private getObjectivesByTitle(title: string): string[] {
    if (title.toLowerCase().includes('spring'))
      return ['Maîtriser Spring Boot', 'Créer des APIs REST', 'Gérer la sécurité', 'Déployer sur le cloud'];
    if (title.toLowerCase().includes('angular'))
      return ['Composants Angular', 'Services et HttpClient', 'Routing avancé', 'Forms et validation'];
    if (title.toLowerCase().includes('docker'))
      return ['Conteneuriser des applications', 'Orchestration avec K8s', 'CI/CD avec Docker', 'Gestion des volumes'];
    return ['Acquérir les compétences fondamentales', 'Mettre en pratique avec des projets', 'Obtenir une certification'];
  }

  // ============ MODALS ============

  openModal(formation: Formation): void {
    this.userEmail = this.normalizeEmail(this.authService.getUserEmail()); // Re-fetch to avoid stale empty values
    this.selectedFormation = formation;
    this.showModal = true;
    this.modules = formation.modules || [];
    this.selectedModule = null;
    this.lessons = [];
    this.downloadError = null;
    this.downloadingPdfId = null;
    this.paymentError = null;
    
    if (formation.id) {
      this.checkEnrollment(formation.id);
    }
  }

  checkEnrollment(formationId: number): void {
    // Use stored checkout email first (guest flow), then auth email, then fallback
    const emailToUse = this.normalizeEmail(
      localStorage.getItem('checkout_email')
      || this.userEmail
      || this.authService.getUserEmail()
      || 'student@ezlearning.tn'
    );
    
    this.coursesService.checkEnrollment(emailToUse, formationId).subscribe({
      next: (enrolled) => {
        this.isEnrolled = enrolled;
        console.log(`Inscription pour formation ${formationId} (${emailToUse}):`, enrolled);
      },
      error: (err) => {
        console.error('❌ Erreur vérification inscription:', err);
        this.isEnrolled = false;
      }
    });
  }

  unlockCourse(): void {
    if (!this.selectedFormation) return;
    
    this.isProcessingPayment = true;
    this.paymentError = null;

    // Store the email used so we can check enrollment after redirect
    const emailToUse = this.normalizeEmail(this.userEmail || this.authService.getUserEmail() || 'student@ezlearning.tn');
    localStorage.setItem('checkout_email', emailToUse);
    localStorage.setItem('checkout_formationId', String(this.selectedFormation.id));
    
    this.coursesService.createCheckoutSession(emailToUse, this.selectedFormation.id!).subscribe({
      next: (response) => {
        window.location.href = response.url;
      },
      error: (err) => {
        console.error('❌ Erreur Stripe:', err);
        this.paymentError = "Erreur lors de l'initialisation du paiement Stripe.";
        this.isProcessingPayment = false;
      }
    });
  }

  closeModal(): void {
    this.showModal = false;
    this.selectedFormation = null;
    this.modules = [];
    this.selectedModule = null;
    this.lessons = [];
    this.downloadError = null;
    this.downloadingPdfId = null;
    this.paymentError = null;
    this.isProcessingPayment = false;
  }

  loadModules(formationId: number): void {
    this.isLoadingModules = true;
    this.coursesService.getModulesByFormation(formationId).subscribe({
      next: (data) => { this.modules = data; this.isLoadingModules = false; },
      error: (err) => { console.error(err); this.isLoadingModules = false; }
    });
  }

  toggleModule(module: TrainingModule): void {
    if (this.selectedModule?.id === module.id) {
      this.selectedModule = null;
      this.lessons = [];
    } else {
      this.selectedModule = module;
      this.loadLessons(module.id);
    }
    this.downloadError = null;
    this.downloadingPdfId = null;
  }

  loadLessons(moduleId: number): void {
    this.isLoadingModules = true;
    this.coursesService.getLessonsByModule(moduleId).subscribe({
      next: (data) => {
        this.lessons = data;
        this.isLoadingModules = false;
      },
      error: (err) => { console.error(err); this.isLoadingModules = false; }
    });
  }

  showNotification(type: 'success' | 'error' | 'warning', title: string, message: string): void {
    if (this.notifTimeout) clearTimeout(this.notifTimeout);
    this.notification = { visible: true, type, title, message };
    this.notifTimeout = setTimeout(() => this.closeNotification(), 5000);
  }

  closeNotification(): void {
    this.notification.visible = false;
  }

  applyToFormation(formation: Formation): void {
    const email = this.normalizeEmail(this.authService.getUserEmail());
    if (!email) {
      this.showNotification('warning', 'Non connecté', "Veuillez vous connecter d'abord pour accéder à ce cours.");
      return;
    }

    this.isProcessingPayment = true;
    this.coursesService.createCheckoutSession(email, formation.id!).subscribe({
      next: (response) => { window.location.href = response.url; },
      error: (err) => {
        console.error('❌ Erreur Stripe:', err);
        this.showNotification('error', 'Erreur de paiement', "Une erreur s'est produite lors de l'initialisation du paiement. Veuillez réessayer.");
        this.isProcessingPayment = false;
      }
    });
  }

  openSuggestionModal(): void { this.showSuggestionModal = true; }
  closeSuggestionModal(): void { this.showSuggestionModal = false; }

  private normalizeEmail(email: string | null | undefined): string {
    return (email || '').trim().toLowerCase();
  }
}
