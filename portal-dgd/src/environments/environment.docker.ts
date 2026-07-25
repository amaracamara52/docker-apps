export const environment = {
  production: true,
  /** HTTP recette — PKCE désactivé (keycloak-js 25 : S256 ou false uniquement) */
  keycloakPkceMethod: false as const,
  portalUrl: '__PORTAL_PUBLIC_URL__',
  syrevUrl: '__SYREV_FRONTEND_PUBLIC_URL__',
  keycloak: {
    url: '__KEYCLOAK_PUBLIC_URL__',
    realm: 'douanes',
    clientId: 'dgd-portal',
  },
};
