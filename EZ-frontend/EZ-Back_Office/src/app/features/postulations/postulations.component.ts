import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { PostulationService, Postulation } from './postulation.service';
import { HttpClient } from '@angular/common/http';
import { forkJoin } from 'rxjs';

@Component({
  selector: 'app-postulations',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './postulations.component.html',
  styleUrl: './postulations.component.scss'
})
export class PostulationsComponent implements OnInit {
  postulations: Postulation[] = [];
  loading: boolean = true;

  constructor(
    private postulationService: PostulationService,
    private router: Router,
    private http: HttpClient
  ) {}

  ngOnInit(): void {
    this.loadPostulations();
  }

  loadPostulations(): void {
    this.loading = true;
    console.log('Chargement des postulations...');
    this.postulationService.getAllPostulations().subscribe({
      next: (data) => {
        console.log('Postulations reçues:', data);
        console.log('Nombre de postulations:', data.length);
        
        // Afficher directement sans enrichissement pour tester
        this.postulations = data.map(postulation => ({
          ...postulation,
          jobOfferName: 'Chargement...',
          companyName: 'Chargement...'
        }));
        this.loading = false;
        
        // Enrichir les postulations avec les informations des offres (en arrière-plan)
        if (data.length > 0) {
          this.enrichPostulations(data);
        }
      },
      error: (err) => {
        console.error('Erreur lors du chargement des postulations', err);
        alert('Erreur: ' + (err.error?.message || err.message || 'Impossible de charger les postulations'));
        this.loading = false;
      }
    });
  }

  enrichPostulations(data: Postulation[]): void {
    const enrichRequests = data.map(postulation => 
      this.http.get<any>(`http://localhost:8888/joboffer-service/joboffer/${postulation.jobOfferId}`)
    );

    if (enrichRequests.length > 0) {
      forkJoin(enrichRequests).subscribe({
        next: (jobOffers) => {
          console.log('Offres d\'emploi reçues:', jobOffers);
          this.postulations = data.map((postulation, index) => ({
            ...postulation,
            jobOfferName: jobOffers[index]?.nameJoboffer || 'N/A',
            companyName: jobOffers[index]?.company?.nameCompany || 'N/A'
          }));
          console.log('Postulations enrichies:', this.postulations);
        },
        error: (err) => {
          console.error('Erreur lors de l\'enrichissement:', err);
          // Garder les postulations avec les valeurs par défaut
        }
      });
    }
  }

  viewDetails(postulation: Postulation): void {
    if (postulation.idPostulation) {
      this.router.navigate(['/postulations/view', postulation.idPostulation]);
    }
  }

  deletePostulation(id: number | undefined): void {
    if (!id) return;
    
    if (confirm('Êtes-vous sûr de vouloir supprimer cette postulation ?')) {
      this.postulationService.deletePostulation(id).subscribe({
        next: () => {
          alert('Postulation supprimée avec succès');
          this.loadPostulations();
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
    return new Date(date).toLocaleDateString('fr-FR');
  }
}
