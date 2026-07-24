import { Injectable } from '@angular/core';
import { CanActivate, UrlTree } from '@angular/router';
import { hasValidPortalEntry, redirectToPortal } from '../config/keycloak.config';

/**
 * Bloque l'accès direct à SYREV — exige un passage par le portail DGD (?from=portal).
 * @see Guide intégration Keycloak DGD
 */
@Injectable({ providedIn: 'root' })
export class PortalEntryGuard implements CanActivate {
  canActivate(): boolean | UrlTree {
    if (hasValidPortalEntry()) {
      return true;
    }
    redirectToPortal();
    return false;
  }
}
