import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-image-gallery',
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="grid grid-cols-2 md:grid-cols-4 gap-4">
      <div *ngFor="let image of images; let i = index" 
           class="relative overflow-hidden rounded-lg cursor-pointer group"
           (click)="openLightbox(i)">
        <img [src]="image" [alt]="'Gallery image ' + i" 
             class="w-full h-48 object-cover transition-transform duration-500 group-hover:scale-110">
        <div class="absolute inset-0 bg-black bg-opacity-0 group-hover:bg-opacity-30 transition-all duration-300"></div>
      </div>
    </div>

    <!-- Lightbox -->
    <div *ngIf="lightboxOpen" 
         class="fixed inset-0 bg-black bg-opacity-90 z-50 flex items-center justify-center"
         (click)="closeLightbox()">
      <button class="absolute top-4 right-4 text-white text-4xl">&times;</button>
      <img [src]="images[currentIndex]" class="max-h-[90vh] max-w-[90vw] object-contain">
    </div>
  `
})
export class ImageGalleryComponent {
  @Input() images: string[] = [
    'https://images.unsplash.com/photo-1522202176988-66273c2fd55f',
    'https://images.unsplash.com/photo-1523240795612-9a054b0db644',
    'https://images.unsplash.com/photo-1524178232363-1fb2b075b655',
    'https://images.unsplash.com/photo-1522071820081-009f0129c71c'
  ];
  
  lightboxOpen = false;
  currentIndex = 0;

  openLightbox(index: number) {
    this.currentIndex = index;
    this.lightboxOpen = true;
    document.body.style.overflow = 'hidden';
  }

  closeLightbox() {
    this.lightboxOpen = false;
    document.body.style.overflow = 'auto';
  }
}
