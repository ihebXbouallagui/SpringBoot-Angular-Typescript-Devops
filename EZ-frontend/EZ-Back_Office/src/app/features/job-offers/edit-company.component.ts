import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormBuilder, FormGroup, Validators, ReactiveFormsModule } from '@angular/forms';
import { Router, ActivatedRoute } from '@angular/router';
import { CompanyService } from './company.service';

@Component({
  selector: 'app-edit-company',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './edit-company.component.html',
  styleUrls: ['./add-company.component.scss']
})
export class EditCompanyComponent implements OnInit {
  companyForm!: FormGroup;
  companyId!: number;

  constructor(
    private fb: FormBuilder,
    private companyService: CompanyService,
    private router: Router,
    private route: ActivatedRoute
  ) {}

  ngOnInit(): void {
    this.companyId = Number(this.route.snapshot.paramMap.get('id'));

    this.companyForm = this.fb.group({
      nameCompany: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(100)]],
      cityCompany: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(50)]],
      locationCompany: ['', [Validators.required, Validators.minLength(5)]],
      latitude: ['', [Validators.pattern(/^-?([0-8]?[0-9]|90)(\.[0-9]{1,10})?$/)]],
      longitude: ['', [Validators.pattern(/^-?((1[0-7][0-9])|([0-9]?[0-9]))(\.[0-9]{1,10})?$/)]]
    });

    this.loadCompany();
  }

  get f() {
    return this.companyForm.controls;
  }

  loadCompany(): void {
    this.companyService.getById(this.companyId).subscribe({
      next: (company) => {
        this.companyForm.patchValue({
          nameCompany: company.nameCompany,
          cityCompany: company.cityCompany,
          locationCompany: company.locationCompany,
          latitude: company.latitude,
          longitude: company.longitude
        });
      },
      error: (err) => {
        console.error('Error loading company', err);
      }
    });
  }

  onSubmit(): void {
    Object.keys(this.companyForm.controls).forEach(key => {
      this.companyForm.get(key)?.markAsTouched();
    });

    if (this.companyForm.valid) {
      this.companyService.update(this.companyId, this.companyForm.value).subscribe({
        next: (response) => {
          console.log('Company updated successfully', response);
          this.router.navigate(['/companies']);
        },
        error: (err) => {
          console.error('Error updating company', err);
          alert('Erreur lors de la modification de l\'entreprise');
        }
      });
    }
  }

  onCancel(): void {
    this.router.navigate(['/companies']);
  }
}
