import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  standalone: true,
  selector: 'app-packs-communication',
  imports: [RouterLink],
  template: `
    <div class="p-4">
      <h1 class="fs-2 fw-bold text-dark mb-2">Packs & Communication</h1>
      <p class="text-muted mb-4">Gestion des packs de formation avec leurs contenus intégrés.</p>
      
      <div class="row g-4">
        <div class="col-12 col-md-6 col-lg-4">
          <a routerLink="/training-packs" class="d-block p-4 rounded-4 shadow-sm text-decoration-none custom-card custom-card-blue hover-lift">
            <div class="d-flex align-items-center gap-3 mb-3">
              <div class="icon-box-overlay d-flex align-items-center justify-content-center rounded-3 bg-white bg-opacity-25">
                <svg class="icon-svg text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M20 13V6a2 2 0 00-2-2H6a2 2 0 00-2 2v7m16 0v5a2 2 0 01-2 2H6a2 2 0 01-2-2v-5m16 0h-2.586a1 1 0 00-.707.293l-2.414 2.414a1 1 0 01-.707.293h-3.172a1 1 0 01-.707-.293l-2.414-2.414A1 1 0 006.586 13H4"/>
                </svg>
              </div>
              <h2 class="fs-5 fw-bold text-white mb-0">Packs de Formation</h2>
            </div>
            <p class="text-white-50 mb-4 fs-6">Créez et gérez vos packs de formation avec leurs contenus (formations et certifications).</p>
            <div class="d-flex align-items-center text-white fw-bold custom-btn-link">
              Accéder
              <svg class="ms-2 icon-sm" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13 7l5 5m0 0l-5 5m5-5H6"/>
              </svg>
            </div>
          </a>
        </div>

        <div class="col-12 col-md-6 col-lg-4">
          <a routerLink="/communications" class="d-block p-4 rounded-4 shadow-sm text-decoration-none custom-card custom-card-purple hover-lift">
            <div class="d-flex align-items-center gap-3 mb-3">
              <div class="icon-box-overlay d-flex align-items-center justify-content-center rounded-3 bg-white bg-opacity-25">
                <svg class="icon-svg text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 12h.01M12 12h.01M16 12h.01M21 12c0 4.418-4.03 8-9 8a9.863 9.863 0 01-4.255-.949L3 20l1.395-3.72C3.512 15.042 3 13.574 3 12c0-4.418 4.03-8 9-8s9 3.582 9 8z"/>
                </svg>
              </div>
              <h2 class="fs-5 fw-bold text-white mb-0">Communication</h2>
            </div>
            <p class="text-white-50 mb-4 fs-6">Gérez les annonces, messages et alertes envoyés aux utilisateurs.</p>
            <div class="d-flex align-items-center text-white fw-bold custom-btn-link">
              Accéder
              <svg class="ms-2 icon-sm" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13 7l5 5m0 0l-5 5m5-5H6"/>
              </svg>
            </div>
          </a>
        </div>

        <div class="col-12 col-md-6 col-lg-4">
          <a routerLink="/language-chatbot" class="d-block p-4 rounded-4 shadow-sm text-decoration-none custom-card custom-card-green hover-lift">
            <div class="d-flex align-items-center gap-3 mb-3">
              <div class="icon-box-overlay d-flex align-items-center justify-content-center rounded-3 bg-white bg-opacity-25">
                <svg class="icon-svg text-white" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M8 10h.01M12 10h.01M16 10h.01M9 16H5a2 2 0 01-2-2V6a2 2 0 012-2h14a2 2 0 012 2v8a2 2 0 01-2 2h-5l-5 5v-5z"/>
                </svg>
              </div>
              <h2 class="fs-5 fw-bold text-white mb-0">Assistante Chatbot</h2>
            </div>
            <p class="text-white-50 mb-4 fs-6">Gérez et surveillez l'IA conversationnelle multilingue de la plateforme.</p>
            <div class="d-flex align-items-center text-white fw-bold custom-btn-link">
              Accéder
              <svg class="ms-2 icon-sm" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M13 7l5 5m0 0l-5 5m5-5H6"/>
              </svg>
            </div>
          </a>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .custom-card {
      transition: all 0.3s ease;
      position: relative;
      overflow: hidden;
      border: none !important;
    }
    .custom-card:hover {
      box-shadow: 0 15px 30px rgba(0,0,0,0.15) !important;
      transform: translateY(-5px);
    }
    .custom-card-blue {
      background: linear-gradient(135deg, #3b82f6 0%, #2563eb 100%);
    }
    .custom-card-purple {
      background: linear-gradient(135deg, #a855f7 0%, #4f46e5 100%);
    }
    .custom-card-green {
      background: linear-gradient(135deg, #10b981 0%, #059669 100%);
    }
    .icon-box-overlay {
      width: 48px;
      height: 48px;
    }
    .icon-svg {
      width: 28px;
      height: 28px;
    }
    .icon-sm {
      width: 20px;
      height: 20px;
      transition: all 0.3s ease;
    }
    .hover-lift:hover .custom-btn-link {
      padding-left: 5px;
    }
    .hover-lift:hover .icon-sm {
      transform: translateX(4px);
    }
  `]
})
export class PacksCommunicationComponent {}
