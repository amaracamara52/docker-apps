import { KeycloakService } from 'keycloak-angular';
import {
  capturePortalEntryFromUrl,
  clearStaleKeycloakStorage,
  getKeycloakConfig,
  getKeycloakInitOptions,
  logKeycloakConfig,
} from '../config/keycloak.config';

export function initializeKeycloak(keycloak: KeycloakService) {
  return () => {
    capturePortalEntryFromUrl();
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
