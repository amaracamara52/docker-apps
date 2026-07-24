import { KeycloakService } from 'keycloak-angular';
import {
  clearStaleKeycloakStorage,
  getKeycloakConfig,
  getKeycloakInitOptions,
  logKeycloakConfig,
} from '../config/keycloak.config';

export function initializeKeycloak(keycloak: KeycloakService) {
  return () => {
    clearStaleKeycloakStorage();
    logKeycloakConfig();

    const cfg = getKeycloakConfig();

    return keycloak
      .init({
        config: {
          url: cfg.url,
          realm: cfg.realm,
          clientId: cfg.clientId,
        },
        initOptions: getKeycloakInitOptions(),
        bearerExcludedUrls: ['/assets'],
      })
      .catch((err) => {
        console.warn('Keycloak init non bloquant:', err);
        return false;
      });
  };
}
