import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, ActivatedRoute } from '@angular/router';
import { JobOffersService } from './job-offers.service';
import { JobOffer } from './job-offers.model';

@Component({
  selector: 'app-view-job-offer',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './view-job-offer.component.html',
  styleUrls: ['./view-job-offer.component.scss']
})
export class ViewJobOfferComponent implements OnInit {
  jobOffer: JobOffer | null = null;
  jobOfferId!: number;

  constructor(
    private jobOffersService: JobOffersService,
    private router: Router,
    private route: ActivatedRoute
  ) {}

  ngOnInit(): void {
    this.jobOfferId = Number(this.route.snapshot.paramMap.get('id'));
    this.loadJobOffer();
  }

  loadJobOffer(): void {
    this.jobOffersService.getById(this.jobOfferId).subscribe({
      next: (jobOffer) => {
        this.jobOffer = jobOffer;
      },
      error: (err) => {
        console.error('Error loading job offer', err);
      }
    });
  }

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

  goBack(): void {
    this.router.navigate(['/job-offers']);
  }

  editOffer(): void {
    this.router.navigate(['/job-offers/edit', this.jobOfferId]);
  }
}
