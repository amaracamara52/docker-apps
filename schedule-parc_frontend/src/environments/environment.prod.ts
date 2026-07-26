/** Build Angular production hors Docker (serveur statique) */
export const environment = {
  production: true,
  portalUrl: 'http://41.77.184.36:9084',
  syrevUrl: 'http://41.77.184.36:9084/syrev/',
  apiUrl: 'http://41.77.184.36:9084',
  defaultauth: 'http://41.77.184.36:9084',
  keycloak: {
    url: 'http://41.77.184.36:9084',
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
