import { environment } from '../../../environments/environment';

/** HTTPS ou localhost — requis pour Web Crypto / PKCE. */
export function isBrowserSecureContext(): boolean {
  if (typeof window === 'undefined') {
    return false;
  }
  return window.isSecureContext === true;
}

export function getPortalOrigin(): string {
  if (typeof window !== 'undefined' && window.location?.origin) {
    return window.location.origin;
  }
  return environment.portalUrl.replace(/\/$/, '');
}

/** Options Keycloak portail — pkceMethod:false obligatoire sur http://IP (keycloak-js 26 default S256). */
export function getPortalKeycloakInitOptions(): {
  onLoad: 'login-required';
  checkLoginIframe: boolean;
  pkceMethod: 'S256' | false;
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
    pkceMethod: false,
    checkLoginIframe: false,
  };
}
