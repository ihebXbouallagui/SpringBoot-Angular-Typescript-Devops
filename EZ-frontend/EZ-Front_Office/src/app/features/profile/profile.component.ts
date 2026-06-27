import { Component, OnInit } from '@angular/core';
import { KeycloakService } from 'keycloak-angular';
import { CommonModule } from '@angular/common';
import { HttpClientModule } from '@angular/common/http';
import { Router } from '@angular/router';
import { UserService, User } from '../../core/services/user.service';

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [CommonModule, HttpClientModule],
  templateUrl: './profile.component.html',
  styleUrls: ['./profile.component.scss']
})
export class ProfileComponent implements OnInit {

  user: User | null = null;
  profilePic: string = '';

  constructor(
    private router: Router,
    private keycloak: KeycloakService,
    private userService: UserService
  ) {}

  ngOnInit() {
    this.userService.getCurrentUser().subscribe((data) => {
      if (data) {
        this.user = data;
        const username = data.username || 'Utilisateur';
        this.profilePic = `https://ui-avatars.com/api/?name=${encodeURIComponent(username)}&background=2563eb&color=fff&size=128`;
      }
    });
  }

  goToRewards() {
    this.router.navigate(['/rewards']);
  }

  openAccount() {
    const kc = this.keycloak.getKeycloakInstance();
    if (kc) {
      kc.accountManagement();
    } else {
      console.error('Keycloak instance not found');
    }
  }
}
