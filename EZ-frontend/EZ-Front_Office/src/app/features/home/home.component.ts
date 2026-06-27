import { Component, OnInit, AfterViewInit, ElementRef, ViewChild } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { gsap } from 'gsap';
import { ScrollTrigger } from 'gsap/ScrollTrigger';
import { CourseService, Course } from '../../core/services/course.service';
import { AnimationService } from '../../core/services/animation.service';
import { HeroSectionComponent } from '../../shared/hero-section/hero-section.component';
import { CourseCardComponent } from '../../shared/course-card/course-card.component';
import { AnimatedCounterComponent } from '../../shared/animated-counter/animated-counter.component';
import { ImageGalleryComponent } from '../../shared/image-gallery/image-gallery.component';
import { TestimonialsComponent } from '../../shared/testimonials/testimonials.component';
import { NewsletterComponent } from '../../shared/newsletter/newsletter.component';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [
    CommonModule, 
    RouterLink,
    HeroSectionComponent,
    CourseCardComponent,
    AnimatedCounterComponent,
    ImageGalleryComponent,
    TestimonialsComponent,
    NewsletterComponent
  ],
  templateUrl: './home.component.html',
  styleUrls: ['./home.component.scss']
})
export class HomeComponent implements OnInit, AfterViewInit {
  @ViewChild('statsSection') statsSection!: ElementRef;
  @ViewChild('featuresSection') featuresSection!: ElementRef;
  
  featuredCourses: Course[] = [];
  stats = [
    { value: 15000, label: 'Étudiants formés', icon: 'users', suffix: '+' },
    { value: 120, label: 'Formations disponibles', icon: 'courses', suffix: '+' },
    { value: 50, label: 'Entreprises partenaires', icon: 'building', suffix: '+' },
    { value: 95, label: 'Taux de satisfaction', icon: 'star', suffix: '%' }
  ];

  features = [
    {
      title: 'Formations certifiantes',
      description: 'Des programmes complets avec certifications reconnues',
      icon: '🎓',
      color: 'blue'
    },
    {
      title: 'Matching intelligent',
      description: 'Recommandations personnalisées basées sur vos compétences',
      icon: '🤖',
      color: 'green'
    },
    {
      title: 'Hackathons & Challenges',
      description: 'Participez à des compétitions et développez vos compétences',
      icon: '💻',
      color: 'purple'
    },
    {
      title: 'Recrutement direct',
      description: 'Connectez-vous directement avec des entreprises',
      icon: '💼',
      color: 'orange'
    }
  ];

  constructor(
    private courseService: CourseService,
    private animationService: AnimationService
  ) {
    gsap.registerPlugin(ScrollTrigger);
  }

  ngOnInit() {
    this.loadFeaturedCourses();
  }

  ngAfterViewInit() {
    this.initAnimations();
  }

  loadFeaturedCourses() {
    this.courseService.getCourses().subscribe(courses => {
      this.featuredCourses = courses.slice(0, 3);
    });
  }

  initAnimations() {
    // Animation du hero
    gsap.from('.hero-title', {
      opacity: 0,
      y: 100,
      duration: 1,
      ease: 'power3.out'
    });

    gsap.from('.hero-subtitle', {
      opacity: 0,
      y: 50,
      duration: 1,
      delay: 0.3,
      ease: 'power3.out'
    });

    gsap.from('.hero-buttons', {
      opacity: 0,
      y: 50,
      duration: 1,
      delay: 0.6,
      ease: 'power3.out'
    });

    gsap.from('.hero-image', {
      opacity: 0,
      x: 100,
      duration: 1,
      delay: 0.3,
      ease: 'power3.out'
    });

    // Animation des features
    gsap.from('.feature-card', {
      scrollTrigger: {
        trigger: '.features-section',
        start: 'top 80%',
      },
      opacity: 0,
      y: 50,
      duration: 0.8,
      stagger: 0.2,
      ease: 'power2.out'
    });

    // Animation des statistiques
    gsap.from('.stat-item', {
      scrollTrigger: {
        trigger: '.stats-section',
        start: 'top 80%',
      },
      opacity: 0,
      scale: 0.5,
      duration: 0.8,
      stagger: 0.1,
      ease: 'back.out(1.7)'
    });
  }
}
