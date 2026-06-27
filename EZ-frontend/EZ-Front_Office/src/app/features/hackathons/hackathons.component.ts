import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClientModule } from '@angular/common/http';
import { HackathonService, Hackathon } from '../../services/hackathon.service';
import { EquipeService } from '../../services/equipe.service';
import { Router } from '@angular/router';

@Component({
  selector: 'app-hackathons',
  standalone: true,
  imports: [CommonModule, HttpClientModule, FormsModule],
  templateUrl: './hackathons.component.html',
  styleUrl: './hackathons.component.scss'
})
export class HackathonsComponent implements OnInit {
  hackathons: Hackathon[] = [];
  showTeamModal: boolean = false;
  showJoinForm: boolean = false;
  showCreateForm: boolean = false;
  generatedTeamCode: string | null = null;
  joinCodeInput: string = '';
  teamNameInput: string = '';
  joinError: string | null = null;
  createError: string | null = null;
  selectedHackathon: Hackathon | null = null;

  constructor(
    private hackathonService: HackathonService,
    private equipeService: EquipeService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadHackathons();
  }

  loadHackathons() {
    this.hackathonService.getAll().subscribe({
      next: (data) => {
        console.log('Hackathons fetched:', data);
        this.hackathons = data ?? [];
      },
      error: (err) => {
        console.error('Erreur fetching hackathons:', err);
        this.hackathons = [];
      }
    });
  }

  joinHackathon(hack: Hackathon) {
    this.selectedHackathon = hack;
    
    // Si c'est un hackathon EQUIPE, afficher le modal de choix
    if (hack.type === 'EQUIPE') {
      this.showTeamModal = true;
      this.generatedTeamCode = null;
      this.showJoinForm = false;
      this.joinError = null;
    } else {
      // Hackathon individuel : navigation directe
      const id = (hack as any).id_hackathon ?? (hack as any).id ?? null;
      if (id) {
        this.router.navigate(['/ide', id]);
      }
    }
  }

  closeTeamModal() {
    this.showTeamModal = false;
    this.generatedTeamCode = null;
    this.showJoinForm = false;
    this.showCreateForm = false;
    this.joinError = null;
    this.createError = null;
    this.teamNameInput = '';
    this.selectedHackathon = null;
  }

  showCreateTeamForm() {
    this.showCreateForm = true;
    this.teamNameInput = '';
    this.createError = null;
  }

  createTeam() {
    if (!this.teamNameInput || this.teamNameInput.trim().length === 0) {
      this.createError = 'Veuillez entrer un nom pour votre équipe';
      return;
    }

    if (!this.selectedHackathon) return;
    
    const id = (this.selectedHackathon as any).id_hackathon ?? (this.selectedHackathon as any).id ?? null;
    const userId = Number(localStorage.getItem('userId') || '1');

    console.log('Création équipe:', { hackathonId: id, userId, teamName: this.teamNameInput });

    this.equipeService.createEquipeForUser(id, userId, this.teamNameInput.trim()).subscribe({
      next: (equipe) => {
        console.log('Équipe créée avec succès:', equipe);
        this.generatedTeamCode = equipe.teamCode || null;
        this.showCreateForm = false;
        this.createError = null;
      },
      error: (err) => {
        console.error('Erreur création équipe:', err);
        this.createError = err?.error?.message || err?.message || 'Erreur lors de la création de l\'équipe';
        
        // FALLBACK TEMPORAIRE pour tester l'UI si le backend n'est pas prêt
        if (err.status === 404 || err.status === 0) {
          const mockCode = String(Math.floor(1000 + Math.random() * 9000));
          this.generatedTeamCode = mockCode;
          this.showCreateForm = false;
          console.warn('Mode MOCK : code généré =', mockCode);
        }
      }
    });
  }

  showJoinTeamForm() {
    this.showJoinForm = true;
    this.joinCodeInput = '';
    this.joinError = null;
  }

  backToChoice() {
    this.showJoinForm = false;
    this.showCreateForm = false;
    this.joinError = null;
    this.createError = null;
  }

  joinTeamByCode() {
    if (!this.joinCodeInput || this.joinCodeInput.length !== 4) {
      this.joinError = 'Le code doit contenir 4 chiffres';
      return;
    }

    //const userId = Number(localStorage.getItem('userId') || '2');
    const userId =3;
    console.log('[DEBUG] Joining team with code:', this.joinCodeInput, 'userId:', userId);
    
    this.equipeService.joinEquipeByCode(this.joinCodeInput, userId).subscribe({
      next: (equipe) => {
        console.log('[SUCCESS] Équipe rejointe:', equipe);
        this.generatedTeamCode = equipe.teamCode || this.joinCodeInput;
        this.showJoinForm = false;
        this.joinError = null;
      },
      error: (err) => {
        console.error('[ERROR] Erreur rejoindre équipe:', err);
        // Extraire le message d'erreur du backend
        let errorMsg = 'Code invalide ou équipe introuvable';
        if (err?.error) {
          if (typeof err.error === 'string') {
            errorMsg = err.error;
          } else if (err.error.message) {
            errorMsg = err.error.message;
          }
        } else if (err?.message) {
          errorMsg = err.message;
        }
        this.joinError = errorMsg;
      }
    });
  }

  copyCode() {
    if (this.generatedTeamCode) {
      navigator.clipboard.writeText(this.generatedTeamCode).then(() => {
        alert('Code copié : ' + this.generatedTeamCode);
      });
    }
  }

  continueToIDE() {
    if (!this.selectedHackathon) return;
    
    const id = (this.selectedHackathon as any).id_hackathon ?? (this.selectedHackathon as any).id ?? null;
    if (id) {
      this.router.navigate(['/ide', id], { 
        queryParams: { teamCode: this.generatedTeamCode } 
      });
    }
  }

  getTeamCount(): number {
    // Return a placeholder count - can be updated with real data from backend
    return this.hackathons.reduce((count, hack) => {
      // Estimate based on hackathon type
      return count + (hack.type === 'EQUIPE' ? 5 : 0);
    }, 0);
  }
}
