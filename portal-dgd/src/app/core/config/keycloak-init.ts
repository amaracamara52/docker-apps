import { environment } from '../../../environments/environment';
import { isPkceCryptoAvailable } from './pkce-crypto-polyfill';

type PortalEnvironment = typeof environment & { keycloakUsePkce?: boolean };

/** PKCE S256 utilisable (HTTPS, localhost, ou HTTP+polyfill SHA-256). */
export function canUsePkce(): boolean {
  const env = environment as PortalEnvironment;
  if (env.keycloakUsePkce === false) {
    return false;
  }
  if (typeof window === 'undefined') {
    return false;
  }
  return isPkceCryptoAvailable();
}

export function getPortalOrigin(): string {
  if (typeof window !== 'undefined' && window.location?.origin) {
    return window.location.origin;
  }
  return environment.portalUrl.replace(/\/$/, '');
}

/** Options Keycloak — S256 avec polyfill sur http://IP LAN. */
export function getPortalKeycloakInitOptions(): {
  onLoad: 'login-required';
  checkLoginIframe: boolean;
  pkceMethod: 'S256' | false;
  silentCheckSsoRedirectUri?: string;
} {
  const origin = getPortalOrigin();

  if (canUsePkce()) {
    return {
      onLoad: 'login-required',
      silentCheckSsoRedirectUri: `${origin}/assets/silent-check-sso.html`,
      pkceMethod: 'S256',
      checkLoginIframe: false,
    };
  }

  return {
    onLoad: 'login-required',
    pkceMethod: false,
    checkLoginIframe: false,
  };
}
