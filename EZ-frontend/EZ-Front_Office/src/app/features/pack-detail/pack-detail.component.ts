import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { TrainingPackService, TrainingPack, ContentPack } from '../../core/services/training-pack.service';
import { forkJoin } from 'rxjs';

@Component({
  selector: 'app-pack-detail',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './pack-detail.component.html',
  styleUrl: './pack-detail.component.scss'
})
export class PackDetailComponent implements OnInit {
  pack: TrainingPack | null = null;
  contents: ContentPack[] = [];
  loading = true;
  error: string | null = null;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private packService: TrainingPackService
  ) {}

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    if (id) {
      this.loadPackDetails(id);
    } else {
      this.error = 'ID du pack invalide';
      this.loading = false;
    }
  }

  loadPackDetails(id: number): void {
    this.loading = true;
    forkJoin({
      pack: this.packService.getPackById(id),
      contents: this.packService.getContentsByPackId(id)
    }).subscribe({
      next: ({ pack, contents }) => {
        this.pack = pack;
        this.contents = contents;
        this.loading = false;
      },
      error: (err) => {
        this.error = 'Erreur lors du chargement du pack';
        this.loading = false;
        console.error(err);
      }
    });
  }

  goBack(): void {
    this.router.navigate(['/packs']);
  }

  getLevelColor(level?: string): string {
    switch (level) {
      case 'Débutant':
        return 'bg-green-100 text-green-700 border-green-300';
      case 'Intermédiaire':
        return 'bg-blue-100 text-blue-700 border-blue-300';
      case 'Avancé':
        return 'bg-purple-100 text-purple-700 border-purple-300';
      default:
        return 'bg-gray-100 text-gray-700 border-gray-300';
    }
  }

  getLevelIcon(level?: string): string {
    switch (level) {
      case 'Débutant':
        return '🌱';
      case 'Intermédiaire':
        return '🚀';
      case 'Avancé':
        return '⭐';
      default:
        return '📦';
    }
  }
}
