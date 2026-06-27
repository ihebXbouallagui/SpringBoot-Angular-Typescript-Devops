// src/app/features/suggestions/suggestions.module.ts
import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClientModule } from '@angular/common/http';

import { SuggestionButtonComponent } from './components/suggestion-button/suggestion-button.component';
import { SuggestionModalComponent } from './components/suggestion-modal/suggestion-modal.component';

@NgModule({
  imports: [
    CommonModule,
    FormsModule,
    HttpClientModule,
    SuggestionButtonComponent,
    SuggestionModalComponent
  ],
  exports: [
    SuggestionButtonComponent,
    SuggestionModalComponent
  ]
})
export class SuggestionsModule { }
