export const environment = {
  production: false,
  /** Portail DGD — point d'entrée unique (login Keycloak via dgd-portal) */
  portalUrl: 'http://localhost:4202',
  apiUrl: 'http://localhost:8091',
  /** @deprecated Utiliser apiUrl — conservé pour compatibilité services existants */
  defaultauth: 'http://localhost:8091',
  keycloak: {
    url: 'http://localhost:8284',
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
