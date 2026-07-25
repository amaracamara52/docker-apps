import { environment } from '../../../environments/environment';

type PortalEnvironment = typeof environment & { keycloakUsePkce?: boolean };

/** Web Crypto utilisable (HTTPS, localhost — pas http://IP). */
export function canUsePkce(): boolean {
  const env = environment as PortalEnvironment;
  if (env.keycloakUsePkce === false) {
    return false;
  }
  if (typeof window === 'undefined') {
    return false;
  }
  if (!window.isSecureContext) {
    return false;
  }
  return typeof crypto !== 'undefined' && !!crypto.subtle;
}

export function getPortalOrigin(): string {
  if (typeof window !== 'undefined' && window.location?.origin) {
    return window.location.origin;
  }
  return environment.portalUrl.replace(/\/$/, '');
}

/** Options Keycloak — pkceMethod:false obligatoire sur http://IP (keycloak-js 26 default S256). */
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
