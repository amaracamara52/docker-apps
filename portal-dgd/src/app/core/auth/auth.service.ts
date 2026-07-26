import { Injectable, inject, signal } from '@angular/core';
import Keycloak from 'keycloak-js';
import { environment } from '../../../environments/environment';
import { PORTAL_APPLICATIONS } from '../config/applications.config';
import {
  PortalApplication,
  ROLE_LABELS,
  SYSTEM_ROLES,
} from '../models/application.model';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly keycloak = inject(Keycloak);

  /** Incrémenté à chaque login / refresh token — réactivité UI (rôles, apps). */
  readonly authVersion = signal(0);

  constructor() {
    this.bindKeycloakEvents();
  }

  private bindKeycloakEvents(): void {
    const bump = () => this.authVersion.update((n) => n + 1);
    this.keycloak.onAuthSuccess = () => {
      this.logTokenRoles('onAuthSuccess');
      bump();
    };
    this.keycloak.onAuthRefreshSuccess = () => {
      this.logTokenRoles('onAuthRefreshSuccess');
      bump();
    };
    this.keycloak.onAuthLogout = () => bump();
    this.keycloak.onAuthError = () => bump();
  }

  /** À appeler après init Keycloak si les rôles sont absents du JWT. */
  async ensureRolesLoaded(): Promise<void> {
    if (!this.keycloak.authenticated) {
      return;
    }

    if (this.getRawRealmRoles().length > 0) {
      this.authVersion.update((n) => n + 1);
      return;
    }

    try {
      await this.keycloak.updateToken(5);
    } catch {
      /* token encore valide */
    }

    if (this.getRawRealmRoles().length === 0 && !environment.production) {
      console.warn(
        '[Portail DGD] Aucun rôle realm dans le token JWT.',
        'Vérifiez dans Keycloak : client dgd-portal → scope "roles" actif,',
        '"Always use lightweight access token" = OFF, rôles assignés à l’utilisateur.',
        this.getTokenDebugInfo()
      );
    }

    this.authVersion.update((n) => n + 1);
  }

  isAuthenticated(): boolean {
    this.authVersion();
    return !!this.keycloak.authenticated;
  }

  getUsername(): string {
    this.authVersion();
    return (
      (this.keycloak.tokenParsed?.['preferred_username'] as string) ?? 'Utilisateur'
    );
  }

  getFullName(): string {
    this.authVersion();
    const t = this.keycloak.tokenParsed;
    if (!t) return this.getUsername();
    const first = (t['given_name'] as string) ?? '';
    const last = (t['family_name'] as string) ?? '';
    return `${first} ${last}`.trim() || this.getUsername();
  }

  getEmail(): string {
    this.authVersion();
    return (this.keycloak.tokenParsed?.['email'] as string) ?? '';
  }

  getRealmRoles(): string[] {
    this.authVersion();
    return this.getRawRealmRoles().filter((r) => !SYSTEM_ROLES.has(r));
  }

  getRawRealmRoles(): string[] {
    const fromRealmAccess =
      (this.keycloak.tokenParsed?.['realm_access'] as { roles?: string[] })
        ?.roles ?? [];

    if (fromRealmAccess.length > 0) {
      return fromRealmAccess;
    }

    // Fallback : claim plat "roles" (certains mappers Keycloak)
    const flatRoles = this.keycloak.tokenParsed?.['roles'];
    if (Array.isArray(flatRoles)) {
      return flatRoles.filter((r): r is string => typeof r === 'string');
    }

    return [];
  }

  getRoleLabels(): string[] {
    this.authVersion();
    return this.getRealmRoles().map((r) => ROLE_LABELS[r] ?? r);
  }

  hasRole(role: string): boolean {
    this.authVersion();
    return this.getRawRealmRoles().includes(role) || this.keycloak.hasRealmRole(role);
  }

  hasAnyRole(...roles: string[]): boolean {
    return roles.some((r) => this.hasRole(r));
  }

  canAccessApplication(app: PortalApplication): boolean {
    if (this.hasAnyRole('SUPER_ADMIN')) return true;
    return app.roles.some((r) => this.hasRole(r));
  }

  getAccessibleApplications(): PortalApplication[] {
    this.authVersion();
    return PORTAL_APPLICATIONS.filter((a) => this.canAccessApplication(a));
  }

  getLockedApplications(): PortalApplication[] {
    this.authVersion();
    return PORTAL_APPLICATIONS.filter((a) => !this.canAccessApplication(a));
  }

  login(): Promise<void> {
    const redirectUri =
      typeof window !== 'undefined'
        ? `${window.location.origin}/`
        : environment.portalUrl;
    return this.keycloak.login({ redirectUri });
  }

  logout(): Promise<void> {
    const redirectUri =
      typeof window !== 'undefined'
        ? `${window.location.origin}/`
        : environment.portalUrl;
    return this.keycloak.logout({ redirectUri });
  }

  launchApplication(app: PortalApplication): void {
    if (!this.canAccessApplication(app)) return;

    const origin =
      typeof window !== 'undefined'
        ? window.location.origin
        : environment.portalUrl.replace(/\/$/, '');

    const paths: Record<string, string> = {
      syrev: '/syrev/',
      syspay: '/syspay/',
    };

    let target: URL;
    if (app.id === 'keycloak-admin') {
      target = new URL('/admin/douanes/console', origin);
    } else if (paths[app.id]) {
      target = new URL(paths[app.id], origin);
    } else {
      target = new URL(app.url);
      target.protocol = new URL(origin).protocol;
      target.host = new URL(origin).host;
    }

    if (app.portalOnly) {
      target.searchParams.set('from', 'portal');
      target.searchParams.set('app', app.id);
    }

    window.open(target.toString(), '_blank', 'noopener,noreferrer');
  }

  getToken(): string | undefined {
    return this.keycloak.token;
  }

  getTokenDebugInfo(): Record<string, unknown> {
    const parsed = this.keycloak.tokenParsed ?? {};
    return {
      sub: parsed['sub'],
      azp: parsed['azp'],
      scope: parsed['scope'],
      realm_access: parsed['realm_access'],
      roles: parsed['roles'],
      rawRealmRoles: this.getRawRealmRoles(),
    };
  }

  private logTokenRoles(event: string): void {
    if (environment.production) {
      return;
    }
    console.info(`[Portail DGD] ${event}`, this.getTokenDebugInfo());
  }
}
