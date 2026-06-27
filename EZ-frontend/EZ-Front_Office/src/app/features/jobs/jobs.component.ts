import { Component, OnInit, AfterViewInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { JobsService, JobOffer } from './jobs.service';
import * as L from 'leaflet';

@Component({
  selector: 'app-jobs',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './jobs.component.html',
  styleUrl: './jobs.component.scss'
})
export class JobsComponent implements OnInit {
  jobs: JobOffer[] = [];
  filteredJobs: JobOffer[] = [];
  loading: boolean = true;
  selectedLocation: string | null = null;
  showMap: boolean = false;
  private map: L.Map | null = null;

  constructor(
    private jobsService: JobsService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadJobs();
  }

  loadJobs(): void {
    this.loading = true;
    this.jobsService.getAllJobs().subscribe({
      next: (data) => {
        // Afficher toutes les offres sauf celles qui sont fermées (CLOSED/CLOSE)
        this.jobs = data.filter(job => 
          job.offerStatus !== 'CLOSED' && job.offerStatus !== 'CLOSE'
        );
        this.filteredJobs = [...this.jobs];
        this.loading = false;
      },
      error: (err) => {
        console.error('Erreur lors du chargement des offres', err);
        this.loading = false;
      }
    });
  }

  viewJobDetail(id: number | undefined): void {
    if (id) {
      this.router.navigate(['/jobs', id]);
    }
  }

  applyToJob(job: JobOffer): void {
    if (job.idJoboffer) {
      this.router.navigate(['/jobs', job.idJoboffer, 'apply']);
    }
  }

  async showLocationOnMap(location: string, company: any): Promise<void> {
    this.selectedLocation = location;
    this.showMap = true;

    setTimeout(async () => {
      let coords;
      
      // Priorité 1: Utiliser latitude/longitude si disponibles
      if (company?.latitude && company?.longitude) {
        coords = { lat: company.latitude, lng: company.longitude };
      } else {
        // Priorité 2: Extraire du lien Google Maps
        coords = await this.getCoordinatesFromLink(location);
      }
      
      this.initMap(coords.lat, coords.lng);
      
      const mapElement = document.getElementById('map-section');
      if (mapElement) {
        mapElement.scrollIntoView({ behavior: 'smooth', block: 'start' });
      }
    }, 100);
  }

  async getCoordinatesFromLink(location: string): Promise<{lat: number, lng: number}> {
    // Extraire les coordonnées du lien Google Maps
    const coordMatch = location.match(/@(-?\d+\.\d+),(-?\d+\.\d+)/);
    if (coordMatch) {
      return {
        lat: parseFloat(coordMatch[1]),
        lng: parseFloat(coordMatch[2])
      };
    }
    
    // Si c'est un lien court, utiliser Tunis par défaut
    return { lat: 36.8065, lng: 10.1815 };
  }

  initMap(lat: number, lng: number): void {
    if (this.map) {
      this.map.remove();
    }

    this.map = L.map('map').setView([lat, lng], 15);

    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
      attribution: '© OpenStreetMap contributors'
    }).addTo(this.map);

    // ✅ Fix for map container initialization issues
    setTimeout(() => {
      this.map?.invalidateSize();
    }, 500);

    const icon = L.icon({
      iconUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-icon.png',
      iconRetinaUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-icon-2x.png',
      shadowUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-shadow.png',
      iconSize: [25, 41],
      iconAnchor: [12, 41],
      popupAnchor: [1, -34],
      shadowSize: [41, 41]
    });

    L.marker([lat, lng], { icon }).addTo(this.map)
      .bindPopup('Localisation de l\'entreprise')
      .openPopup();
  }

  closeMap(): void {
    this.showMap = false;
    this.selectedLocation = null;
    if (this.map) {
      this.map.remove();
      this.map = null;
    }
  }

  getDaysRemaining(deadline: Date | undefined): number {
    if (!deadline) return 0;
    const today = new Date();
    const deadlineDate = new Date(deadline);
    const diffTime = deadlineDate.getTime() - today.getTime();
    const diffDays = Math.ceil(diffTime / (1000 * 60 * 60 * 24));
    return diffDays > 0 ? diffDays : 0;
  }

  getUniqueCompanies(): number {
    const companies = new Set(this.jobs.map(job => job.company?.nameCompany).filter(name => name));
    return companies.size;
  }

  navigateToCvMatcher(): void {
    this.router.navigate(['/cv-matcher']);
  }
}
