import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
import { PortfolioService } from '../services/portfolio.service';
import { PublicCertificateResponseDto } from '../models/portfolio.models';

@Component({
  selector: 'app-public-certificate',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './public-certificate.component.html',
  styleUrls: ['./public-certificate.component.scss']
})
export class PublicCertificateComponent implements OnInit {
  loading = false;
  error = '';
  certificate: PublicCertificateResponseDto | null = null;
  currentUrl: string = '';

  constructor(
    private route: ActivatedRoute,
    private portfolioService: PortfolioService
  ) {}

  ngOnInit(): void {
    const token = this.route.snapshot.paramMap.get('token') || '';
    this.loading = true;
    this.currentUrl = window.location.href;
    this.portfolioService.getPublicCertificateByToken(token).subscribe({
      next: (res) => {
        this.certificate = res;
        this.loading = false;
      },
      error: (err) => {
        this.error = err?.error?.message || 'Certificat non accessible (token invalide, privé, ou révoqué).';
        this.loading = false;
      }
    });
  }
}
