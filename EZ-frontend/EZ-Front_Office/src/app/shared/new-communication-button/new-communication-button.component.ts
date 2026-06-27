import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { CommunicationService, CommunicationRequest } from '../../core/services/communication.service';

@Component({
  standalone: true,
  selector: 'app-new-communication-button',
  imports: [CommonModule, FormsModule],
  templateUrl: './new-communication-button.component.html',
  styleUrl: './new-communication-button.component.scss'
})
export class NewCommunicationButtonComponent {
  private readonly commService = inject(CommunicationService);

  isModalOpen = false;
  isSubmitting = false;
  successMessage = '';
  errorMessage = '';

  formData: CommunicationRequest = {
    subject: '',
    message: '',
    senderName: '',
    senderEmail: '',
    type: 'MESSAGE'
  };

  openModal(): void {
    this.isModalOpen = true;
    this.resetForm();
  }

  closeModal(): void {
    this.isModalOpen = false;
    this.resetForm();
  }

  resetForm(): void {
    this.formData = {
      subject: '',
      message: '',
      senderName: '',
      senderEmail: '',
      type: 'MESSAGE'
    };
    this.successMessage = '';
    this.errorMessage = '';
  }

  isValidEmail(email: string): boolean {
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    return emailRegex.test(email);
  }

  isFormValid(): boolean {
    const senderName = this.formData.senderName?.trim() ?? '';
    const subject = this.formData.subject?.trim() ?? '';
    const message = this.formData.message?.trim() ?? '';
    const email = this.formData.senderEmail ?? '';
    
    return (
      subject.length >= 3 &&
      message.length >= 10 &&
      senderName.length >= 2 &&
      (!email || this.isValidEmail(email))
    );
  }

  submitCommunication(): void {
    if (!this.isFormValid() || this.isSubmitting) return;

    this.isSubmitting = true;
    this.errorMessage = '';
    this.successMessage = '';

    this.commService.create(this.formData).subscribe({
      next: () => {
        this.successMessage = '✅ Votre message a été envoyé avec succès!';
        this.isSubmitting = false;
        
        // Fermer le modal après 2 secondes
        setTimeout(() => {
          this.closeModal();
        }, 2000);
      },
      error: (error) => {
        console.error('Error creating communication:', error);
        this.errorMessage = '❌ Erreur lors de l\'envoi. Veuillez réessayer.';
        this.isSubmitting = false;
      }
    });
  }
}
