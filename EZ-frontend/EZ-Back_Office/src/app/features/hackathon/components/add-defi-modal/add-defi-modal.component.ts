import { Component, Inject, OnInit } from '@angular/core';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { DefiService } from '../../../../services/defi.service';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatButtonModule } from '@angular/material/button';
import { CommonModule } from '@angular/common';


@Component({
  selector: 'app-add-defi-modal',
  standalone: true,
  imports: [CommonModule,
    ReactiveFormsModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    MatButtonModule],
  templateUrl: './add-defi-modal.component.html',
  styleUrl: './add-defi-modal.component.scss'
})
export class AddDefiModalComponent implements OnInit {

  defiForm!: any;

  constructor(
    private fb: FormBuilder,
    private defiService: DefiService,
    public dialogRef: MatDialogRef<AddDefiModalComponent>,
    @Inject(MAT_DIALOG_DATA) public data: any
  ) {}

  ngOnInit(): void {

    this.defiForm = this.fb.group({
      title: [''],
      description: [''],
      difficulty: ['easy'],
      scoreMax: [0]
    });

  }

  submit() {
     if (this.defiForm.invalid) {
    return;
  }


    const defi = {
      ...this.defiForm.value,
      hackathon: {
        id_hackathon: this.data.hackathonId
      }
    };

    this.defiService.createDefi(defi).subscribe({
      next: (res) => {
        this.dialogRef.close(res);
      }
    });

  }
}
