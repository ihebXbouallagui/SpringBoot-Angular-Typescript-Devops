import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-hero-section',
  standalone: true,
  imports: [CommonModule],
  template: `
    <section class="relative bg-gradient-to-r from-primary-600 to-primary-800 text-white py-20">
      <div class="container-custom">
        <div class="max-w-3xl mx-auto text-center">
          <h1 class="text-4xl md:text-5xl font-bold mb-6">{{ title }}</h1>
          <p class="text-xl mb-8 text-primary-100">{{ subtitle }}</p>
          <ng-content></ng-content>
        </div>
      </div>
    </section>
  `
})
export class HeroSectionComponent {
  @Input() title: string = 'Bienvenue sur EZ-Learning';
  @Input() subtitle: string = 'Votre plateforme de formation intelligente';
}
