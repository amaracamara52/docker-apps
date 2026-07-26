import type { KeycloakInitOptions } from 'keycloak-js';
import { environment } from '../../../environments/environment';
import { ensureCryptoSubtleForPkce } from '../polyfills/crypto-subtle-pkce.polyfill';

export interface KeycloakEnvironmentConfig {
  url: string;
  realm: string;
  clientId: string;
  redirectUri: string;
}

export const PORTAL_ENTRY_SESSION_KEY = 'syrev_from_portal';

export type PkceMethod = 'S256' | false;

export function getPkceMethod(): PkceMethod {
  const env = environment as typeof environment & {
    keycloakUsePkce?: boolean;
    keycloakPkceMethod?: PkceMethod;
  };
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

/** @deprecated Utiliser getPkceMethod() */
export function canUsePkce(): boolean {
  return getPkceMethod() === 'S256';
}

/** URL du portail DGD (login utilisateur). */
export function getPortalUrl(): string {
  if (typeof window !== 'undefined' && window.location?.origin) {
    return window.location.origin;
  }
  const portalUrl = (environment as { portalUrl?: string }).portalUrl;
  if (portalUrl) {
    return portalUrl.replace(/\/$/, '');
  }
  return 'http://192.168.4.143:8284';
}

/** Origine SYREV (cette application Angular). */
export function getSyrevOrigin(): string {
  if (typeof window !== 'undefined' && window.location?.origin) {
    const baseHref = document.querySelector('base')?.getAttribute('href') ?? '/';
    const path = baseHref.startsWith('/') ? baseHref.replace(/\/$/, '') : '';
    return `${window.location.origin}${path}`;
  }
  const syrevUrl = (environment as { syrevUrl?: string }).syrevUrl;
  if (syrevUrl) {
    return syrevUrl.replace(/\/$/, '');
  }
  return 'http://192.168.4.143:8284/syrev';
}

export function getPortalRedirectUrl(): string {
  return `${getPortalUrl()}?app=syrev`;
}

export function redirectToPortal(): void {
  window.location.href = getPortalRedirectUrl();
}

/** Marque l'accès via le portail (?from=portal). */
export function capturePortalEntryFromUrl(): void {
  const params = new URLSearchParams(window.location.search);
  if (params.get('from') === 'portal') {
    sessionStorage.setItem(PORTAL_ENTRY_SESSION_KEY, 'true');
  }
}

export function hasValidPortalEntry(): boolean {
  capturePortalEntryFromUrl();
  return sessionStorage.getItem(PORTAL_ENTRY_SESSION_KEY) === 'true';
}

/** Configuration Keycloak centralisée — client syrev-app, realm douanes. */
export function getKeycloakConfig(): KeycloakEnvironmentConfig {
  const cfg = environment.keycloak;
  const keycloakUrl =
    typeof window !== 'undefined' && window.location?.origin
      ? window.location.origin
      : cfg.url.replace(/\/$/, '');
  return {
    url: keycloakUrl,
    realm: cfg.realm,
    clientId: cfg.clientId,
    redirectUri: getSyrevOrigin(),
  };
}

export function getKeycloakRedirectUri(): string {
  return getKeycloakConfig().redirectUri;
}

export function getKeycloakPostLogoutRedirectUri(): string {
  return getPortalUrl();
}

/** Init SSO — session ouverte par le portail DGD (pas de login direct sur SYREV). */
export function getKeycloakInitOptions(): KeycloakInitOptions {
  const origin = getSyrevOrigin();
  const pkceMethod = getPkceMethod();
  const fromPortal = sessionStorage.getItem(PORTAL_ENTRY_SESSION_KEY) === 'true';
  /** login-required : SSO fiable après passage portail (HTTP / cookies 3rd-party) */
  const onLoad: KeycloakInitOptions['onLoad'] = fromPortal ? 'login-required' : 'check-sso';

  const options: KeycloakInitOptions = {
    onLoad,
    checkLoginIframe: false,
    redirectUri: origin,
    scope: 'openid profile email roles',
    enableLogging: !environment.production,
  };

  if (pkceMethod === 'S256') {
    options.pkceMethod = 'S256';
    if (onLoad === 'check-sso') {
      options.silentCheckSsoRedirectUri = `${origin}/assets/silent-check-sso.html`;
    }
  } else {
    options.pkceMethod = false;
  }

  return options;
}

export function isOAuthCallbackUrl(): boolean {
  const href = `${window.location.href}${window.location.hash}`;
  return href.includes('code=') || href.includes('state=') || href.includes('error=');
}

/** Supprime le cache Keycloak obsolète (anciens clients / realms). */
export function clearStaleKeycloakStorage(): void {
  if (isOAuthCallbackUrl()) {
    return;
  }

  const { realm, clientId } = getKeycloakConfig();
  const validFragment = `${realm}-${clientId}`;
  const staleMarkers = ['schedule-parc', 'schedule-parc-frontend', 'dgd-portal'];

  [localStorage, sessionStorage].forEach((storage) => {
    Object.keys(storage).forEach((key) => {
      if (key === PORTAL_ENTRY_SESSION_KEY) {
        return;
      }
      const value = storage.getItem(key) ?? '';
      const isKeycloakKey =
        key.startsWith('kc-') || key.includes('keycloak') || key.includes('KEYCLOAK');
      const hasStaleMarker = staleMarkers.some(
        (marker) => key.includes(marker) || value.includes(marker)
      );
      const isWrongClientCache =
        isKeycloakKey && !key.includes(validFragment) && !key.includes(clientId);

      if (hasStaleMarker || isWrongClientCache) {
        storage.removeItem(key);
      }
    });
  });
}

export function logKeycloakConfig(): void {
  const cfg = getKeycloakConfig();
  console.info('[Keycloak SYREV] Configuration:', {
    ...cfg,
    portalUrl: getPortalUrl(),
    mode: 'check-sso (via portail DGD)',
  });
}
