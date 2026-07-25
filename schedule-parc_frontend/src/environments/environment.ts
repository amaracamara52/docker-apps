export const environment = {
  production: false,
  /** Portail DGD — point d'entrée unique (login Keycloak via dgd-portal) */
  portalUrl: 'http://192.168.4.143:8284',
  apiUrl: 'http://192.168.4.143:8284',
  /** @deprecated Utiliser apiUrl — conservé pour compatibilité services existants */
  defaultauth: 'http://192.168.4.143:8284',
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
