export const environment = {
  production: true,
  portalUrl: 'https://portail.votre-domaine.com',
  apiUrl: 'http://192.168.4.143:8283/schedule-parc-test',
  defaultauth: 'http://192.168.4.143:8283/schedule-parc-test',
  keycloak: {
    url: 'https://auth.votre-domaine.com',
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
