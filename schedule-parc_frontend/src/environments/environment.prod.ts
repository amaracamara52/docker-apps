/** Build Angular production hors Docker (serveur statique) */
export const environment = {
  production: true,
  portalUrl: 'http://192.168.4.143:8283',
  syrevUrl: 'http://192.168.4.143:8283/syrev/',
  apiUrl: 'http://192.168.4.143:8283',
  defaultauth: 'http://192.168.4.143:8283',
  keycloak: {
    url: 'http://192.168.4.143:8283',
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
