import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { CompanyService } from './company.service';
import { Company } from './company.model';

@Component({
  selector: 'app-company',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './company.component.html',
  styleUrl: './company.component.scss'
})
export class CompanyComponent implements OnInit {

  companies: Company[] = [];

  constructor(
    private companyService: CompanyService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadCompanies();
  }

  loadCompanies(): void {
    this.companyService.getAll().subscribe({
      next: (companies) => {
        this.companies = companies;
      },
      error: (err) => {
        console.error('Error loading companies', err);
      }
    });
  }

  getTotalJobOffers(): number {
    return this.companies.reduce((sum, c) => sum + (c.jobOffers?.length || 0), 0);
  }

  navigateToAdd(): void {
    this.router.navigate(['/job-offers/add-company']);
  }

  editCompany(id: number | undefined): void {
    if (id) {
      this.router.navigate(['/job-offers/edit-company', id]);
    }
  }

  deleteCompany(id: number | undefined): void {
    if (id && confirm('Êtes-vous sûr de vouloir supprimer cette entreprise ?')) {
      this.companyService.delete(id).subscribe({
        next: () => {
          alert('Entreprise supprimée avec succès');
          this.loadCompanies();
        },
        error: (err) => {
          console.error('Error deleting company', err);
          let errorMessage = 'Erreur lors de la suppression de l\'entreprise';
          
          if (typeof err.error === 'string') {
            errorMessage = err.error;
          } else if (err.error?.message) {
            errorMessage = err.error.message;
          }
          
          alert(errorMessage);
        }
      });
    }
  }
}
