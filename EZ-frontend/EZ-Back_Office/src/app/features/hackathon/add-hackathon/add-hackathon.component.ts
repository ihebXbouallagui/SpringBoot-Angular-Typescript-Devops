import { Component } from '@angular/core';
import { HackathonService } from '../../../services/hackathon.service';
import { ActivatedRoute, Router } from '@angular/router';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-add-hackathon',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './add-hackathon.component.html',
  styleUrl: './add-hackathon.component.scss'
})
export class AddHackathonComponent {

  isEditMode = false;
  id!: number;

  hackathon: any = {
    type: 'INDIV' // Valeur par défaut
  };

constructor(private hackathonService: HackathonService,
            private router: Router,
            private route: ActivatedRoute) {}

ngOnInit() {

  const idParam = this.route.snapshot.paramMap.get('id');

  if (idParam) {
    this.isEditMode = true;
    this.id = +idParam;

    this.loadHackathon(this.id);
  } else {
    // Mode création : initialiser avec valeur par défaut
    this.hackathon.type = 'INDIV';
  }
}
loadHackathon(id:number){
  this.hackathonService.getById(id).subscribe(data => {
    this.hackathon = data;
  });
}

saveHackathon() {
  // Validation complète
  if (!this.hackathon.name || !this.hackathon.description) {
    console.warn('⚠️ Validation failed: Name and Description are required');
    alert('Veuillez remplir tous les champs obligatoires!');
    return;
  }

  if (!this.hackathon.startDate || !this.hackathon.endDate) {
    console.warn('⚠️ Validation failed: Dates are required');
    alert('Veuillez remplir les dates de début et de fin!');
    return;
  }

  if (!this.hackathon.reward) {
    console.warn('⚠️ Validation failed: Reward is required');
    alert('Veuillez remplir la récompense!');
    return;
  }

  // S'assurer que type a une valeur
  if (!this.hackathon.type) {
    this.hackathon.type = 'INDIV';
  }

  console.log('Sending hackathon:', this.hackathon);

  if(this.isEditMode){

    this.hackathonService.update(this.id, this.hackathon).subscribe(() => {

      alert("Hackathon updated successfully");
      this.router.navigate(['/hackathon']);

    });

  } else {
    console.log('Creating hackathon with data:', JSON.stringify(this.hackathon));
    this.hackathonService.create(this.hackathon).subscribe({
      next: (response) => {
        console.log('Success response:', response);
        alert('Hackathon créé avec succès!');
        this.router.navigate(['/hackathon']);
      },
      error: (err) => {
        console.error('❌ Full error object:', err);
        console.error('Error status:', err.status);
        console.error('Error message:', err.message);
        console.error('Error body:', err.error);
        alert('Erreur lors de la création: ' + (err.error?.message || err.message));
      }
    });
  }

  
}



}
