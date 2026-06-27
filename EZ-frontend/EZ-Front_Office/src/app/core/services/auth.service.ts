import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { KeycloakService } from 'keycloak-angular';

@Injectable({ providedIn: 'root' })
export class AuthService {
  constructor(
    private http: HttpClient, 
    private router: Router,
    private keycloak: KeycloakService
  ) {}

  login(): void {
    this.keycloak.login();
  }

  logout(): void {
    this.keycloak.logout(window.location.origin);
  }

  isLoggedIn(): boolean {
    return this.keycloak.isLoggedIn();
  }

  getToken(): string | null {
    const kc = this.keycloak.getKeycloakInstance();
    return kc.token || null;
  }

  getCurrentUser() {
    const kc = this.keycloak.getKeycloakInstance();
    return kc.tokenParsed;
  }

  getUserEmail(): string | null {
    const user = this.getCurrentUser();
    return user ? (user as any).email : null;
  }
}
