import { Component, Input, OnInit, ElementRef, ViewChild, AfterViewInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { gsap } from 'gsap';
import { ScrollTrigger } from 'gsap/ScrollTrigger';

@Component({
  selector: 'app-animated-counter',
  standalone: true,
  imports: [CommonModule],
  template: `<span #counter class="inline-block">{{ currentValue }}</span>`
})
export class AnimatedCounterComponent implements OnInit, AfterViewInit, OnDestroy {
  @ViewChild('counter', { static: true }) counter!: ElementRef;
  @Input() start: number = 0;
  @Input() end: number = 100;
  @Input() duration: number = 2;
  @Input() delay: number = 0;

  currentValue: number = this.start;
  private animation: gsap.core.Tween | null = null;

  ngOnInit() {
    gsap.registerPlugin(ScrollTrigger);
  }

  ngAfterViewInit() {
    this.animation = gsap.fromTo(this.counter.nativeElement,
      {
        innerHTML: this.start
      },
      {
        innerHTML: this.end,
        duration: this.duration,
        delay: this.delay,
        ease: 'power2.out',
        scrollTrigger: {
          trigger: this.counter.nativeElement,
          start: 'top 80%',
          once: true
        },
        onUpdate: () => {
          this.currentValue = Math.ceil(Number(this.counter.nativeElement.innerHTML));
        },
        modifiers: {
          innerHTML: (value: string) => {
            return Math.ceil(Number(value)).toString();
          }
        }
      }
    );
  }

  ngOnDestroy() {
    if (this.animation) {
      this.animation.kill();
    }
    ScrollTrigger.getAll().forEach(trigger => trigger.kill());
  }
}
