export const environment = {
  production: true,
  /** HTTP recette — PKCE plain (compatible http://IP sans Web Crypto) */
  keycloakPkceMethod: 'plain' as const,
  portalUrl: '__PORTAL_PUBLIC_URL__',
  syrevUrl: '__SYREV_FRONTEND_PUBLIC_URL__',
  apiUrl: '',
  defaultauth: '',
  keycloak: {
    url: '__KEYCLOAK_PUBLIC_URL__',
    realm: 'douanes',
    clientId: 'syrev-app',
  },
  firebaseConfig: {
    apiKey: '',
    authDomain: '',
    databaseURL: '',
    projectId: '',
    storageBucket: '',
    messagingSenderId: '',
    appId: '',
    measurementId: ''
  }
};
