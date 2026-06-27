import { ApplicationConfig, provideZoneChangeDetection, APP_INITIALIZER } from '@angular/core';
import { provideHttpClient, HTTP_INTERCEPTORS } from '@angular/common/http';
import { provideRouter } from '@angular/router';
import { KeycloakService } from 'keycloak-angular';
import { AuthInterceptor } from './core/interceptors/auth.interceptor';

import { routes } from './app.routes';

function kcInit(keycloak: KeycloakService) {
  return () =>
    keycloak.init({
      config: {
        url: 'http://localhost:9090',
        realm: 'Ezlearning',
        clientId: 'frontend',
      },
      initOptions: {
        onLoad: 'check-sso',
        checkLoginIframe: false,
        pkceMethod: 'S256',
      },
    }).then((authenticated) => {
      if (!authenticated) {
        // Not authenticated, redirect to login with proper redirect URI
        keycloak.login({
          redirectUri: window.location.origin + '/backoffice/'
        });
        return false;
      }
      
      // Get user roles
      const roles = keycloak.getUserRoles();
      console.log('Back Office - User roles:', roles);
      
      // Only allow admin users in Back Office
      if (!roles.includes('admin')) {
        // Not an admin - redirect to Front Office
        alert('Accès refusé. Vous devez être administrateur pour accéder au Back Office.');
        window.location.href = '/';
        return false;
      }
      
      return authenticated;
    });
}

export const appConfig: ApplicationConfig = {
  providers: [
    provideZoneChangeDetection({ eventCoalescing: true }),
    provideRouter(routes),
    provideHttpClient(),
    KeycloakService,
    {
      provide: APP_INITIALIZER,
      useFactory: kcInit,
      multi: true,
      deps: [KeycloakService],
    },
    {
      provide: HTTP_INTERCEPTORS,
      useClass: AuthInterceptor,
      multi: true,
    },
  ]
};
