import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ReactiveFormsModule, FormBuilder, FormGroup, Validators, AbstractControl } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { AdminPortfolioService } from '../services/admin-portfolio.service';
import { CertificateStatus, Visibility } from '../models/portfolio.models';

/**
 * Custom validator: issue date must not be in the future.
 */
function pastOrPresentValidator(control: AbstractControl) {
  if (!control.value) return null;
  const selected = new Date(control.value);
  const today = new Date();
  today.setHours(23, 59, 59, 999);
  return selected > today ? { futureDate: true } : null;
}

@Component({
  selector: 'app-manual-portfolio-form',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
  templateUrl: './manual-portfolio-form.component.html',
  styleUrls: ['./manual-portfolio-form.component.scss']
})
export class ManualPortfolioFormComponent implements OnInit {

  form!: FormGroup;
  loading = false;
  error = '';
  success = false;
  submitted = false;

  readonly statusOptions = Object.values(CertificateStatus);
  readonly visibilityOptions = Object.values(Visibility);
  readonly today = new Date().toISOString().split('T')[0];

  constructor(
    private fb: FormBuilder,
    private adminPortfolioService: AdminPortfolioService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.form = this.fb.group({
      learnerId: [null, [Validators.required, Validators.min(1)]],
      learnerName: ['', [Validators.required, Validators.minLength(2), Validators.maxLength(100)]],
      certificateId: [null, [Validators.required, Validators.min(1)]],
      certificateTitle: ['', [Validators.required, Validators.minLength(3), Validators.maxLength(200)]],
      courseTitle: ['', [Validators.required, Validators.minLength(3), Validators.maxLength(200)]],
      issueDate: ['', [Validators.required, pastOrPresentValidator]],
      certificateStatus: [CertificateStatus.VALID, Validators.required],
      visibility: [Visibility.PRIVATE, Validators.required],
      featured: [false],
      skills: ['', [Validators.maxLength(500)]],
      ratingValue: [null, [Validators.min(1), Validators.max(5)]],
      reviewComment: ['', [Validators.maxLength(1000)]]
    });

    // Disable featured if visibility becomes PRIVATE
    this.form.get('visibility')!.valueChanges.subscribe(v => {
      if (v === Visibility.PRIVATE) {
        this.form.get('featured')!.setValue(false);
        this.form.get('featured')!.disable();
      } else {
        this.form.get('featured')!.enable();
      }
    });
    // Trigger initial state
    this.form.get('featured')!.disable();
  }

  get f() { return this.form.controls; }

  fieldError(name: string): string | null {
    const ctrl = this.form.get(name);
    if (!ctrl || (!this.submitted && !ctrl.dirty)) return null;
    if (ctrl.hasError('required')) return 'Ce champ est obligatoire.';
    if (ctrl.hasError('min')) return 'La valeur doit être supérieure à 0.';
    if (ctrl.hasError('minlength')) return `Minimum ${ctrl.getError('minlength').requiredLength} caractères.`;
    if (ctrl.hasError('maxlength')) return `Maximum ${ctrl.getError('maxlength').requiredLength} caractères.`;
    if (ctrl.hasError('futureDate')) return "La date d'émission ne peut pas être dans le futur.";
    return null;
  }

  onSubmit(): void {
    this.submitted = true;
    this.error = '';

    if (this.form.invalid) return;

    this.loading = true;
    const raw = this.form.getRawValue(); // getRawValue includes disabled fields

    this.adminPortfolioService.manualCreate(raw).subscribe({
      next: () => {
        this.loading = false;
        this.success = true;
        setTimeout(() => this.router.navigate(['/portfolio']), 2000);
      },
      error: (err) => {
        this.loading = false;
        const errBody = err?.error;
        if (errBody?.errors) {
          // Backend field-level errors
          const msgs = Object.values(errBody.errors).join('; ');
          this.error = `Erreurs de validation : ${msgs}`;
        } else {
          this.error = errBody?.message || 'Une erreur est survenue lors de la création.';
        }
      }
    });
  }

  onCancel(): void {
    this.router.navigate(['/portfolio']);
  }
}
