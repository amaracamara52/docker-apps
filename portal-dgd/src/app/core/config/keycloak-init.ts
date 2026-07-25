import { environment } from '../../../environments/environment';

/** HTTPS ou localhost — requis pour Web Crypto / PKCE. */
export function isBrowserSecureContext(): boolean {
  if (typeof window === 'undefined') {
    return true;
  }
  if (window.isSecureContext) {
    return true;
  }
  return typeof crypto !== 'undefined' && !!crypto.subtle;
}

export function getPortalOrigin(): string {
  if (typeof window !== 'undefined' && window.location?.origin) {
    return window.location.origin;
  }
  return environment.portalUrl.replace(/\/$/, '');
}

/** Options Keycloak portail — sans PKCE sur http://IP (recette LAN). */
export function getPortalKeycloakInitOptions(): {
  onLoad: 'login-required';
  checkLoginIframe: boolean;
  pkceMethod?: 'S256';
  silentCheckSsoRedirectUri?: string;
} {
  const origin = getPortalOrigin();
  const secure = isBrowserSecureContext();

  if (secure) {
    return {
      onLoad: 'login-required',
      silentCheckSsoRedirectUri: `${origin}/assets/silent-check-sso.html`,
      pkceMethod: 'S256',
      checkLoginIframe: false,
    };
  }

  return {
    onLoad: 'login-required',
    checkLoginIframe: false,
  };
}
