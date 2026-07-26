import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { KeycloakService } from 'keycloak-angular';
import { Observable, from, of, throwError } from 'rxjs';
import { catchError, map, switchMap, tap } from 'rxjs/operators';
import { environment } from '../../../environments/environment';
import { TokenStorageService } from './token-storage.service';
import {
  getKeycloakPostLogoutRedirectUri,
  logKeycloakConfig,
  redirectToPortal,
} from '../config/keycloak.config';

export interface UtilisateurDto {
  uuid: string;
  email: string;
  nom: string;
  prenom: string;
  username: string;
  telephone?: string;
  roles: string[];
  codeDeclarant?: string;
  enabled: boolean;
}

const ROLE_PRIORITY = [
  'ADMIN',
  'SUPER_ADMIN',
  'DG',
  'DGA',
  'DIS',
  'DOUANE',
  'CHEF_LIVREUR',
  'CHEF_BUREAU_PARC',
  'LIVREUR',
  'SDT',
  'OPERATOR',
  'DRIVER',
  'CKT',
  'CHAUFFEUR',
];

@Injectable({ providedIn: 'root' })
export class KeycloakAuthService {
  private synced = false;

  constructor(
    private http: HttpClient,
    private keycloak: KeycloakService,
    private tokenStorage: TokenStorageService
  ) {}

  /** SYREV ne gère pas le login — redirection vers le portail DGD. */
  redirectToPortal(): void {
    logKeycloakConfig();
    redirectToPortal();
  }

  async logout(): Promise<void> {
    this.synced = false;
    sessionStorage.removeItem('syrev_from_portal');
    await this.keycloak.logout(getKeycloakPostLogoutRedirectUri());
  }

  isLoggedIn(): boolean {
    return this.keycloak.isLoggedIn();
  }

  getRoles(): string[] {
    return this.keycloak.getUserRoles(true);
  }

  hasRole(role: string): boolean {
    return this.keycloak.isUserInRole(role);
  }

  async getToken(): Promise<string> {
    await this.keycloak.updateToken(30);
    return this.keycloak.getToken();
  }

  getMe(): Observable<UtilisateurDto> {
    return this.http.get<UtilisateurDto>(`${environment.apiUrl}/api/auth/me`);
  }

  getCurrentUser(): Observable<UtilisateurDto> {
    return this.http.get<UtilisateurDto>(`${environment.apiUrl}/api/utilisateurs/current`);
  }

  syncUserProfile(): Observable<UtilisateurDto> {
    return from(this.getToken()).pipe(
      switchMap((token) => {
        if (token) {
          sessionStorage.setItem('token', token);
        }
        return this.getMe().pipe(
          catchError((err) => {
            if (err?.status === 404) {
              return this.getCurrentUser();
            }
            return throwError(() => err);
          }),
          catchError((err) => {
            if (err?.status === 404 || err?.status === 0 || (err?.status ?? 0) >= 502) {
              return of(this.buildUserFromKeycloakToken());
            }
            return throwError(() => err);
          })
        );
      }),
      tap((user) => this.persistUserSession(user)),
      tap(() => {
        this.synced = true;
      })
    );
  }

  ensureUserSynced(): Observable<boolean> {
    if (!this.isLoggedIn()) {
      return of(false);
    }

    if (this.synced && sessionStorage.getItem('currentUser')) {
      return of(true);
    }

    return this.syncUserProfile().pipe(map(() => true));
  }

  resolvePrimaryRole(user?: UtilisateurDto): string {
    if (user?.roles?.length) {
      const fromApi = user.roles.map((r) => this.tokenStorage.normalizeRole(r));
      for (const role of ROLE_PRIORITY) {
        if (fromApi.includes(role)) {
          return role;
        }
      }
      return fromApi[0];
    }

    const keycloakRoles = this.getRoles();
    for (const role of ROLE_PRIORITY) {
      if (keycloakRoles.includes(role)) {
        return role;
      }
    }
    return keycloakRoles[0] || '';
  }

  private buildUserFromKeycloakToken(): UtilisateurDto {
    const parsed = this.keycloak.getKeycloakInstance().tokenParsed as Record<string, unknown> | undefined;
    const roles = this.getRoles();
    return {
      uuid: String(parsed?.['sub'] ?? ''),
      email: String(parsed?.['email'] ?? ''),
      nom: String(parsed?.['family_name'] ?? ''),
      prenom: String(parsed?.['given_name'] ?? ''),
      username: String(parsed?.['preferred_username'] ?? parsed?.['email'] ?? ''),
      roles,
      codeDeclarant: String(parsed?.['code_declarant'] ?? ''),
      enabled: true,
    };
  }

  private persistUserSession(user: UtilisateurDto): void {
    this.tokenStorage.saveUser(user);
    const role = this.resolvePrimaryRole(user);
    if (role) {
      this.tokenStorage.saveRole(role);
    }
  }
}
