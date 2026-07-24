/** Build Angular production hors Docker (serveur statique) */
export const environment = {
  production: true,
  portalUrl: 'http://192.168.4.143:8283',
  syrevUrl: 'http://192.168.4.143:8283/syrev/',
  keycloak: {
    url: 'http://192.168.4.143:8283',
    realm: 'douanes',
    clientId: 'dgd-portal',
  },
};
