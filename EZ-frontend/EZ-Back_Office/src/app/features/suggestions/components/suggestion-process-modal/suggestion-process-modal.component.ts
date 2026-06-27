import { Component, EventEmitter, Input, Output, OnChanges } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule, NgForm } from '@angular/forms';
import { SuggestionAdminService } from '../../services/suggestion-admin.service';
import { SuggestionResponse, ProcessSuggestionData } from '../../models/suggestion-response';

@Component({
  selector: 'app-suggestion-process-modal',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './suggestion-process-modal.component.html',
  styleUrls: ['./suggestion-process-modal.component.scss']
})
export class SuggestionProcessModalComponent implements OnChanges {

  @Input() isOpen = false;
  @Input() suggestion: SuggestionResponse | null = null;
  @Output() close = new EventEmitter<void>();

  processData: ProcessSuggestionData = {
    status: '',
    adminComment: '',
    createdFormationId: null
  };

  isLoading = false;

  constructor(private suggestionAdminService: SuggestionAdminService) {}

  ngOnChanges(): void {
    if (this.suggestion) {
      this.processData = {
        status: this.suggestion.status || '',
        adminComment: this.suggestion.adminComment || '',
        createdFormationId: this.suggestion.createdFormation?.id || null
      };
    }
  }

  closeModal(): void {
    this.isOpen = false;
    this.close.emit();
  }

  submitProcess(form: NgForm): void {

    if (form.invalid) {
      form.control.markAllAsTouched(); // 🔥 fait allumer tous les champs invalides
      return;
    }

    if (!this.suggestion) return;

    this.isLoading = true;

    this.suggestionAdminService
      .processSuggestion(this.suggestion.id, this.processData)
      .subscribe(() => {
        this.isLoading = false;
        this.closeModal();
      });
  }
}
