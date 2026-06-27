import { HttpClient } from '@angular/common/http';
import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
@Component({
  selector: 'app-create',
  standalone:true ,
  imports: [FormsModule,CommonModule],
  templateUrl: './create.html',
  styleUrl: './create.css',
})
export class Create {
defiId!: number;
  input: string = '';
  expectedOutput: string = '';
  message: string = '';

  constructor(private http: HttpClient) {}

  submitForm() {
    const payload = {
      defiId: this.defiId,
      input: this.input,
      expectedOutput: this.expectedOutput
    };
    this.http.post('http://localhost:8888/api/validation-service/api/testcases', payload)
      .subscribe({
        next: res => {
          this.message = 'TestCase ajouté avec succès !';
          this.input = '';
          this.expectedOutput = '';
        },
        error: err => {
          this.message = 'Erreur : ' + err.error.message;
        }
      });
  }
}

