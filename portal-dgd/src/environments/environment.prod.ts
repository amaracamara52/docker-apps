/** Build Angular production hors Docker (serveur statique) */
export const environment = {
  production: true,
  portalUrl: 'http://41.77.184.36:9084',
  syrevUrl: 'http://41.77.184.36:9084/syrev/',
  keycloak: {
    url: 'http://41.77.184.36:9084',
    realm: 'douanes',
    clientId: 'dgd-portal',
  },
};
