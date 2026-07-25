import { environment } from '../../../environments/environment';

export interface KeycloakEnvironmentConfig {
  url: string;
  realm: string;
  clientId: string;
  redirectUri: string;
}

export const PORTAL_ENTRY_SESSION_KEY = 'syrev_from_portal';

export type PkceMethod = 'S256' | 'plain' | false;

/** plain = HTTP sur IP LAN ; S256 = HTTPS / localhost sécurisé. */
export function getPkceMethod(): PkceMethod {
  const env = environment as typeof environment & {
    keycloakUsePkce?: boolean;
    keycloakPkceMethod?: PkceMethod;
  };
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
export function getKeycloakInitOptions(): {
  onLoad: 'check-sso';
  checkLoginIframe: boolean;
  redirectUri: string;
  enableLogging: boolean;
  pkceMethod: PkceMethod;
  silentCheckSsoRedirectUri?: string;
} {
  const origin = getSyrevOrigin();
  const pkceMethod = getPkceMethod();

  if (pkceMethod === 'S256') {
    return {
      onLoad: 'check-sso',
      silentCheckSsoRedirectUri: `${origin}/assets/silent-check-sso.html`,
      pkceMethod: 'S256',
      checkLoginIframe: false,
      redirectUri: origin,
      enableLogging: !environment.production,
    };
  }

  if (pkceMethod === 'plain') {
    return {
      onLoad: 'check-sso',
      pkceMethod: 'plain',
      checkLoginIframe: false,
      redirectUri: origin,
      enableLogging: !environment.production,
    };
  }

  return {
    onLoad: 'check-sso',
    pkceMethod: false,
    checkLoginIframe: false,
    redirectUri: origin,
    enableLogging: !environment.production,
  };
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
