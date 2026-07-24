/**
 * Exemple environment.ts pour SYREV (port 4200).
 * Copier dans le projet SYREV Angular.
 */
export const environment = {
  production: false,
  /** Point d'entrée unique — pas de login direct sur SYREV */
  portalUrl: 'http://localhost:4202',
  keycloak: {
    url: 'http://localhost:8284',
    realm: 'douanes',
    clientId: 'syrev-app',
  },
  apiUrl: 'http://localhost:8081/api',
};
