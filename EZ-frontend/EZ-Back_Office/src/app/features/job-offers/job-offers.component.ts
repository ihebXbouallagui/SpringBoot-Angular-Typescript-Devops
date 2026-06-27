import { Component, OnInit, AfterViewInit, ViewChild, ElementRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { FilterPipe } from './filter.pipe';
import { JobOffersService } from './job-offers.service';
import { JobOffer } from './job-offers.model';
import { Chart, registerables } from 'chart.js';

Chart.register(...registerables);

@Component({
  selector: 'app-job-offers',
  standalone: true,
  imports: [CommonModule, FilterPipe, FormsModule],
  templateUrl: './job-offers.component.html',
  styleUrls: ['./job-offers.component.scss']
})
export class JobOffersComponent implements OnInit, AfterViewInit {

  jobOffers: JobOffer[] = [];
  filteredJobOffers: JobOffer[] = [];
  searchTerm: string = '';
  @ViewChild('companyChart') companyChartRef!: ElementRef<HTMLCanvasElement>;
  private chart: Chart | null = null;

  constructor(
    private jobOffersService: JobOffersService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadJobOffers();
  }

  ngAfterViewInit(): void {
    // Le graphique sera créé après le chargement des données
  }

  loadJobOffers(): void {
    console.log('Loading job offers...');
    this.jobOffersService.getAll().subscribe({
      next: (offers) => {
        console.log('Raw response:', offers);
        this.jobOffers = Array.isArray(offers) ? offers : [];
        this.filteredJobOffers = [...this.jobOffers];
        console.log('Job offers loaded:', this.jobOffers);
        console.log('Number of offers:', this.jobOffers.length);
        
        // Créer le graphique après le chargement des données
        setTimeout(() => this.createCompanyChart(), 100);
      },
      error: (err) => {
        console.error('Error loading job offers', err);
        this.jobOffers = [];
        this.filteredJobOffers = [];
      }
    });
  }

  /* ===========================
     Search Functionality
  =========================== */
  onSearchChange(): void {
    if (!this.searchTerm.trim()) {
      this.filteredJobOffers = [...this.jobOffers];
    } else {
      const searchLower = this.searchTerm.toLowerCase().trim();
      this.filteredJobOffers = this.jobOffers.filter(job => 
        job.nameJoboffer?.toLowerCase().includes(searchLower)
      );
    }
  }

  createCompanyChart(): void {
    if (!this.companyChartRef) return;

    // Grouper les postulations par entreprise
    const companyStats = new Map<string, number>();
    
    this.jobOffers.forEach(job => {
      if (job.company && job.company.nameCompany) {
        const companyName = job.company.nameCompany;
        const currentCount = companyStats.get(companyName) || 0;
        const postulations = job.postulationNumber ? Number(job.postulationNumber) : 0;
        companyStats.set(companyName, currentCount + postulations);
      }
    });

    // Convertir en tableau et trier par ordre décroissant
    const sortedCompanies = Array.from(companyStats.entries())
      .sort((a, b) => b[1] - a[1])
      .slice(0, 10); // Limiter aux 10 premières entreprises

    const labels = sortedCompanies.map(item => item[0]);
    const data = sortedCompanies.map(item => item[1]);

    // Détruire le graphique existant s'il existe
    if (this.chart) {
      this.chart.destroy();
    }

    // Créer le nouveau graphique
    const ctx = this.companyChartRef.nativeElement.getContext('2d');
    if (ctx) {
      this.chart = new Chart(ctx, {
        type: 'bar',
        data: {
          labels: labels,
          datasets: [{
            label: 'Nombre de Candidatures',
            data: data,
            backgroundColor: 'rgba(54, 162, 235, 0.6)',
            borderColor: 'rgba(54, 162, 235, 1)',
            borderWidth: 2
          }]
        },
        options: {
          responsive: true,
          maintainAspectRatio: false,
          plugins: {
            legend: {
              display: true,
              position: 'top'
            },
            title: {
              display: true,
              text: 'Statistiques des Candidatures par Entreprise',
              font: {
                size: 16,
                weight: 'bold'
              }
            }
          },
          scales: {
            y: {
              beginAtZero: true,
              ticks: {
                stepSize: 1
              }
            }
          }
        }
      });
    }
  }

  navigateToAdd(): void {
    this.router.navigate(['/job-offers/add']);
  }

  navigateToPostulations(): void {
    this.router.navigate(['/postulations']);
  }

  editJobOffer(id: number | undefined): void {
    if (id) {
      this.router.navigate(['/job-offers/edit', id]);
    }
  }

  viewJobOffer(id: number | undefined): void {
    if (id) {
      this.router.navigate(['/job-offers/view', id]);
    }
  }

  /* ===========================
     Status Styling
  =========================== */
  getStatusClass(status: string): string {
    switch (status) {
      case 'ACTIVE': return 'status-active';
      case 'CLOSED': return 'status-closed';
      case 'PENDING': return 'status-pending';
      default: return '';
    }
  }

  getStatusText(status: string): string {
    switch (status) {
      case 'ACTIVE': return 'Actif';
      case 'CLOSED': return 'Fermé';
      case 'PENDING': return 'En attente';
      default: return status;
    }
  }

  /* ===========================
     Total Applications
  =========================== */
  getTotalApplicants(): number {
    return this.jobOffers.reduce((sum, job) => {
      const count = job.postulationNumber ? Number(job.postulationNumber) : 0;
      return sum + count;
    }, 0);
  }

  /* ===========================
     Delete Job Offer
  =========================== */
  deleteJobOffer(id: number | undefined): void {
    if (id && confirm('Êtes-vous sûr de vouloir supprimer cette offre d\'emploi ?')) {
      this.jobOffersService.delete(id).subscribe({
        next: () => {
          alert('Offre supprimée avec succès');
          this.loadJobOffers();
        },
        error: (err) => {
          console.error('Error deleting job offer', err);
          alert('Erreur lors de la suppression de l\'offre');
        }
      });
    }
  }

}
