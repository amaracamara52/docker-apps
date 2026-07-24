import { Injectable } from '@angular/core';
import { CanActivate, Router, UrlTree } from '@angular/router';
import { Observable, of } from 'rxjs';
import { catchError, map } from 'rxjs/operators';
import { redirectToPortal } from '../config/keycloak.config';
import { KeycloakAuthService } from '../services/keycloak-auth.service';

@Injectable({ providedIn: 'root' })
export class LivreurGuard implements CanActivate {
  constructor(
    private auth: KeycloakAuthService,
    private router: Router
  ) {}

  canActivate(): boolean | UrlTree | Observable<boolean | UrlTree> {
    if (!this.auth.isLoggedIn()) {
      redirectToPortal();
      return false;
    }

    return this.auth.ensureUserSynced().pipe(
      map(() => {
        if (this.auth.hasRole('LIVREUR')) {
          return true;
        }
        return this.router.createUrlTree(['/auth/unauthorized']);
      }),
      catchError(() => of(this.router.createUrlTree(['/auth/unauthorized'])))
    );
  }
}
