import { inject } from '@angular/core';
import { CanActivateFn } from '@angular/router';
import Keycloak from 'keycloak-js';
import { environment } from '../environments/environment';

/** Bloque l'accès direct à SYREV — l'utilisateur doit passer par le portail DGD. */
export const portalEntryGuard: CanActivateFn = () => {
  const params = new URLSearchParams(window.location.search);
  if (params.get('from') !== 'portal') {
    const portal = new URL(environment.portalUrl);
    portal.searchParams.set('app', 'syrev');
    window.location.href = portal.toString();
    return false;
  }
  return true;
};

/**
 * Authentification SSO Keycloak.
 * Si non connecté → redirection vers le portail (pas de page login Keycloak directe).
 */
export const authGuard: CanActivateFn = async () => {
  const keycloak = inject(Keycloak);

  if (keycloak.authenticated) {
    return true;
  }

  window.location.href = environment.portalUrl;
  return false;
};

/** Vérifie qu'au moins un rôle SYREV est présent dans le token. */
export function syrevRoleGuard(...roles: string[]): CanActivateFn {
  return () => {
    const keycloak = inject(Keycloak);
    if (roles.some((role) => keycloak.hasRealmRole(role))) {
      return true;
    }
    window.location.href = environment.portalUrl;
    return false;
  };
}
