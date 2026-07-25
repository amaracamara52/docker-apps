import type { KeycloakInitOptions } from 'keycloak-js';
import { environment } from '../../../environments/environment';
import { ensureCryptoSubtleForPkce } from '../polyfills/crypto-subtle-pkce.polyfill';

type PortalEnvironment = typeof environment & {
  keycloakUsePkce?: boolean;
  keycloakPkceMethod?: 'S256' | false;
};

export type PkceMethod = 'S256' | false;

export function getPkceMethod(): PkceMethod {
  const env = environment as PortalEnvironment;
  if (env.keycloakUsePkce === false) {
    return false;
  }
  const configured = (env as { keycloakPkceMethod?: unknown }).keycloakPkceMethod;
  if (configured === false) {
    return false;
  }
  if (typeof window === 'undefined') {
    return false;
  }
  ensureCryptoSubtleForPkce();
  return 'S256';
}

export function getPortalOrigin(): string {
  if (typeof window !== 'undefined' && window.location?.origin) {
    return window.location.origin;
  }
  return environment.portalUrl.replace(/\/$/, '');
}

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
