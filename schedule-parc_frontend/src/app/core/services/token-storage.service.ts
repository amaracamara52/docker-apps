import { Injectable } from '@angular/core';

const TOKEN_KEY = 'auth-token';
const USER_KEY = 'currentUser';
const USER_ROLE = 'role';

@Injectable({
  providedIn: 'root'
})
export class TokenStorageService {
  constructor() { }

  signOut(): void {
    window.sessionStorage.clear();
  }

  public saveToken(token: string): void {
    window.sessionStorage.removeItem(TOKEN_KEY);
    window.sessionStorage.setItem(TOKEN_KEY, token);
  }

  public getToken(): string | null {
    return sessionStorage.getItem('token');
  }

  public saveUser(user: any): void {
    window.sessionStorage.removeItem(USER_KEY);
    window.sessionStorage.setItem(USER_KEY, JSON.stringify(user));
  }


  public saveRole(role: any): void {
    window.sessionStorage.removeItem(USER_ROLE);
    window.sessionStorage.setItem(USER_ROLE, JSON.stringify(this.normalizeRoleValue(role)));
  }

  normalizeRole(role: any): string {
    const value = typeof role === 'string' ? role.replace(/"/g, '') : String(role ?? '');
    return value === 'DECLARANT' ? 'LIVREUR' : value;
  }

  private normalizeRoleValue(role: any): string {
    return this.normalizeRole(role);
  }

  public getUser(): any {
    const user = window.sessionStorage.getItem(USER_KEY);    
    if (user) {
      return JSON.parse(user);
    }

    return {};
  }

  /** Nom affiché dans la topbar (prénom nom, sinon username/email). */
  public getUserDisplayName(): string {
    const user = this.getUser();
    if (!user || typeof user !== 'object' || Object.keys(user).length === 0) {
      return '';
    }

    const prenom = String(user.prenom ?? '').trim();
    const nom = String(user.nom ?? '').trim();
    const fullName = `${prenom} ${nom}`.trim();
    if (fullName) {
      return fullName;
    }

    return String(user.username ?? user.email ?? user.preferred_username ?? '').trim();
  }

  public getRole(): string {
    const user = window.sessionStorage.getItem(USER_ROLE);
    if (user) {
      return this.normalizeRoleValue(JSON.parse(user));
    }

    return '';
  }
}
