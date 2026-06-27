// src/app/features/suggestions/components/suggestion-button/suggestion-button.component.ts
import { Component, EventEmitter, Output } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-suggestion-button',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './suggestion-button.component.html',
  styleUrls: ['./suggestion-button.component.scss']
})
export class SuggestionButtonComponent {
  @Output() openModal = new EventEmitter<void>();

  onClick() {
    this.openModal.emit();
  }
}
