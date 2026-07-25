export const environment = {
  production: true,
  /** HTTP recette — PKCE S256 via polyfill crypto.subtle */
  keycloakPkceMethod: 'S256' as const,
  portalUrl: '__PORTAL_PUBLIC_URL__',
  syrevUrl: '__SYREV_FRONTEND_PUBLIC_URL__',
  keycloak: {
    url: '__KEYCLOAK_PUBLIC_URL__',
    realm: 'douanes',
    clientId: 'dgd-portal',
  },
};
