import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { PostulationService, Postulation } from './postulation.service';
import { HttpClient } from '@angular/common/http';

@Component({
  selector: 'app-view-postulation',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './view-postulation.component.html',
  styleUrl: './view-postulation.component.scss'
})
export class ViewPostulationComponent implements OnInit {
  postulation: Postulation | null = null;
  jobOffer: any = null;
  loading: boolean = true;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private postulationService: PostulationService,
    private http: HttpClient
  ) {}

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.loadPostulation(+id);
    }
  }

  loadPostulation(id: number): void {
    this.loading = true;
    this.postulationService.getPostulationById(id).subscribe({
      next: (data) => {
        this.postulation = data;
        // Charger les détails de l'offre
        this.http.get<any>(`http://localhost:8081/joboffer-service/joboffers/${data.jobOfferId}`).subscribe({
          next: (jobOffer) => {
            this.jobOffer = jobOffer;
            this.loading = false;
          },
          error: () => {
            this.loading = false;
          }
        });
      },
      error: (err) => {
        console.error('Erreur lors du chargement de la postulation', err);
        this.loading = false;
        this.router.navigate(['/postulations']);
      }
    });
  }

  goBack(): void {
    this.router.navigate(['/postulations']);
  }

  deletePostulation(): void {
    if (!this.postulation?.idPostulation) return;
    
    if (confirm('Êtes-vous sûr de vouloir supprimer cette postulation ?')) {
      this.postulationService.deletePostulation(this.postulation.idPostulation).subscribe({
        next: () => {
          alert('Postulation supprimée avec succès');
          this.router.navigate(['/postulations']);
        },
        error: (err) => {
          console.error('Erreur lors de la suppression', err);
          alert('Erreur lors de la suppression de la postulation');
        }
      });
    }
  }

  formatDate(date: Date | undefined): string {
    if (!date) return 'N/A';
    return new Date(date).toLocaleDateString('fr-FR', {
      year: 'numeric',
      month: 'long',
      day: 'numeric'
    });
  }
}
