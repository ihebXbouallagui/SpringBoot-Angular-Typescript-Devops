import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { CourseService, PageResponse } from './services/course.service';
import { Formation, TrainingModule, Lesson } from './models/formation';
import { SuggestionAdminService } from '../suggestions/services/suggestion-admin.service';
import { QuizListComponent } from './components/quiz-list/quiz-list.component';
import { AvisService } from './services/avis.service';
import { Router } from '@angular/router';

@Component({
  selector: 'app-courses',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule, QuizListComponent],
  templateUrl: './courses.component.html',
  styleUrls: ['./courses.component.scss']
})
export class CoursesComponent implements OnInit {

  formations: Formation[] = [];

  // ✅ Pagination
  currentPage = 0;
  pageSize = 4;
  totalPages = 0;
  totalElements = 0;
  pages: number[] = [];

  // Suggestions
  pendingSuggestionsCount = 0;

  // Avis Ratings
  averageRatings: Map<number, number> = new Map();
  reviewCounts: Map<number, number> = new Map();

  // Quiz
  showQuizModal = false;
  selectedModuleForQuiz?: TrainingModule;

  // Modal states
  showFormationModal = false;
  showModuleModal = false;
  showLessonModal = false;
  showDeleteModal = false;
  deleteItem: any = null;
  deleteType: string = '';

  // Forms
  formationForm: Partial<Formation> = { active: true, level: 'Beginner' };
  moduleForm: Partial<TrainingModule> = {};
  lessonForm: Partial<Lesson> = {};

  // Editing states
  editingFormation = false;
  editingModule = false;
  editingLesson = false;

  // Selections
  selectedFormation?: Formation;
  selectedModule?: TrainingModule;

  // Expanded modules
  expandedModules: Set<number> = new Set();

  // ✅ Propriétés pour l'upload PDF
  selectedPdfFile: File | null = null;
  isUploading = false;
  uploadError: string | null = null;
  uploadSuccess = false;

  constructor(
    private courseService: CourseService,
    private suggestionAdminService: SuggestionAdminService,
    private avisService: AvisService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadFormations();
    this.loadPendingSuggestionsCount();
  }

  // ============ PAGINATION ============

  loadFormations(): void {
    this.courseService.getFormationsPaged(this.currentPage, this.pageSize).subscribe({
      next: (data: PageResponse<Formation>) => {
        this.formations = data.content;
        this.totalPages = data.totalPages;
        this.totalElements = data.totalElements;
        this.pages = Array.from({ length: this.totalPages }, (_, i) => i);
        this.loadModulesAndLessons();
        this.loadAvisStats();
      },
      error: (error) => console.error('Error loading formations:', error)
    });
  }

  goToPage(page: number): void {
    if (page < 0 || page >= this.totalPages) return;
    this.currentPage = page;
    this.expandedModules.clear();
    this.loadFormations();
  }

  previousPage(): void {
    this.goToPage(this.currentPage - 1);
  }

  nextPage(): void {
    this.goToPage(this.currentPage + 1);
  }

  // ============ SUGGESTIONS ============

  loadPendingSuggestionsCount(): void {
    this.suggestionAdminService.getPendingSuggestions().subscribe({
      next: (suggestions) => {
        this.pendingSuggestionsCount = suggestions.length;
      },
      error: (error) => console.error('Error loading pending suggestions:', error)
    });
  }

  // ============ AVIS STATS ============

  loadAvisStats(): void {
    this.formations.forEach(f => {
      if (f.id) {
        this.avisService.getAverageRating(f.id).subscribe({
          next: (avg) => this.averageRatings.set(f.id!, avg || 0)
        });
        this.avisService.getReviewsByFormation(f.id).subscribe({
          next: (reviews) => this.reviewCounts.set(f.id!, reviews.length)
        });
      }
    });
  }

  getRating(id: number): number {
    return Math.round((this.averageRatings.get(id) || 0) * 10) / 10;
  }

  getReviewCount(id: number): number {
    return this.reviewCounts.get(id) || 0;
  }

  manageReviews(id: number): void {
    this.router.navigate(['/reviews'], { queryParams: { formationId: id } });
  }

  // ============ MODULES & LESSONS ============

  loadModulesAndLessons(): void {
    this.formations.forEach(formation => {
      if (formation.id) {
        this.courseService.getModulesByFormation(formation.id).subscribe({
          next: (modules) => {
            formation.modules = modules;
            modules.forEach(module => {
              if (module.id) {
                this.courseService.getLessonsByModule(module.id).subscribe({
                  next: (lessons) => module.lessons = lessons
                });
              }
            });
          }
        });
      }
    });
  }

  toggleModule(moduleId: number): void {
    if (this.expandedModules.has(moduleId)) {
      this.expandedModules.delete(moduleId);
    } else {
      this.expandedModules.add(moduleId);
    }
  }

  isModuleExpanded(moduleId: number): boolean {
    return this.expandedModules.has(moduleId);
  }

  // ============ FORMATION ============

  openFormationModal(): void {
    this.editingFormation = false;
    this.formationForm = { active: true, level: 'Beginner' };
    this.showFormationModal = true;
  }

  editFormation(formation: Formation): void {
    this.editingFormation = true;
    this.formationForm = { ...formation };
    this.showFormationModal = true;
  }

  saveFormation(): void {
    if (this.editingFormation && this.formationForm.id) {
      this.courseService.updateFormation(this.formationForm.id, this.formationForm as Formation)
        .subscribe({
          next: () => {
            this.closeFormationModal();
            this.loadFormations();
          },
          error: (error) => console.error('Error updating formation:', error)
        });
    } else {
      this.courseService.createFormation(this.formationForm as Formation)
        .subscribe({
          next: () => {
            this.closeFormationModal();
            this.loadFormations();
          },
          error: (error) => console.error('Error creating formation:', error)
        });
    }
  }

  closeFormationModal(): void {
    this.showFormationModal = false;
    this.formationForm = { active: true };
  }

  // ============ MODULE ============

  openModuleModal(formation: Formation): void {
    this.selectedFormation = formation;
    this.editingModule = false;
    this.moduleForm = {};
    this.showModuleModal = true;
  }

  editModule(module: TrainingModule, formation: Formation): void {
    this.selectedFormation = formation;
    this.editingModule = true;
    this.moduleForm = { ...module };
    this.showModuleModal = true;
  }

  saveModule(): void {
    if (!this.selectedFormation?.id) return;
    if (this.editingModule && this.moduleForm.id) {
      this.courseService.updateModule(this.moduleForm.id, this.moduleForm as TrainingModule)
        .subscribe({
          next: () => {
            this.closeModuleModal();
            this.loadFormations();
          },
          error: (error) => console.error('Error updating module:', error)
        });
    } else {
      this.courseService.createModule(this.selectedFormation.id, this.moduleForm as TrainingModule)
        .subscribe({
          next: () => {
            this.closeModuleModal();
            this.loadFormations();
          },
          error: (error) => console.error('Error creating module:', error)
        });
    }
  }

  closeModuleModal(): void {
    this.showModuleModal = false;
    this.moduleForm = {};
    this.selectedFormation = undefined;
  }

  // ============ LESSON ============

  openLessonModal(module: TrainingModule): void {
    this.selectedModule = module;
    this.editingLesson = false;
    this.lessonForm = {};
    this.showLessonModal = true;
    this.resetUploadState();
  }

  editLesson(lesson: Lesson, module: TrainingModule): void {
    this.selectedModule = module;
    this.editingLesson = true;
    this.lessonForm = { ...lesson };
    this.showLessonModal = true;
    this.resetUploadState();
  }

  saveLesson(): void {
    if (!this.selectedModule?.id) return;
    
    if (this.editingLesson && this.lessonForm.id) {
      this.courseService.updateLesson(this.lessonForm.id, this.lessonForm as Lesson)
        .subscribe({
          next: () => {
            this.closeLessonModal();
            this.loadFormations();
          },
          error: (error) => console.error('Error updating lesson:', error)
        });
    } else {
      this.courseService.createLesson(this.selectedModule.id, this.lessonForm as Lesson)
        .subscribe({
          next: (createdLesson) => {
            // Si un fichier est sélectionné, on l'upload après création
            if (this.selectedPdfFile && createdLesson.id) {
              this.uploadPdf(createdLesson.id);
            } else {
              this.closeLessonModal();
              this.loadFormations();
            }
          },
          error: (error) => console.error('Error creating lesson:', error)
        });
    }
  }

  closeLessonModal(): void {
    this.showLessonModal = false;
    this.lessonForm = {};
    this.selectedModule = undefined;
    this.resetUploadState();
  }

  // ============ UPLOAD PDF ============

  resetUploadState(): void {
    this.selectedPdfFile = null;
    this.isUploading = false;
    this.uploadError = null;
    this.uploadSuccess = false;
  }

  onPdfSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (input.files && input.files[0]) {
      const file = input.files[0];
      
      // Vérifications
      if (file.type !== 'application/pdf') {
        this.uploadError = 'Seuls les fichiers PDF sont acceptés';
        this.selectedPdfFile = null;
        return;
      }
      
      if (file.size > 10 * 1024 * 1024) {
        this.uploadError = 'La taille du fichier ne doit pas dépasser 10MB';
        this.selectedPdfFile = null;
        return;
      }
      
      this.selectedPdfFile = file;
      this.uploadError = null;
    }
  }

  uploadPdf(lessonId: number): void {
    if (!this.selectedPdfFile || !lessonId) {
      this.uploadError = 'Aucun fichier sélectionné ou ID de leçon manquant';
      return;
    }
    
    this.isUploading = true;
    this.uploadError = null;
    this.uploadSuccess = false;
    
    this.courseService.uploadLessonPdf(lessonId, this.selectedPdfFile).subscribe({
      next: (updatedLesson) => {
        console.log('✅ PDF uploadé avec succès:', updatedLesson);
        this.lessonForm.pdfUrl = updatedLesson.pdfUrl;
        this.isUploading = false;
        this.uploadSuccess = true;
        this.selectedPdfFile = null;
        
        // Recharger les formations pour voir le PDF
        this.loadFormations();
        
        // Fermer le modal après un court délai
        setTimeout(() => {
          this.closeLessonModal();
        }, 1500);
      },
      error: (err) => {
        console.error('❌ Erreur upload:', err);
        this.uploadError = 'Erreur lors de l\'upload. Veuillez réessayer.';
        this.isUploading = false;
      }
    });
  }

  removePdf(): void {
    this.lessonForm.pdfUrl = '';
    this.selectedPdfFile = null;
    this.uploadError = null;
  }

  getFileName(url: string): string {
    if (!url || url === 'null') return 'document.pdf';
    try {
      const decoded = decodeURIComponent(url);
      const parts = decoded.split('/');
      let fileName = parts[parts.length - 1] || 'document.pdf';
      
      // Supprimer l'UUID s'il existe
      const uuidRegex = /^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}_/i;
      fileName = fileName.replace(uuidRegex, '');
      fileName = fileName.replace(/_/g, ' ');
      
      return fileName;
    } catch {
      return 'document.pdf';
    }
  }

  // ============ DELETE ============

  confirmDelete(type: string, item: any): void {
    this.deleteType = type;
    this.deleteItem = item;
    this.showDeleteModal = true;
  }

  deleteConfirmed(): void {
    if (this.deleteType === 'formation') {
      this.courseService.deleteFormation(this.deleteItem.id).subscribe({
        next: () => {
          if (this.formations.length === 1 && this.currentPage > 0) {
            this.currentPage--;
          }
          this.loadFormations();
          this.closeDeleteModal();
        },
        error: (error) => console.error('Error deleting formation:', error)
      });
    } else if (this.deleteType === 'module') {
      this.courseService.deleteModule(this.deleteItem.id).subscribe({
        next: () => {
          this.loadFormations();
          this.closeDeleteModal();
        },
        error: (error) => console.error('Error deleting module:', error)
      });
    } else if (this.deleteType === 'lesson') {
      this.courseService.deleteLesson(this.deleteItem.id).subscribe({
        next: () => {
          this.loadFormations();
          this.closeDeleteModal();
        },
        error: (error) => console.error('Error deleting lesson:', error)
      });
    }
  }

  closeDeleteModal(): void {
    this.showDeleteModal = false;
    this.deleteItem = null;
    this.deleteType = '';
  }

  // ============ QUIZ ============

  openQuizModal(module: TrainingModule): void {
    this.selectedModuleForQuiz = module;
    this.showQuizModal = true;
  }

  closeQuizModal(): void {
    this.showQuizModal = false;
    this.selectedModuleForQuiz = undefined;
    this.loadFormations();
  }

  // ============ STYLES ============

  getCourseColor(level: string): string {
    switch(level) {
      case 'Beginner':     return 'linear-gradient(135deg, #10b981 0%, #34d399 100%)';
      case 'Intermediate': return 'linear-gradient(135deg, #f59e0b 0%, #fbbf24 100%)';
      case 'Advanced':     return 'linear-gradient(135deg, #ef4444 0%, #f87171 100%)';
      default:             return 'linear-gradient(135deg, #4f46e5 0%, #6366f1 100%)';
    }
  }

  getLevelColor(level: string): string {
    switch(level) {
      case 'Beginner':     return '#10b98120';
      case 'Intermediate': return '#f59e0b20';
      case 'Advanced':     return '#ef444420';
      default:             return '#4f46e520';
    }
  }
}
