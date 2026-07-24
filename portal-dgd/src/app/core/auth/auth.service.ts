import { Injectable, inject } from '@angular/core';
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

  isAuthenticated(): boolean {
    return !!this.keycloak.authenticated;
  }

  getUsername(): string {
    return (
      (this.keycloak.tokenParsed?.['preferred_username'] as string) ?? 'Utilisateur'
    );
  }

  getFullName(): string {
    const t = this.keycloak.tokenParsed;
    if (!t) return this.getUsername();
    const first = (t['given_name'] as string) ?? '';
    const last = (t['family_name'] as string) ?? '';
    return `${first} ${last}`.trim() || this.getUsername();
  }

  getEmail(): string {
    return (this.keycloak.tokenParsed?.['email'] as string) ?? '';
  }

  getRealmRoles(): string[] {
    return this.getRawRealmRoles().filter((r) => !SYSTEM_ROLES.has(r));
  }

  getRawRealmRoles(): string[] {
    return (
      (this.keycloak.tokenParsed?.['realm_access'] as { roles?: string[] })
        ?.roles ?? []
    );
  }

  getRoleLabels(): string[] {
    return this.getRealmRoles().map((r) => ROLE_LABELS[r] ?? r);
  }

  hasRole(role: string): boolean {
    return this.keycloak.hasRealmRole(role);
  }

  hasAnyRole(...roles: string[]): boolean {
    return roles.some((r) => this.keycloak.hasRealmRole(r));
  }

  canAccessApplication(app: PortalApplication): boolean {
    if (this.hasAnyRole('SUPER_ADMIN')) return true;
    return app.roles.some((r) => this.hasRole(r));
  }

  getAccessibleApplications(): PortalApplication[] {
    return PORTAL_APPLICATIONS.filter((a) => this.canAccessApplication(a));
  }

  getLockedApplications(): PortalApplication[] {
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

  /** Ouvre une application métier — URL basée sur l'origine courante (host + port gateway). */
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
}
