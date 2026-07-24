export const environment = {
  production: true,
  portalUrl: '__PORTAL_PUBLIC_URL__',
  syrevUrl: '__SYREV_FRONTEND_PUBLIC_URL__',
  apiUrl: '__SYREV_BACKEND_PUBLIC_URL__',
  defaultauth: '__SYREV_BACKEND_PUBLIC_URL__',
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
