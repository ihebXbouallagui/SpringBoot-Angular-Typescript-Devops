import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { TrainingPackService, TrainingPack } from '../../core/services/training-pack.service';

@Component({
  selector: 'app-packs',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './packs.component.html',
  styleUrl: './packs.component.scss'
})
export class PacksComponent implements OnInit {
  packs: TrainingPack[] = [];
  loading = true;
  error: string | null = null;

  constructor(private packService: TrainingPackService) {}

  ngOnInit(): void {
    console.log('PacksComponent initialized');
    this.loadPacks();
  }

  loadPacks(): void {
    console.log('Loading packs...');
    this.loading = true;
    this.error = null;
    this.packService.getAllPacks().subscribe({
      next: (data) => {
        console.log('Packs loaded:', data);
        this.packs = data.sort((a, b) => {
          const dateA = new Date(a.createdDateP || 0).getTime();
          const dateB = new Date(b.createdDateP || 0).getTime();
          return dateB - dateA;
        });
        this.loading = false;
      },
      error: (err) => {
        console.error('Error loading packs:', err);
        this.error = 'Erreur lors du chargement des packs. Vérifiez que le backend est démarré.';
        this.loading = false;
      }
    });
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
