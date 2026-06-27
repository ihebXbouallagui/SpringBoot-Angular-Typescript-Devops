import { ApplicationConfig, APP_INITIALIZER } from '@angular/core';
import { provideRouter } from '@angular/router';
import { provideHttpClient, HTTP_INTERCEPTORS } from '@angular/common/http';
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
        // Not authenticated, redirect to login
        keycloak.login({
          redirectUri: window.location.origin + window.location.pathname
        });
        return false;
      }
      
      // Get user roles
      const roles = keycloak.getUserRoles();
      console.log('User roles:', roles);
      
      // Redirect based on role
      if (roles.includes('admin')) {
        // Admin user - redirect to Back Office
        const currentPath = window.location.pathname;
        if (!currentPath.startsWith('/backoffice')) {
          window.location.href = '/backoffice/';
        }
      } else if (roles.includes('user')) {
        // Regular user - stay in Front Office
        const currentPath = window.location.pathname;
        if (currentPath.startsWith('/backoffice')) {
          alert('Accès refusé. Vous n\'avez pas les permissions pour accéder au Back Office.');
          window.location.href = '/';
        }
      }
      
      return authenticated;
    });
}

export const appConfig: ApplicationConfig = {
  providers: [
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
