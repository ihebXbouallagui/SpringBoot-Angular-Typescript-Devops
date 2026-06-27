import { Component, AfterViewInit, CUSTOM_ELEMENTS_SCHEMA } from '@angular/core';
import { CommonModule } from '@angular/common';
import { register } from 'swiper/element/bundle';
import { gsap } from 'gsap';

// Register Swiper custom elements
register();

@Component({
  selector: 'app-testimonials',
  standalone: true,
  imports: [CommonModule],
  schemas: [CUSTOM_ELEMENTS_SCHEMA],
  templateUrl: './testimonials.component.html',
  styleUrls: ['./testimonials.component.scss']
})
export class TestimonialsComponent implements AfterViewInit {
  testimonials = [
    {
      name: 'Sophie Martin',
      role: 'Développeuse Full Stack',
      company: 'TechCorp',
      image: 'https://randomuser.me/api/portraits/women/44.jpg',
      content: 'Grâce à EZ-Learning, j\'ai pu me reconvertir dans le développement web. Les formations sont de qualité et le support est excellent.',
      rating: 5,
      date: 'Il y a 2 mois'
    },
    {
      name: 'Thomas Bernard',
      role: 'Data Scientist',
      company: 'DataLabs',
      image: 'https://randomuser.me/api/portraits/men/46.jpg',
      content: 'La plateforme m\'a aidé à obtenir ma certification en Data Science. Le système de matching avec les entreprises est très efficace.',
      rating: 5,
      date: 'Il y a 1 mois'
    },
    {
      name: 'Marie Dubois',
      role: 'UX Designer',
      company: 'DesignStudio',
      image: 'https://randomuser.me/api/portraits/women/63.jpg',
      content: 'Les hackathons organisés sont très stimulants. J\'ai pu rencontrer des professionnels et décrocher un emploi.',
      rating: 4,
      date: 'Il y a 3 semaines'
    },
    {
      name: 'Lucas Petit',
      role: 'Chef de projet',
      company: 'InnovTech',
      image: 'https://randomuser.me/api/portraits/men/32.jpg',
      content: 'Une plateforme complète qui couvre tous les aspects de la formation professionnelle. Je recommande vivement.',
      rating: 5,
      date: 'Il y a 2 semaines'
    }
  ];

  swiperConfig = {
    slidesPerView: 1,
    spaceBetween: 20,
    loop: true,
    autoplay: {
      delay: 5000,
      disableOnInteraction: false,
    },
    pagination: {
      clickable: true,
    },
    navigation: true,
    breakpoints: {
      640: {
        slidesPerView: 2,
        spaceBetween: 20,
      },
      1024: {
        slidesPerView: 3,
        spaceBetween: 30,
      },
    },
  };

  ngAfterViewInit() {
    // Initialize Swiper
    const swiperEl = document.querySelector('swiper-container');
    if (swiperEl) {
      Object.assign(swiperEl, this.swiperConfig);
      // @ts-ignore
      swiperEl.initialize();
    }

    // GSAP animations
    gsap.from('.testimonial-card', {
      scrollTrigger: {
        trigger: '.testimonials-section',
        start: 'top 80%',
      },
      opacity: 0,
      y: 50,
      duration: 0.8,
      stagger: 0.2
    });
  }
}
