# Intégration Keycloak — Angular

Guide pour connecter le frontend Angular au backend **schedule-parc** via Keycloak.

## Architecture

```
Angular (4200)  ──login──►  Keycloak (8284)
       │
       └── API + Bearer token ──►  Spring Boot (8091)
                                      │
                                      ├── 1ère connexion : création / activation du compte
                                      └── LIVREUR : lecture code_declarant depuis le token
```

| Composant              | Valeur                              |
|------------------------|-------------------------------------|
| Keycloak               | `http://localhost:8284`             |
| Realm                  | `douanes`                           |
| Client Angular (SPA)   | `syrev-app`                         |
| Client API (backend)   | `syrev-backend`                     |
| API Backend            | `http://localhost:8091`             |
| Claim LIVREUR          | `code_declarant`                    |

---

## 1. Configuration Keycloak (Admin Console)

Accéder à : `http://localhost:8284/admin`

### 1.1 Client Angular (public SPA)

**Clients → Create client**

| Paramètre                        | Valeur                        |
|----------------------------------|-------------------------------|
| Client ID                        | `syrev-app`                   |
| Client type                      | OpenID Connect                |
| Client authentication            | **OFF** (public)              |
| Standard flow                    | **ON**                        |
| Direct access grants             | OFF (recommandé)              |
| Valid redirect URIs              | `http://localhost:4200/*`     |
| Valid post logout redirect URIs  | `http://localhost:4200/*`     |
| Web origins                      | `http://localhost:4200`       |

> En production, remplacer `localhost:4200` par l'URL réelle du frontend.

### 1.2 Rôles realm

**Realm roles → Create** : créer les rôles alignés sur le backend :

- `LIVREUR`
- `ADMIN`
- `DOUANE`
- `DRIVER`
- `OPERATOR`
- `DG`
- `DGA`
- `CHEF_BUREAU_PARC`
- `DIS`
- `CHEF_LIVREUR`

Assigner les rôles aux utilisateurs via **Users → [user] → Role mapping**.

### 1.3 Attribut `code_declarant` (obligatoire pour LIVREUR)

1. **Users → [user] → Attributes**
   - Key : `code_declarant`
   - Value : ex. `DEC001`

2. **Client scopes → profile → Mappers → Add mapper → User Attribute**

   | Champ                  | Valeur             |
   |------------------------|--------------------|
   | Name                   | `code_declarant`   |
   | User Attribute         | `code_declarant`   |
   | Token Claim Name       | `code_declarant`   |
   | Claim JSON Type        | String             |
   | Add to access token    | **ON**             |
   | Add to ID token        | ON (optionnel)     |

> Sans `code_declarant` dans le token, le backend renvoie **403** pour un utilisateur **LIVREUR**.

---

## 2. Installation npm

```bash
npm install keycloak-angular keycloak-js
```

Versions indicatives selon Angular :

| Angular | keycloak-angular |
|---------|------------------|
| 17+     | 15.x             |
| 16      | 14.x             |
| 15      | 13.x             |

---

## 3. Environnement Angular

### `src/environments/environment.ts`

```typescript
export const environment = {
  production: false,
  apiUrl: 'http://localhost:8091',
  keycloak: {
    url: 'http://localhost:8284',
    realm: 'douanes',
    clientId: 'syrev-app',
  },
};
```

### `src/environments/environment.prod.ts`

```typescript
export const environment = {
  production: true,
  apiUrl: 'https://api.votre-domaine.com',
  keycloak: {
    url: 'https://auth.votre-domaine.com',
    realm: 'douanes',
    clientId: 'syrev-app',
  },
};
```

---

## 4. Fichier silent-check-sso

Créer `src/assets/silent-check-sso.html` :

```html
<!DOCTYPE html>
<html>
<body>
  <script>
    parent.postMessage(location.href, location.origin);
  </script>
</body>
</html>
```

---

## 5. Initialisation Keycloak

### Angular 17+ (standalone) — `src/app/app.config.ts`

```typescript
import { ApplicationConfig, APP_INITIALIZER, importProvidersFrom } from '@angular/core';
import { provideRouter } from '@angular/router';
import { provideHttpClient, withInterceptorsFromDi, HTTP_INTERCEPTORS } from '@angular/common/http';
import { KeycloakService, KeycloakAngularModule } from 'keycloak-angular';
import { routes } from './app.routes';
import { AuthInterceptor } from './core/interceptors/auth.interceptor';
import { environment } from '../environments/environment';

function initializeKeycloak(keycloak: KeycloakService) {
  return () =>
    keycloak.init({
      config: {
        url: environment.keycloak.url,
        realm: environment.keycloak.realm,
        clientId: environment.keycloak.clientId,
      },
      initOptions: {
        onLoad: 'check-sso', // ou 'login-required'
        silentCheckSsoRedirectUri: window.location.origin + '/assets/silent-check-sso.html',
        pkceMethod: 'S256',
        checkLoginIframe: false,
      },
      bearerExcludedUrls: ['/assets'],
    });
}

export const appConfig: ApplicationConfig = {
  providers: [
    provideRouter(routes),
    provideHttpClient(withInterceptorsFromDi()),
    importProvidersFrom(KeycloakAngularModule),
    {
      provide: APP_INITIALIZER,
      useFactory: initializeKeycloak,
      multi: true,
      deps: [KeycloakService],
    },
    {
      provide: HTTP_INTERCEPTORS,
      useClass: AuthInterceptor,
      multi: true,
    },
  ],
};
```

### Angular NgModule — `src/app/app.module.ts`

```typescript
import { NgModule, APP_INITIALIZER } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { HttpClientModule, HTTP_INTERCEPTORS } from '@angular/common/http';
import { KeycloakAngularModule, KeycloakService } from 'keycloak-angular';
import { AppComponent } from './app.component';
import { AuthInterceptor } from './core/interceptors/auth.interceptor';
import { environment } from '../environments/environment';

function initializeKeycloak(keycloak: KeycloakService) {
  return () =>
    keycloak.init({
      config: {
        url: environment.keycloak.url,
        realm: environment.keycloak.realm,
        clientId: environment.keycloak.clientId,
      },
      initOptions: {
        onLoad: 'check-sso',
        silentCheckSsoRedirectUri: window.location.origin + '/assets/silent-check-sso.html',
        pkceMethod: 'S256',
        checkLoginIframe: false,
      },
      bearerExcludedUrls: ['/assets'],
    });
}

@NgModule({
  declarations: [AppComponent],
  imports: [BrowserModule, HttpClientModule, KeycloakAngularModule],
  providers: [
    {
      provide: APP_INITIALIZER,
      useFactory: initializeKeycloak,
      multi: true,
      deps: [KeycloakService],
    },
    {
      provide: HTTP_INTERCEPTORS,
      useClass: AuthInterceptor,
      multi: true,
    },
  ],
  bootstrap: [AppComponent],
})
export class AppModule {}
```

---

## 6. Intercepteur HTTP

`src/app/core/interceptors/auth.interceptor.ts`

```typescript
import { Injectable } from '@angular/core';
import {
  HttpEvent,
  HttpHandler,
  HttpInterceptor,
  HttpRequest,
} from '@angular/common/http';
import { Observable, from } from 'rxjs';
import { switchMap } from 'rxjs/operators';
import { KeycloakService } from 'keycloak-angular';
import { environment } from '../../../environments/environment';

@Injectable()
export class AuthInterceptor implements HttpInterceptor {
  constructor(private keycloak: KeycloakService) {}

  intercept(req: HttpRequest<unknown>, next: HttpHandler): Observable<HttpEvent<unknown>> {
    if (!req.url.startsWith(environment.apiUrl)) {
      return next.handle(req);
    }

    return from(this.keycloak.getToken()).pipe(
      switchMap((token) => {
        if (!token) {
          return next.handle(req);
        }
        return next.handle(
          req.clone({
            setHeaders: { Authorization: `Bearer ${token}` },
          })
        );
      })
    );
  }
}
```

---

## 7. Service d'authentification

`src/app/core/services/auth.service.ts`

```typescript
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { KeycloakService } from 'keycloak-angular';
import { environment } from '../../../environments/environment';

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

@Injectable({ providedIn: 'root' })
export class AuthService {
  constructor(
    private http: HttpClient,
    private keycloak: KeycloakService
  ) {}

  login(): void {
    this.keycloak.login({ redirectUri: window.location.origin });
  }

  logout(): void {
    this.keycloak.logout(window.location.origin);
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

  /** Profil local après synchronisation Keycloak (1ère connexion incluse) */
  getMe() {
    return this.http.get<UtilisateurDto>(`${environment.apiUrl}/api/auth/me`);
  }

  getCurrentUser() {
    return this.http.get<UtilisateurDto>(`${environment.apiUrl}/api/utilisateurs/current`);
  }

  async getToken(): Promise<string> {
    await this.keycloak.updateToken(30);
    return this.keycloak.getToken();
  }
}
```

---

## 8. Guards

### Auth guard — `src/app/core/guards/auth.guard.ts`

```typescript
import { inject } from '@angular/core';
import { CanActivateFn } from '@angular/router';
import { AuthService } from '../services/auth.service';

export const authGuard: CanActivateFn = () => {
  const auth = inject(AuthService);

  if (auth.isLoggedIn()) {
    return true;
  }

  auth.login();
  return false;
};
```

### Guard rôle LIVREUR — `src/app/core/guards/livreur.guard.ts`

```typescript
import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { AuthService } from '../services/auth.service';

export const livreurGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  const router = inject(Router);

  if (auth.hasRole('LIVREUR')) {
    return true;
  }

  router.navigate(['/unauthorized']);
  return false;
};
```

### Exemple de routes — `src/app/app.routes.ts`

```typescript
import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';
import { livreurGuard } from './core/guards/livreur.guard';

export const routes: Routes = [
  {
    path: 'login',
    loadComponent: () => import('./pages/login/login.component').then(m => m.LoginComponent),
  },
  {
    path: 'dashboard',
    canActivate: [authGuard],
    loadComponent: () => import('./pages/dashboard/dashboard.component').then(m => m.DashboardComponent),
  },
  {
    path: 'livreur',
    canActivate: [authGuard, livreurGuard],
    loadComponent: () => import('./pages/livreur/livreur.component').then(m => m.LivreurComponent),
  },
  {
    path: 'unauthorized',
    loadComponent: () => import('./pages/unauthorized/unauthorized.component').then(m => m.UnauthorizedComponent),
  },
  { path: '', redirectTo: 'dashboard', pathMatch: 'full' },
];
```

---

## 9. Composant Login

`src/app/pages/login/login.component.ts`

```typescript
import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  template: `
    <div class="login-container">
      <h1>Schedule Parc</h1>
      <button type="button" (click)="login()">Se connecter avec Keycloak</button>
    </div>
  `,
})
export class LoginComponent implements OnInit {
  constructor(private auth: AuthService, private router: Router) {}

  ngOnInit(): void {
    if (this.auth.isLoggedIn()) {
      this.syncAndRedirect();
    }
  }

  login(): void {
    this.auth.login();
  }

  private syncAndRedirect(): void {
    this.auth.getMe().subscribe({
      next: (user) => {
        sessionStorage.setItem('currentUser', JSON.stringify(user));
        this.router.navigate(['/dashboard']);
      },
      error: (err) => {
        console.error('Erreur provisionnement backend', err);
        if (err.status === 403) {
          alert('Compte LIVREUR : le code_declarant est requis dans Keycloak.');
        }
      },
    });
  }
}
```

---

## 10. Flux première connexion

Côté Angular, **aucune logique spéciale** n'est requise :

1. L'utilisateur se connecte via Keycloak.
2. L'intercepteur ajoute le token sur chaque requête API.
3. Le backend, à la première requête authentifiée :
   - crée l'utilisateur local s'il n'existe pas ;
   - active le compte (`enabled = true`) ;
   - pour le rôle **LIVREUR** : lit `code_declarant` du token, vérifie Sydonia, associe le déclarant.

**Recommandation** : après login, appeler `GET /api/auth/me` pour déclencher la synchronisation :

```typescript
this.auth.getMe().subscribe(user => {
  sessionStorage.setItem('currentUser', JSON.stringify(user));
});
```

---

## 11. Endpoints backend utiles

| Méthode | URL                              | Description                          |
|---------|----------------------------------|--------------------------------------|
| GET     | `/api/auth/me`                   | Profil utilisateur (post-sync)       |
| GET     | `/api/utilisateurs/current`      | Utilisateur courant                  |

Header requis :

```
Authorization: Bearer {access_token_keycloak}
```

---

## 12. Migration depuis l'ancien JWT

| Avant (JWT local)                          | Après (Keycloak)                    |
|--------------------------------------------|-------------------------------------|
| `POST /authenticate`                       | `keycloak.login()`                  |
| Stockage manuel du token                   | Géré par `keycloak-angular`         |
| Rôle `DECLARANT`                           | Rôle **`LIVREUR`**                  |
| Intercepteur avec token local              | Intercepteur avec token Keycloak    |

**À supprimer côté Angular :**

- Service appelant `POST /authenticate`
- Stockage `localStorage` du JWT local
- Références au rôle `DECLARANT`

---

## 13. Rafraîchissement du token

`keycloak-angular` gère le refresh automatiquement. Pour forcer un token valide :

```typescript
await this.keycloak.updateToken(30); // refresh si expiration < 30s
const token = await this.keycloak.getToken();
```

---

## 14. Dépannage

| Problème              | Cause probable                     | Solution                                              |
|-----------------------|------------------------------------|-------------------------------------------------------|
| 401 Unauthorized      | Token absent ou invalide           | Vérifier intercepteur et login Keycloak               |
| 403 Forbidden         | LIVREUR sans `code_declarant`      | Configurer attribut + mapper dans Keycloak            |
| Erreur CORS           | Origine non autorisée              | Web origins = `http://localhost:4200` dans Keycloak   |
| Boucle de redirection | Redirect URI incorrect             | `http://localhost:4200/*` dans Keycloak               |
| Invalid issuer        | Realm / URL incorrects             | Vérifier le realm `douanes` et le port `8284`         |
| User non trouvé       | Sync pas encore exécutée           | Appeler `/api/auth/me` après login                    |

---

## 15. Checklist de test

- [ ] Login Keycloak depuis Angular
- [ ] Token présent dans les headers réseau (`Authorization: Bearer ...`)
- [ ] `GET /api/auth/me` retourne le profil
- [ ] 1ère connexion : utilisateur créé avec `enabled: true`
- [ ] LIVREUR avec `code_declarant` : champ `codeDeclarant` renseigné
- [ ] Routes protégées par `authGuard`
- [ ] Routes LIVREUR protégées par `livreurGuard`
- [ ] Logout fonctionne et redirige vers l'accueil

---

## 16. Configuration backend (référence)

Fichier `application.properties` du backend :

```properties
keycloak.server-url=http://localhost:8284
keycloak.realm=douanes
keycloak.client-id=syrev-backend
keycloak.code-declarant-claim=code_declarant
spring.security.oauth2.resourceserver.jwt.issuer-uri=${keycloak.server-url}/realms/${keycloak.realm}
```

Le client **`syrev-app`** (Angular) et **`syrev-backend`** (API) sont deux clients Keycloak distincts dans le realm **`douanes`** :
- **frontend** : login utilisateur (Authorization Code + PKCE)
- **backend** : validation du token (Resource Server)
