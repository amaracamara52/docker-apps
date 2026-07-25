export const environment = {
  production: true,
  /** HTTP recette — PKCE S256 via polyfill SHA-256 (pkce-crypto-polyfill.ts) */
  portalUrl: '__PORTAL_PUBLIC_URL__',
  syrevUrl: '__SYREV_FRONTEND_PUBLIC_URL__',
  keycloak: {
    url: '__KEYCLOAK_PUBLIC_URL__',
    realm: 'douanes',
    clientId: 'dgd-portal',
  },
};
