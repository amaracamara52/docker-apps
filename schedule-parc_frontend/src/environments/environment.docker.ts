export const environment = {
  production: true,
  /** HTTP recette — PKCE plain (compatible http://IP sans Web Crypto) */
  keycloakPkceMethod: 'plain' as const,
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
