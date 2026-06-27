import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { JobsService, JobOffer } from '../jobs/jobs.service';
import * as L from 'leaflet';

@Component({
  selector: 'app-cv-matcher',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './cv-matcher.component.html',
  styleUrl: './cv-matcher.component.scss'
})
export class CvMatcherComponent {
  selectedFile: File | null = null;
  cvText: string = '';
  matchingJobs: JobOffer[] = [];
  loading: boolean = false;
  searched: boolean = false;
  private map: L.Map | null = null;

  constructor(private jobsService: JobsService) {}

  onFileSelected(event: any): void {
    const file = event.target.files[0];
    if (file && file.type === 'application/pdf') {
      this.selectedFile = file;
      this.extractTextFromPDF(file);
    }
  }

  extractTextFromPDF(file: File): void {
    const reader = new FileReader();
    reader.onload = (e: any) => {
      this.cvText = 'CV chargé avec succès';
    };
    reader.readAsText(file);
  }

  searchMatchingJobs(): void {
    if (!this.selectedFile) {
      alert('Veuillez sélectionner un fichier CV');
      return;
    }

    this.loading = true;
    this.jobsService.getAllJobs().subscribe({
      next: (jobs) => {
        this.matchingJobs = jobs.filter(job => job.offerStatus === 'ACTIVE');
        this.searched = true;
        this.loading = false;
        
        setTimeout(() => {
          this.initMap();
        }, 100);
      },
      error: (err) => {
        console.error('Erreur', err);
        this.loading = false;
      }
    });
  }

  initMap(): void {
    if (this.map) {
      this.map.remove();
    }

    const mapElement = document.getElementById('map');
    if (!mapElement) return;

    this.map = L.map('map').setView([36.8065, 10.1815], 10);

    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
      attribution: '© OpenStreetMap contributors'
    }).addTo(this.map);

    const icon = L.icon({
      iconUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-icon.png',
      iconRetinaUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-icon-2x.png',
      shadowUrl: 'https://unpkg.com/leaflet@1.9.4/dist/images/marker-shadow.png',
      iconSize: [25, 41],
      iconAnchor: [12, 41],
      popupAnchor: [1, -34],
      shadowSize: [41, 41]
    });

    this.matchingJobs.forEach(job => {
      if (job.company?.latitude && job.company?.longitude) {
        const marker = L.marker([job.company.latitude, job.company.longitude], { icon })
          .addTo(this.map!)
          .bindPopup(`
            <div style="min-width: 200px;">
              <h4 style="margin: 0 0 8px 0; color: #2c3e50;">${job.nameJoboffer}</h4>
              <p style="margin: 4px 0; color: #7f8c8d;"><strong>Entreprise:</strong> ${job.company?.nameCompany}</p>
              <p style="margin: 4px 0; color: #7f8c8d;"><strong>Ville:</strong> ${job.company?.cityCompany}</p>
              <p style="margin: 4px 0; color: #27ae60;"><strong>Salaire:</strong> ${job.offerSalary || 'À négocier'}</p>
            </div>
          `);
      }
    });
  }

  getJobsWithLocation(): JobOffer[] {
    return this.matchingJobs.filter(job => 
      job.company?.latitude && job.company?.longitude
    );
  }
}
