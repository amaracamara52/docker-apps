import type { KeycloakInitOptions } from 'keycloak-js';
import { environment } from '../../../environments/environment';

type PortalEnvironment = typeof environment & {
  keycloakUsePkce?: boolean;
  keycloakPkceMethod?: 'S256' | false;
};

/** S256 = HTTPS / localhost sécurisé ; false = HTTP recette (keycloak-js 25 n'accepte pas plain). */
export type PkceMethod = 'S256' | false;

export function getPkceMethod(): PkceMethod {
  const env = environment as PortalEnvironment;
  if (env.keycloakPkceMethod !== undefined) {
    return env.keycloakPkceMethod;
  }
  if (env.keycloakUsePkce === false) {
    return false;
  }
  if (typeof window === 'undefined') {
    return false;
  }
  if (!window.isSecureContext) {
    return false;
  }
  return typeof crypto !== 'undefined' && crypto.subtle ? 'S256' : false;
}

export function getPortalOrigin(): string {
  if (typeof window !== 'undefined' && window.location?.origin) {
    return window.location.origin;
  }
  return environment.portalUrl.replace(/\/$/, '');
}

/** Options Keycloak — S256 sur HTTPS, PKCE désactivé sur HTTP recette. */
export function getPortalKeycloakInitOptions(): KeycloakInitOptions {
  const origin = getPortalOrigin();
  const pkceMethod = getPkceMethod();

  if (pkceMethod === 'S256') {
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
