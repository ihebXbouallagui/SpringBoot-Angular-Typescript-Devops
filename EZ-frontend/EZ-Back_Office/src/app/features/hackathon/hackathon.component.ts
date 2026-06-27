import { Component, OnInit } from '@angular/core';
import { CardComponent } from '../../shared/components/card/card.component';
import { HackathonService } from '../../services/hackathon.service';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';

@Component({
  selector: 'app-hackathon',
  standalone: true,
  imports: [CardComponent , CommonModule],
  templateUrl: './hackathon.component.html',
  styleUrls: ['./hackathon.component.scss']
})
export class HackathonComponent implements OnInit {

  hackathons : any[] = [];

  constructor(private hackathonService: HackathonService , private router: Router) { }

  goToHackathonDetails(id: number) {
    this.router.navigate(['/hackathon', id]);
  }


  ngOnInit() {
    this.loadHackathons();
  }

  loadHackathons(){
    this.hackathonService.getAll().subscribe({
    next: data => {
      console.log('Hackathons fetched successfully:', data);
      this.hackathons = data;
    },
    error: err => console.error('Erreur API:', err)
  });
  }
  deleteHackathon(id:number){
    this.hackathonService.delete(id).subscribe(() => {
      this.loadHackathons(); // refresh
    });
  }
  updateHackathon(id:number){
   this.router.navigate(['/edit-hackathon', id]);
  }
  addHackathon() {
  this.router.navigate(['/add-hackathon']);
}

}
