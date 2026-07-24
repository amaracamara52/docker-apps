/**
 * Exemple app.config.ts pour SYREV — accès via portail DGD (4202).
 *
 * Flux :
 * 1. Utilisateur se connecte sur http://localhost:4202 (client dgd-portal)
 * 2. Clic sur la carte SYREV → http://localhost:4200?from=portal&app=syrev
 * 3. SYREV : check-sso réutilise la session Keycloak (SSO)
 * 4. Accès direct à :4200 sans ?from=portal → redirection vers le portail
 */
import { ApplicationConfig } from '@angular/core';
import { provideRouter } from '@angular/router';
import {
  provideKeycloak,
  withAutoRefreshToken,
  AutoRefreshTokenService,
  UserActivityService,
} from 'keycloak-angular';
import { environment } from './environments/environment';
import { routes } from './app.routes';

export const appConfig: ApplicationConfig = {
  providers: [
    provideRouter(routes),
    provideKeycloak({
      config: {
        url: environment.keycloak.url,
        realm: environment.keycloak.realm,
        clientId: environment.keycloak.clientId,
      },
      initOptions: {
        onLoad: 'check-sso',
        silentCheckSsoRedirectUri:
          window.location.origin + '/assets/silent-check-sso.html',
        pkceMethod: 'S256',
        checkLoginIframe: false,
      },
      features: [
        withAutoRefreshToken({
          onInactivityTimeout: 'logout',
          sessionTimeout: 300000,
        }),
      ],
      providers: [AutoRefreshTokenService, UserActivityService],
    }),
  ],
};
