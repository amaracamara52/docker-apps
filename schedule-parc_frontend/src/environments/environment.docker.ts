export const environment = {
  production: true,
  /** HTTP recette — PKCE désactivé (keycloak-js 25 : S256 ou false uniquement) */
  keycloakPkceMethod: false as const,
  portalUrl: 'http://192.168.4.143:8284',
  syrevUrl: 'http://192.168.4.143:8284/syrev',
  apiUrl: '',
  defaultauth: '',
  keycloak: {
    url: 'http://192.168.4.143:8284',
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
