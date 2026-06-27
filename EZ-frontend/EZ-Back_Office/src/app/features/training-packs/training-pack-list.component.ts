import {
  Component,
  OnInit,
  OnDestroy,
  inject,
  ChangeDetectorRef,
} from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterModule } from '@angular/router';
import {
  TrainingPackService,
  TrainingPackModel,
} from '../../core/services/training-pack';
import { PackContenuService, PackContenuModel } from '../../core/services/pack-contenu';
import { timeout, catchError, of, timer, switchMap, Subscription, forkJoin } from 'rxjs';

interface TrainingPackWithContents extends TrainingPackModel {
  contents?: PackContenuModel[];
  showContents?: boolean;
}

@Component({
  standalone: true,
  selector: 'app-training-pack-list',
  imports: [CommonModule, RouterModule],
  templateUrl: './training-pack-list.component.html',
  styleUrl: './training-pack-list.component.scss',
})
export class TrainingPackListComponent implements OnInit, OnDestroy {
  private readonly trainingPackService = inject(TrainingPackService);
  private readonly packContenuService = inject(PackContenuService);
  private readonly router = inject(Router);
  private readonly cdr = inject(ChangeDetectorRef);

  trainingPacks: TrainingPackWithContents[] = [];
  loading = false;
  error: string | null = null;

  private loadSub: Subscription | null = null;

  ngOnInit(): void {
    setTimeout(() => this.load(), 150);
  }

  ngOnDestroy(): void {
    this.loadSub?.unsubscribe();
  }

  load(): void {
    this.loading = true;
    this.error = null;
    this.loadSub?.unsubscribe();

    const errorMessage =
      'Impossible de joindre le backend. Démarrez le service Spring Boot (training-pack-service) et vérifiez la configuration.';

    const firstTry$ = this.trainingPackService.getAll().pipe(
      timeout(6000),
      catchError(() =>
        timer(1500).pipe(
          switchMap(() =>
            this.trainingPackService.getAll().pipe(
              timeout(6000),
              catchError(() => {
                this.error = errorMessage;
                return of([]);
              })
            )
          )
        )
      )
    );

    this.loadSub = firstTry$.subscribe({
      next: (data) => {
        this.trainingPacks = (data ?? []).map(pack => ({
          ...pack,
          contents: [],
          showContents: false
        }));
        this.loading = false;
        this.error = null;
        this.cdr.detectChanges();
      },
      error: () => {
        this.loading = false;
        this.error = errorMessage;
        this.cdr.detectChanges();
      },
    });
  }

  toggleContents(pack: TrainingPackWithContents): void {
    pack.showContents = !pack.showContents;
    
    if (pack.showContents && (!pack.contents || pack.contents.length === 0)) {
      this.packContenuService.getByTrainingPackId(pack.idTrainingPack!).subscribe({
        next: (contents) => {
          pack.contents = contents;
          this.cdr.detectChanges();
        },
        error: () => {
          this.error = 'Erreur lors du chargement des contenus.';
        }
      });
    }
  }

  create(): void {
    this.router.navigate(['/training-packs/new']);
  }

  edit(id: number | undefined): void {
    if (!id) {
      return;
    }
    this.router.navigate(['/training-packs', id, 'edit']);
  }

  delete(id: number | undefined): void {
    if (!id || !confirm('Supprimer ce Training Pack et tous ses contenus ?')) {
      return;
    }

    this.trainingPackService.delete(id).subscribe({
      next: () => {
        this.trainingPackService.invalidateCache();
        this.load();
      },
      error: () => {
        this.error = 'Erreur lors de la suppression.';
      },
    });
  }

  deleteContent(packId: number, contentId: number | undefined): void {
    if (!contentId || !confirm('Supprimer ce contenu ?')) {
      return;
    }

    this.packContenuService.delete(contentId).subscribe({
      next: () => {
        const pack = this.trainingPacks.find(p => p.idTrainingPack === packId);
        if (pack && pack.contents) {
          pack.contents = pack.contents.filter(c => c.idContentPack !== contentId);
          this.cdr.detectChanges();
        }
      },
      error: () => {
        this.error = 'Erreur lors de la suppression du contenu.';
      },
    });
  }

  getLevelIcon(level?: string): string {
    switch (level) {
      case 'Débutant': return '🌱';
      case 'Intermédiaire': return '🚀';
      case 'Avancé': return '⭐';
      default: return '📦';
    }
  }
}
