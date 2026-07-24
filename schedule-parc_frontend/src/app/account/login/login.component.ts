import { Component, OnInit } from '@angular/core';
import { KeycloakAuthService } from 'src/app/core/services/keycloak-auth.service';
import { getPortalRedirectUrl } from 'src/app/core/config/keycloak.config';

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.scss']
})
export class LoginComponent implements OnInit {
  portalUrl = getPortalRedirectUrl();
  year: number = new Date().getFullYear();

  constructor(private keycloakAuth: KeycloakAuthService) {}

  ngOnInit(): void {
    if (this.keycloakAuth.isLoggedIn()) {
      return;
    }
    this.goToPortal();
  }

  goToPortal(): void {
    this.keycloakAuth.redirectToPortal();
  }
}
