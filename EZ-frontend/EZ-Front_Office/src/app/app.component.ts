import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterOutlet } from '@angular/router';
import { NavbarComponent } from './layout/navbar/navbar.component';
import { FooterComponent } from './layout/footer/footer.component';
import { KeycloakService } from 'keycloak-angular';
import { UserService } from './core/services/user.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, RouterOutlet, NavbarComponent, FooterComponent],
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.scss']
})
export class AppComponent implements OnInit {
  title = 'EZ-Learning';

  constructor(
    private keycloak: KeycloakService,
    private userService: UserService
  ) {}

  ngOnInit(): void {
    // Sync user with backend
    this.userService.syncUser().subscribe({
      next: () => console.log("✅ User synced to backend"),
      error: (err) => console.error("❌ Sync failed", err)
    });
  }

}
