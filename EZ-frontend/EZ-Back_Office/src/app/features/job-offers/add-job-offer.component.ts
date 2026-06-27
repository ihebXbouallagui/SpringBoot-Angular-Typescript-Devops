import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { JobOffersService } from './job-offers.service';
import { CompanyService } from './company.service';
import { Company } from './company.model';

@Component({
  selector: 'app-add-job-offer',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './add-job-offer.component.html',
  styleUrls: ['./add-job-offer.component.scss']
})
export class AddJobOfferComponent implements OnInit {
  jobOfferForm!: FormGroup;
  companies: Company[] = [];

  constructor(
    private fb: FormBuilder,
    private jobOffersService: JobOffersService,
    private companyService: CompanyService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.jobOfferForm = this.fb.group({
      companyId: ['', Validators.required],
      nameJoboffer: ['', [Validators.required, Validators.minLength(3), Validators.maxLength(100)]],
      descriptionOffer: ['', [Validators.required, Validators.minLength(10), Validators.maxLength(1000)]],
      contratTypeoffer: ['', Validators.required],
      offerSalary: ['', [Validators.required, Validators.pattern(/^\d+(\.\d{1,2})?$/)]],
      offerDate: ['', [Validators.required, this.dateNotInPast]],
      deadlineOffer: ['', Validators.required],
      skillsOffer: ['', [Validators.required, Validators.minLength(3)]],
      postulationNumber: [0],
      offerStatus: ['ACTIVE', Validators.required]
    }, { validators: this.deadlineAfterOfferDate });

    this.loadCompanies();
  }

  // Validation: Date ne doit pas être dans le passé
  dateNotInPast(control: any) {
    const selectedDate = new Date(control.value);
    const today = new Date();
    today.setHours(0, 0, 0, 0);
    
    if (selectedDate < today) {
      return { pastDate: true };
    }
    return null;
  }

  // Validation: Deadline doit être après la date d'offre
  deadlineAfterOfferDate(group: FormGroup) {
    const offerDate = group.get('offerDate')?.value;
    const deadlineOffer = group.get('deadlineOffer')?.value;
    
    if (offerDate && deadlineOffer) {
      const offer = new Date(offerDate);
      const deadline = new Date(deadlineOffer);
      
      if (deadline <= offer) {
        return { deadlineBeforeOffer: true };
      }
    }
    return null;
  }

  // Getter pour accéder facilement aux contrôles du formulaire
  get f() {
    return this.jobOfferForm.controls;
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

  onSubmit(): void {
    // Marquer tous les champs comme touchés pour afficher les erreurs
    Object.keys(this.jobOfferForm.controls).forEach(key => {
      this.jobOfferForm.get(key)?.markAsTouched();
    });

    if (this.jobOfferForm.valid) {
      const formData = this.jobOfferForm.value;
      
      const jobOffer: any = {
        nameJoboffer: formData.nameJoboffer,
        descriptionOffer: formData.descriptionOffer,
        contratTypeoffer: formData.contratTypeoffer,
        offerSalary: formData.offerSalary,
        offerDate: formData.offerDate,
        deadlineOffer: formData.deadlineOffer,
        skillsOffer: formData.skillsOffer,
        postulationNumber: 0,
        offerStatus: formData.offerStatus,
        company: {
          idCompany: formData.companyId
        }
      };

      console.log('Sending job offer:', jobOffer);

      this.jobOffersService.create(jobOffer).subscribe({
        next: (response) => {
          console.log('Job offer created successfully', response);
          this.router.navigate(['/job-offers']);
        },
        error: (err) => {
          console.error('Full error:', err);
          alert('Erreur lors de la création de l\'offre: ' + (err.error?.message || err.message));
        }
      });
    }
  }

  onCancel(): void {
    this.router.navigate(['/job-offers']);
  }

  navigateToAddCompany(): void {
    this.router.navigate(['/job-offers/add-company']);
  }

  navigateToManageCompanies(): void {
    this.router.navigate(['/companies']);
  }
}
