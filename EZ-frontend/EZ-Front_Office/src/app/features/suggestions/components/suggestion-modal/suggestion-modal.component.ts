import { Component, EventEmitter, Input, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { SuggestionService } from '../../services/suggestion.service';
import { Suggestion } from '../../models/suggestion';

@Component({
  selector: 'app-suggestion-modal',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './suggestion-modal.component.html',
  styleUrls: ['./suggestion-modal.component.scss']
})
export class SuggestionModalComponent {
  @Input() isOpen = false;
  @Output() close = new EventEmitter<void>();

  currentStep: 'form' | 'success' = 'form';
  isLoading = false;
  error: string | null = null;

  // ✅ Suivi des champs touchés
  touched: Record<string, boolean> = {};

  suggestionForm: Suggestion = {
    title: '',
    description: '',
    level: '',
    price: null,
    reasons: '',
    prerequisites: '',
    clientName: '',
    clientEmail: '',
    clientPhone: ''
  };

  constructor(private suggestionService: SuggestionService) {}

  // ✅ Marquer un champ comme touché
  touch(field: string): void {
    this.touched[field] = true;
  }

  // ✅ Validations individuelles
  isTitleInvalid(): boolean {
    return this.touched['title'] && (
      !this.suggestionForm.title ||
      this.suggestionForm.title.trim().length < 3
    );
  }

  isDescriptionInvalid(): boolean {
    return this.touched['description'] &&
      !!this.suggestionForm.description &&
      this.suggestionForm.description.trim().length < 10;
  }

  isPriceInvalid(): boolean {
    if (!this.touched['price']) return false;
    if (this.suggestionForm.price === null || this.suggestionForm.price === undefined) return false;
    const val = Number(this.suggestionForm.price);
    return isNaN(val) || val < 0 || !Number.isInteger(val);
  }

  isClientNameInvalid(): boolean {
    return this.touched['clientName'] && (
      !this.suggestionForm.clientName ||
      this.suggestionForm.clientName.trim().length < 2 ||
      /\d/.test(this.suggestionForm.clientName) // ❌ Pas de chiffres dans le nom
    );
  }

  isEmailInvalid(): boolean {
    return this.touched['clientEmail'] && (
      !this.suggestionForm.clientEmail ||
      !this.validateEmail(this.suggestionForm.clientEmail)
    );
  }

  isPhoneInvalid(): boolean {
    if (!this.touched['clientPhone']) return false;
    if (!this.suggestionForm.clientPhone) return false;
    // ❌ Que des chiffres, espaces et + autorisés, 8-15 caractères
    return !/^[+\d\s]{8,15}$/.test(this.suggestionForm.clientPhone);
  }

  // ✅ Message d'erreur prix
  getPriceError(): string {
    if (!this.suggestionForm.price && this.suggestionForm.price !== 0) return '';
    const val = Number(this.suggestionForm.price);
    if (isNaN(val)) return 'Le prix doit être un nombre';
    if (val < 0) return 'Le prix ne peut pas être négatif';
    if (!Number.isInteger(val)) return 'Le prix doit être un nombre entier';
    return '';
  }

  // ✅ Message d'erreur nom
  getClientNameError(): string {
    if (!this.suggestionForm.clientName) return 'Le nom est obligatoire';
    if (this.suggestionForm.clientName.trim().length < 2) return 'Au moins 2 caractères';
    if (/\d/.test(this.suggestionForm.clientName)) return 'Le nom ne peut pas contenir de chiffres';
    return '';
  }

  closeModal(): void {
    this.isOpen = false;
    this.close.emit();
    this.resetForm();
  }

  resetForm(): void {
    this.currentStep = 'form';
    this.error = null;
    this.touched = {};
    this.suggestionForm = {
      title: '',
      description: '',
      level: '',
      price: null,
      reasons: '',
      prerequisites: '',
      clientName: '',
      clientEmail: '',
      clientPhone: ''
    };
  }

  // ✅ Tout marquer comme touché au submit
  submitSuggestion(): void {
    this.touched = {
      title: true,
      description: true,
      price: true,
      clientName: true,
      clientEmail: true,
      clientPhone: true
    };

    if (!this.isFormValid()) return;

    this.isLoading = true;
    this.error = null;

    this.suggestionService.submitSuggestion(this.suggestionForm).subscribe({
      next: () => {
        this.isLoading = false;
        this.currentStep = 'success';
      },
      error: (err: any) => {
        console.error('Erreur:', err);
        this.isLoading = false;
        this.error = 'Une erreur est survenue. Veuillez réessayer.';
      }
    });
  }

  isFormValid(): boolean {
    return !!(
      this.suggestionForm.title &&
      this.suggestionForm.title.trim().length >= 3 &&
      this.suggestionForm.clientName &&
      !(/\d/.test(this.suggestionForm.clientName)) &&
      this.suggestionForm.clientEmail &&
      this.validateEmail(this.suggestionForm.clientEmail) &&
      !this.isPriceInvalid() &&
      !this.isPhoneInvalid() &&
      !this.isDescriptionInvalid()
    );
  }

  validateEmail(email: string): boolean {
    const re = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/;
    return re.test(email);
  }
}
