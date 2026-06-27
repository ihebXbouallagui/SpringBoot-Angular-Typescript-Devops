import { Component, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { CommonModule } from '@angular/common';
import { HttpClient, HttpClientModule } from '@angular/common/http';
import { HackathonService } from '../../../services/hackathon.service';
import { MatDialog } from '@angular/material/dialog';
import { AddDefiModalComponent } from '../components/add-defi-modal/add-defi-modal.component';
import { DefiService } from '../../../services/defi.service';
import { Observable } from 'rxjs/internal/Observable';
import { MatMenuModule } from '@angular/material/menu';
import { MatIconModule } from '@angular/material/icon';

@Component({
  selector: 'app-hackathon-details',
  standalone: true,
  imports: [CommonModule, MatMenuModule,
  MatIconModule, HttpClientModule],
  templateUrl: './hackathon-details.component.html',
  styleUrl: './hackathon-details.component.scss'
})
export class HackathonDetailsComponent implements OnInit {

  hackathon: any = { challenges: [] };
  defis: any[] = [];

  constructor(
    private route: ActivatedRoute,
    private hackathonService: HackathonService,
    private dialog: MatDialog,
      private defiService: DefiService,
      private http: HttpClient
  ) {}

  loadDefi() {

  const id = this.route.snapshot.paramMap.get('id');

  if (!id) return;

  this.defiService.getDefisByHackathonId(+id).subscribe({
    next: data => {
      console.log('Defis fetched successfully:', data);
      this.hackathon.challenges = data ?? [];
    },
    error: err => console.error('Erreur API Defis:', err)
  });

}
 
  
  ngOnInit(): void {

  const id = this.route.snapshot.paramMap.get('id');

  if (id) {
    this.hackathonService.getById(+id).subscribe({
      next: (data) => {
        this.hackathon = {
          ...data,
          challenges: data.challenges ?? []
        };
         this.loadDefi();
      },
      error: (err) => console.error("Erreur :", err)
    });
  }

  this.loadDefi(); // 🔥 même logique que loadHackathons()

}

addTestCase(defiId: number) {
  const input = window.prompt('Entrez l\'input du test case :', '');
  if (input === null) return; // cancelled
  const expected = window.prompt('Entrez l\'expectedOutput du test case :', '');
  if (expected === null) return;

  const payload = {
    defiId: defiId,
    input: input,
    expectedOutput: expected
  };

  this.http.post('http://localhost:8888/api/testcases', payload).subscribe({
    next: (res) => {
      alert('TestCase ajouté avec succès.');
    },
    error: (err) => {
      console.error('Erreur ajout TestCase:', err);
      alert('Erreur lors de l\'ajout du TestCase: ' + (err?.error?.message || err.statusText || err.message));
    }
  });
}

  getDurationInDays(): number {
    if (!this.hackathon?.startDate || !this.hackathon?.endDate) {
      return 0;
    }

    const start = new Date(this.hackathon.startDate).getTime();
    const end = new Date(this.hackathon.endDate).getTime();

    return Math.ceil((end - start) / (1000 * 60 * 60 * 24));
  }
  openDefiPopup(defi?: any) {

  const dialogRef = this.dialog.open(AddDefiModalComponent, {
    width: '500px',
    data: {
      hackathonId: this.hackathon.id_hackathon,
      defi: defi || null
    }
  });

  dialogRef.afterClosed().subscribe(result => {
    if (result) {
      this.hackathon.challenges.push(result);
    }
  });
}
deleteDefi(id: number) {

  if (!confirm("Voulez-vous supprimer ce défi ?")) {
    return;
  }

  this.defiService.deleteDefi(id).subscribe({
    next: () => {
      this.loadDefi();
    },
    error: err => console.error(err)
  });

}
updateDefi(defi: any) {
  console.log("Update defi:", defi);
}

}
