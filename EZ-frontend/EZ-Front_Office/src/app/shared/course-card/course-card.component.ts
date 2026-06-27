import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { Course } from '../../core/services/course.service';
import { gsap } from 'gsap';

@Component({
  selector: 'app-course-card',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './course-card.component.html',
  styleUrls: ['./course-card.component.scss']
})
export class CourseCardComponent {
  @Input() course!: Course;

  onMouseEnter(card: any) {
    gsap.to(card, {
      scale: 1.05,
      duration: 0.3,
      ease: 'power2.out'
    });
  }

  onMouseLeave(card: any) {
    gsap.to(card, {
      scale: 1,
      duration: 0.3,
      ease: 'power2.out'
    });
  }

  onButtonHover(button: any, isEnter: boolean) {
    gsap.to(button, {
      scale: isEnter ? 1.05 : 1,
      duration: 0.2,
      ease: 'power2.out'
    });
  }

  getLevelColor(level: string): string {
    switch(level) {
      case 'Débutant': return 'bg-green-100 text-green-600';
      case 'Intermédiaire': return 'bg-yellow-100 text-yellow-600';
      case 'Avancé': return 'bg-red-100 text-red-600';
      default: return 'bg-gray-100 text-gray-600';
    }
  }
}
