import { Injectable } from '@angular/core';
import { gsap } from 'gsap';
import { ScrollTrigger } from 'gsap/ScrollTrigger';

@Injectable({
  providedIn: 'root'
})
export class AnimationService {
  
  constructor() {
    gsap.registerPlugin(ScrollTrigger);
  }

  fadeIn(element: string, delay: number = 0, duration: number = 1) {
    return gsap.fromTo(element, 
      { opacity: 0, y: 50 },
      { 
        opacity: 1, 
        y: 0, 
        duration: duration, 
        delay: delay,
        ease: 'power3.out'
      }
    );
  }

  slideInFromLeft(element: string, delay: number = 0) {
    return gsap.fromTo(element,
      { x: -100, opacity: 0 },
      {
        x: 0,
        opacity: 1,
        duration: 1,
        delay: delay,
        ease: 'back.out(1.7)'
      }
    );
  }

  slideInFromRight(element: string, delay: number = 0) {
    return gsap.fromTo(element,
      { x: 100, opacity: 0 },
      {
        x: 0,
        opacity: 1,
        duration: 1,
        delay: delay,
        ease: 'back.out(1.7)'
      }
    );
  }

  staggerFadeIn(elements: string, staggerAmount: number = 0.1) {
    return gsap.fromTo(elements,
      { opacity: 0, y: 30 },
      {
        opacity: 1,
        y: 0,
        duration: 0.6,
        stagger: staggerAmount,
        ease: 'power2.out'
      }
    );
  }

  createScrollTrigger(trigger: string, animation: gsap.core.Tween) {
    return ScrollTrigger.create({
      trigger: trigger,
      start: 'top 80%',
      animation: animation,
      once: true
    });
  }

  pulse(element: string) {
    return gsap.to(element, {
      scale: 1.05,
      duration: 0.2,
      yoyo: true,
      repeat: 1
    });
  }

  rotate(element: string) {
    return gsap.to(element, {
      rotation: 360,
      duration: 1,
      ease: 'power2.inOut'
    });
  }
}
