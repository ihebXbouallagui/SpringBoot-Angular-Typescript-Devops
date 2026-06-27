import { Component, HostListener, OnInit } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { CommonModule } from '@angular/common';
import { gsap } from 'gsap';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [CommonModule, RouterLink, RouterLinkActive],
  templateUrl: './navbar.component.html',
  styleUrls: ['./navbar.component.scss']
})
export class NavbarComponent implements OnInit {
  isScrolled = false;
  isMobileMenuOpen = false;
  isLoggedIn = false;

  constructor(private authService: AuthService) {}

  ngOnInit(): void {
    this.isLoggedIn = this.authService.isLoggedIn();
  }

  logout() {
    this.authService.logout();
  }

  menuItems = [
    { path: '/', label: 'Accueil', icon: 'home' },
    { path: '/courses', label: 'Formations', icon: 'academic' },
    { path: '/packs', label: 'Packs', icon: 'package' },
    { path: '/certifications', label: 'Certifications', icon: 'certificate' },
    { path: '/portfolio', label: 'Portfolio', icon: 'user' },
    { path: '/jobs', label: 'Emplois', icon: 'briefcase' },
    { path: '/cv-matcher', label: 'CV Matcher', icon: 'sparkles' },
    { path: '/hackathons', label: 'Hackathons', icon: 'code' },
    { path: '/blog', label: 'Blog', icon: 'blog' },
    { path: '/communication', label: 'Communications', icon: 'message' }
  ];

  @HostListener('window:scroll')
  onWindowScroll() {
    this.isScrolled = window.scrollY > 50;
  }

  toggleMobileMenu() {
    this.isMobileMenuOpen = !this.isMobileMenuOpen;
    if (this.isMobileMenuOpen) {
      gsap.fromTo('.mobile-menu',
        { opacity: 0, x: 100 },
        { opacity: 1, x: 0, duration: 0.3 }
      );
    }
  }

  animateMenuItem(index: number) {
    gsap.to(`.menu-item-${index}`, {
      scale: 1.1,
      duration: 0.2,
      yoyo: true,
      repeat: 1
    });
  }
}
