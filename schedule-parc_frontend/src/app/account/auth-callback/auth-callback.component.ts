import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { TokenStorageService } from 'src/app/core/services/token-storage.service';
import { KeycloakAuthService } from 'src/app/core/services/keycloak-auth.service';
import { redirectToPortal } from 'src/app/core/config/keycloak.config';

@Component({
  selector: 'app-auth-callback',
  template: `
    <div class="auth-callback">
      <div class="spinner-border text-primary" role="status"></div>
      <p>Connexion en cours...</p>
    </div>
  `,
  styles: [`
    .auth-callback {
      min-height: 100vh;
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      gap: 1rem;
      font-family: var(--douane-font, 'Montserrat', sans-serif);
      color: var(--douane-text-muted, #878a99);
    }
  `],
})
export class AuthCallbackComponent implements OnInit {
  constructor(
    private router: Router,
    private tokenStorageService: TokenStorageService,
    private keycloakAuth: KeycloakAuthService
  ) {}

  ngOnInit(): void {
    this.waitForKeycloakSession();
  }

  private waitForKeycloakSession(attempt = 0): void {
    if (this.keycloakAuth.isLoggedIn()) {
      this.syncAndRedirect();
      return;
    }

    if (attempt < 20) {
      setTimeout(() => this.waitForKeycloakSession(attempt + 1), 150);
      return;
    }

    redirectToPortal();
  }

  private syncAndRedirect(): void {
    this.keycloakAuth.syncUserProfile().subscribe({
      next: () => {
        sessionStorage.setItem('toast', 'true');
        this.navigateByRole();
      },
      error: (err) => {
        console.error('Erreur sync après SSO Keycloak', err);
        redirectToPortal();
      },
    });
  }

  private navigateByRole(): void {
    const role = this.tokenStorageService.getRole();

    switch (role) {
      case 'LIVREUR':
      case 'DG':
      case 'CHEF_LIVREUR':
      case 'CHEF_BUREAU_PARC':
      case 'DGA':
      case 'DIS':
      case 'SDT':
        this.router.navigate(['/dashboard-dg']);
        break;
      case 'DOUANE':
        this.router.navigate(['/douane/scanner']);
        break;
      case 'ADMIN':
      case 'SUPER_ADMIN':
        this.router.navigate(['/douane/utilisateur']);
        break;
      default:
        this.router.navigate(['/']);
        break;
    }
  }
}
