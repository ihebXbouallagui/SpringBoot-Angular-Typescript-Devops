import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { Router, ActivatedRoute } from '@angular/router';
import { JobOffersService } from './job-offers.service';
import { CompanyService } from './company.service';
import { Company } from './company.model';

@Component({
  selector: 'app-edit-job-offer',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './edit-job-offer.component.html',
  styleUrls: ['./add-job-offer.component.scss']
})
export class EditJobOfferComponent implements OnInit {
  jobOfferForm!: FormGroup;
  companies: Company[] = [];
  jobOfferId!: number;

  constructor(
    private fb: FormBuilder,
    private jobOffersService: JobOffersService,
    private companyService: CompanyService,
    private router: Router,
    private route: ActivatedRoute
  ) {}

  ngOnInit(): void {
    this.jobOfferId = Number(this.route.snapshot.paramMap.get('id'));

    this.jobOfferForm = this.fb.group({
      companyId: ['', Validators.required],
      nameJoboffer: ['', Validators.required],
      descriptionOffer: ['', Validators.required],
      contratTypeoffer: ['', Validators.required],
      offerSalary: ['', Validators.required],
      offerDate: ['', Validators.required],
      deadlineOffer: ['', Validators.required],
      skillsOffer: ['', Validators.required],
      postulationNumber: [0],
      offerStatus: ['ACTIVE', Validators.required]
    });

    this.loadCompanies();
    this.loadJobOffer();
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

  loadJobOffer(): void {
    this.jobOffersService.getById(this.jobOfferId).subscribe({
      next: (jobOffer) => {
        const offerDate = jobOffer.offerDate ? new Date(jobOffer.offerDate).toISOString().split('T')[0] : '';
        const deadlineOffer = jobOffer.deadlineOffer ? new Date(jobOffer.deadlineOffer).toISOString().split('T')[0] : '';

        this.jobOfferForm.patchValue({
          companyId: jobOffer.company?.idCompany || '',
          nameJoboffer: jobOffer.nameJoboffer,
          descriptionOffer: jobOffer.descriptionOffer,
          contratTypeoffer: jobOffer.contratTypeoffer,
          offerSalary: jobOffer.offerSalary,
          offerDate: offerDate,
          deadlineOffer: deadlineOffer,
          skillsOffer: jobOffer.skillsOffer,
          postulationNumber: jobOffer.postulationNumber || 0,
          offerStatus: jobOffer.offerStatus
        });
      },
      error: (err) => {
        console.error('Error loading job offer', err);
      }
    });
  }

  onSubmit(): void {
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
        postulationNumber: formData.postulationNumber,
        offerStatus: formData.offerStatus,
        company: {
          idCompany: formData.companyId
        }
      };

      this.jobOffersService.update(this.jobOfferId, jobOffer).subscribe({
        next: (response) => {
          console.log('Job offer updated successfully', response);
          this.router.navigate(['/job-offers']);
        },
        error: (err) => {
          console.error('Error updating job offer', err);
          alert('Erreur lors de la modification de l\'offre');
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
}
