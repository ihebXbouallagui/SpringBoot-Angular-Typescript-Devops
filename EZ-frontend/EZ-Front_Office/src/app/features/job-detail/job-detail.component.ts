import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { JobsService, JobOffer } from '../jobs/jobs.service';

@Component({
  selector: 'app-job-detail',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './job-detail.component.html',
  styleUrl: './job-detail.component.scss'
})
export class JobDetailComponent implements OnInit {
  job: JobOffer | null = null;
  loading: boolean = true;
  error: boolean = false;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private jobsService: JobsService
  ) {}

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('id');
    if (id) {
      this.loadJobDetail(+id);
    }
  }

  loadJobDetail(id: number): void {
    this.loading = true;
    this.jobsService.getJobById(id).subscribe({
      next: (data) => {
        this.job = data;
        this.loading = false;
      },
      error: (err) => {
        console.error('Erreur lors du chargement de l\'offre', err);
        this.error = true;
        this.loading = false;
      }
    });
  }

  goBack(): void {
    this.router.navigate(['/jobs']);
  }

  applyToJob(): void {
    if (this.job?.idJoboffer) {
      this.router.navigate(['/jobs', this.job.idJoboffer, 'apply']);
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
}
