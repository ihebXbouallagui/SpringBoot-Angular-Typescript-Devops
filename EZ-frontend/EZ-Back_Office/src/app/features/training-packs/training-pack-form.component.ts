import { Component, OnInit, inject, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import {
  TrainingPackModel,
  TrainingPackService,
} from '../../core/services/training-pack';
import { PackContenuModel, PackContenuService } from '../../core/services/pack-contenu';
import { forkJoin, timeout } from 'rxjs';

@Component({
  standalone: true,
  selector: 'app-training-pack-form',
  imports: [CommonModule, FormsModule, RouterModule],
  templateUrl: './training-pack-form.component.html',
  styleUrl: './training-pack-form.component.scss',
})
export class TrainingPackFormComponent implements OnInit {
  private readonly service = inject(TrainingPackService);
  private readonly contentService = inject(PackContenuService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly cdr = inject(ChangeDetectorRef);

  model: TrainingPackModel = {
    titlePack: '',
    descriptionPack: '',
    expireDate: undefined,
  };

  contents: PackContenuModel[] = [];
  newContent: Partial<PackContenuModel> = {
    idFormation: undefined,
    idCertification: undefined,
    descriptionContent: ''
  };

  title = 'Nouveau Pack de Formation';
  saving = false;
  error: string | null = null;
  currentStep: 'pack' | 'contents' = 'pack';

  private currentId: number | null = null;
  
  get isEditMode(): boolean {
    return this.currentId !== null;
  }

  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) {
      this.currentId = Number(idParam);
      this.title = 'Modifier Pack de Formation';
      this.load(this.currentId);
    }
  }

  load(id: number): void {
    forkJoin({
      pack: this.service.getById(id),
      contents: this.contentService.getByTrainingPackId(id)
    }).subscribe({
      next: ({ pack, contents }) => {
        this.model = pack;
        this.contents = contents;
      },
      error: () => {
        this.error = 'Erreur lors du chargement du pack.';
      },
    });
  }

  nextStep(): void {
    console.log('nextStep() appelé, currentStep =', this.currentStep, 'currentId =', this.currentId);
    if (this.currentStep === 'pack') {
      if (!this.currentId) {
        console.log('Nouveau pack, appel de savePack()');
        // Pour un nouveau pack, on doit d'abord le créer
        this.savePack();
      } else {
        console.log('Pack existant, passage direct à contents');
        // Pour un pack existant, on passe directement à l'étape contenus
        this.currentStep = 'contents';
      }
    }
  }

  savePack(): void {
    if (!this.model.titlePack || this.model.titlePack.trim() === '') {
      this.error = 'Le titre du pack est obligatoire.';
      return;
    }

    this.saving = true;
    this.error = null;

    console.log('Envoi de la requête de création du pack:', this.model);

    const packRequest$ = this.currentId
      ? this.service.update(this.currentId, this.model)
      : this.service.create(this.model);

    packRequest$.pipe(
      timeout(10000)
    ).subscribe({
      next: (savedPack) => {
        console.log('Pack créé avec succès:', savedPack);
        console.log('ID du pack:', savedPack.idTrainingPack);
        this.currentId = savedPack.idTrainingPack!;
        this.model = savedPack;
        this.saving = false;
        this.currentStep = 'contents';
        console.log('Passage à l\'étape contents, currentStep =', this.currentStep);
        this.service.invalidateCache();
        this.cdr.detectChanges();
        console.log('Détection de changement forcée');
      },
      error: (err) => {
        console.error('Erreur complète:', err);
        this.saving = false;
        
        if (err.name === 'TimeoutError') {
          this.error = 'La requête a pris trop de temps. Vérifiez que le backend est démarré sur le port 8082.';
        } else if (err.status === 0) {
          this.error = 'Impossible de contacter le backend. Vérifiez que le service Spring Boot est démarré.';
        } else if (err.status === 400) {
          this.error = `Données invalides: ${err.error?.message || 'Vérifiez les champs du formulaire'}`;
        } else if (err.status === 500) {
          this.error = 'Erreur serveur. Vérifiez les logs du backend.';
        } else {
          this.error = `Erreur lors de l'enregistrement du pack: ${err.message || 'Erreur inconnue'}`;
        }
      },
    });
  }

  previousStep(): void {
    if (this.currentStep === 'contents') {
      this.currentStep = 'pack';
    }
  }

  updatePack(): void {
    if (!this.currentId) return;
    
    this.saving = true;
    this.error = null;

    this.service.update(this.currentId, this.model).subscribe({
      next: (savedPack) => {
        this.model = savedPack;
        this.saving = false;
        this.currentStep = 'pack';
        this.service.invalidateCache();
      },
      error: () => {
        this.saving = false;
        this.error = 'Erreur lors de la mise à jour du pack.';
      },
    });
  }

  addContent(): void {
    if (!this.newContent.idFormation && !this.newContent.idCertification) {
      this.error = 'Veuillez saisir au moins une formation ou une certification.';
      return;
    }

    this.contents.push({
      idTrainingPack: this.currentId || 0,
      idFormation: this.newContent.idFormation,
      idCertification: this.newContent.idCertification,
      descriptionContent: this.newContent.descriptionContent
    } as PackContenuModel);

    this.newContent = {
      idFormation: undefined,
      idCertification: undefined,
      descriptionContent: ''
    };
    this.error = null;
  }

  removeContent(index: number): void {
    const content = this.contents[index];
    
    // Si le contenu existe déjà en base, on le supprime
    if (content.idContentPack) {
      if (!confirm('Supprimer ce contenu définitivement ?')) {
        return;
      }
      
      this.contentService.delete(content.idContentPack).subscribe({
        next: () => {
          this.contents.splice(index, 1);
        },
        error: () => {
          this.error = 'Erreur lors de la suppression du contenu.';
        }
      });
    } else {
      // Sinon on le retire juste de la liste
      this.contents.splice(index, 1);
    }
  }

  submit(): void {
    this.saving = true;
    this.error = null;

    if (this.contents.length === 0) {
      this.finishSave();
      return;
    }

    const contentRequests = this.contents
      .filter(content => !content.idContentPack) // Seulement les nouveaux contenus
      .map(content => {
        const contentPayload = { ...content, idTrainingPack: this.currentId! };
        return this.contentService.create(contentPayload);
      });

    if (contentRequests.length === 0) {
      this.finishSave();
      return;
    }

    forkJoin(contentRequests).subscribe({
      next: () => {
        this.finishSave();
      },
      error: () => {
        this.saving = false;
        this.error = 'Erreur lors de l\'enregistrement des contenus.';
      }
    });
  }

  private finishSave(): void {
    this.saving = false;
    this.service.invalidateCache();
    this.router.navigate(['/training-packs']);
  }

  cancel(): void {
    this.router.navigate(['/training-packs']);
  }
}
