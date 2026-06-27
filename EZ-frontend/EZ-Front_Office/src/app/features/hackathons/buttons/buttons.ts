import { Component, EventEmitter, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-buttons',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './buttons.html',
  styleUrls: ['./buttons.css'],
})
export class Buttons {
   @Output() run = new EventEmitter<string>();
   @Output() save = new EventEmitter<void>();
   @Output() format = new EventEmitter<void>();
   languages = [
    { label: 'Java', value: 'java' },
    { label: 'Python', value: 'python' },
    { label: 'C++', value: 'cpp' },
    { label: 'JavaScript', value: 'javascript' }
  ];
  selectedLanguage = 'java';

  onRun() {
  this.run.emit(this.selectedLanguage);
}
}
