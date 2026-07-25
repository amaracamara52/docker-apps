import type { KeycloakInitOptions } from 'keycloak-js';
import { environment } from '../../../environments/environment';

type PortalEnvironment = typeof environment & {
  keycloakUsePkce?: boolean;
  keycloakPkceMethod?: 'S256' | 'plain' | false;
};

/** plain = HTTP sur IP LAN (sans crypto.subtle) ; S256 = HTTPS / localhost sécurisé. */
export type PkceMethod = 'S256' | 'plain' | false;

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
    return 'plain';
  }
  return typeof crypto !== 'undefined' && crypto.subtle ? 'S256' : 'plain';
}

export function getPortalOrigin(): string {
  if (typeof window !== 'undefined' && window.location?.origin) {
    return window.location.origin;
  }
  return environment.portalUrl.replace(/\/$/, '');
}

/** Options Keycloak — plain PKCE sur http://IP, S256 sur HTTPS. */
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

  if (pkceMethod === 'plain') {
    // keycloak-js supporte plain à l'exécution ; types TS limités à S256 | false
    return {
      onLoad: 'login-required',
      pkceMethod: 'plain',
      checkLoginIframe: false,
    } as unknown as KeycloakInitOptions;
  }

  return {
    onLoad: 'login-required',
    pkceMethod: false,
    checkLoginIframe: false,
  };
}
