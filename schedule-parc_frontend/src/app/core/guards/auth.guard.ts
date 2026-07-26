import { Injectable } from '@angular/core';
import { ActivatedRouteSnapshot, Router, RouterStateSnapshot, UrlTree } from '@angular/router';
import { Observable, of } from 'rxjs';
import { catchError, map } from 'rxjs/operators';
import { redirectToPortal } from '../config/keycloak.config';
import { KeycloakAuthService } from '../services/keycloak-auth.service';

@Injectable({ providedIn: 'root' })
export class AuthGuard {
  constructor(
    private keycloakAuth: KeycloakAuthService,
    private router: Router
  ) {}

  canActivate(
    _route: ActivatedRouteSnapshot,
    _state: RouterStateSnapshot
  ): Observable<boolean | UrlTree> | boolean | UrlTree {
    if (!this.keycloakAuth.isLoggedIn()) {
      redirectToPortal();
      return false;
    }

    return this.keycloakAuth.ensureUserSynced().pipe(
      map(() => true),
      catchError((err) => {
        console.error('Erreur synchronisation utilisateur Keycloak', err);
        if (err?.status === 403) {
          return of(this.router.createUrlTree(['/auth/unauthorized']));
        }
        // Backend lent ou indisponible — accès avec profil JWT Keycloak
        if (err?.status === 0 || (err?.status ?? 0) >= 502) {
          return of(true);
        }
        redirectToPortal();
        return of(false);
      })
    );
  }
}
