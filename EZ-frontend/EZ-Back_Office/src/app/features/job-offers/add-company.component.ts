import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { CompanyService } from './company.service';

@Component({
  selector: 'app-add-company',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './add-company.component.html',
  styleUrls: ['./add-company.component.scss']
})
export class AddCompanyComponent implements OnInit {
  companyForm!: FormGroup;

  constructor(
    private fb: FormBuilder,
    private companyService: CompanyService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.companyForm = this.fb.group({
      nameCompany: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(100)]],
      cityCompany: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(50)]],
      locationCompany: ['', [Validators.required, Validators.minLength(5)]],
      latitude: ['', [Validators.pattern(/^-?([0-8]?[0-9]|90)(\.[0-9]{1,10})?$/)]],
      longitude: ['', [Validators.pattern(/^-?((1[0-7][0-9])|([0-9]?[0-9]))(\.[0-9]{1,10})?$/)]]
    });
  }

  get f() {
    return this.companyForm.controls;
  }

  onSubmit(): void {
    Object.keys(this.companyForm.controls).forEach(key => {
      this.companyForm.get(key)?.markAsTouched();
    });

    if (this.companyForm.valid) {
      this.companyService.create(this.companyForm.value).subscribe({
        next: (response) => {
          console.log('Company created successfully', response);
          this.router.navigate(['/job-offers/add']);
        },
        error: (err) => {
          console.error('Error creating company', err);
          alert('Erreur lors de la création de l\'entreprise');
        }
      });
    }
  }

  onCancel(): void {
    this.router.navigate(['/job-offers/add']);
  }
}
