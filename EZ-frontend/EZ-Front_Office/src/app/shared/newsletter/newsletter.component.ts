import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { gsap } from 'gsap';

@Component({
  selector: 'app-newsletter',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './newsletter.component.html',
  styleUrls: ['./newsletter.component.scss']
})
export class NewsletterComponent {
  email: string = '';
  isSubscribed: boolean = false;
  isHovered: boolean = false;

  subscribe() {
    if (this.email && this.validateEmail(this.email)) {
      // Simuler l'inscription
      this.isSubscribed = true;
      
      // Animation de succès
      gsap.to('.newsletter-form', {
        scale: 1.1,
        duration: 0.3,
        yoyo: true,
        repeat: 1,
        onComplete: () => {
          setTimeout(() => {
            this.isSubscribed = false;
            this.email = '';
          }, 3000);
        }
      });
    }
  }

  validateEmail(email: string): boolean {
    const re = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    return re.test(email);
  }

  onMouseEnter() {
    this.isHovered = true;
    gsap.to('.newsletter-icon', {
      rotation: 10,
      scale: 1.1,
      duration: 0.3
    });
  }

  onMouseLeave() {
    this.isHovered = false;
    gsap.to('.newsletter-icon', {
      rotation: 0,
      scale: 1,
      duration: 0.3
    });
  }
}
