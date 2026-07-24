# Intégration Keycloak — SysPay (realm `douanes`)

Guide d'intégration OAuth2/OIDC pour l'application **SysPay** — système de paiement de la Direction Générale des Douanes (Guinée).

> **Identité unique :** SysPay partage le realm **`douanes`** avec SYREV. Un même utilisateur se connecte une fois et accède aux applications selon ses rôles.

> Voir aussi : [Intégration SYREV](./INTEGRATION_KEYCLOAK.md) · [Configuration par métier](./CONFIGURATION_METIERS.md) · [Guide admin Keycloak](./GUIDE_ADMIN_KEYCLOAK.md)

---

## Sommaire

1. [Vue d'ensemble](#1-vue-densemble)
2. [Démarrage et import du realm](#2-démarrage-et-import-du-realm)
3. [Paramètres de connexion](#3-paramètres-de-connexion)
4. [Clients OAuth2](#4-clients-oauth2)
5. [Rôles et comptes de test](#5-rôles-et-comptes-de-test)
6. [Structure du JWT](#6-structure-du-jwt)
7. [Intégration Frontend Angular](#7-intégration-frontend-angular)
8. [Intégration Backend API](#8-intégration-backend-api)
9. [Matrice des droits par rôle](#9-matrice-des-droits-par-rôle)
10. [Tests manuels (curl / Postman)](#10-tests-manuels-curl--postman)
11. [Bonnes pratiques et dépannage](#11-bonnes-pratiques-et-dépannage)

---

## 1. Vue d'ensemble

```
┌─────────────────────┐   Authorization Code + PKCE   ┌──────────────────────┐
│  SysPay Angular SPA │ ────────────────────────────► │      Keycloak        │
│  syspay-frontend    │ ◄──────────────────────────── │   realm: douanes      │
│  localhost:4201     │     access_token / id_token   │   localhost:8284     │
└──────────┬──────────┘                                 └──────────┬───────────┘
           │ Authorization: Bearer <JWT>                            │ JWKS
           ▼                                                        │
┌─────────────────────┐   validation JWT (issuer + signature)       │
│  SysPay Backend API │ ◄───────────────────────────────────────────┘
│  syspay-backend     │
└─────────────────────┘
```

| Composant | Client Keycloak | Type | Port dev |
|-----------|-----------------|------|----------|
| Frontend Angular | `syspay-frontend` | Public (SPA) | `4201` |
| Backend API | `syspay-backend` | Bearer-only | ex. `8082` |

Fichier d'import partagé : [`realm-config/realm-douanes.json`](../realm-config/realm-douanes.json)

---

## 2. Démarrage et import du realm

SysPay partage la même instance Docker que SYREV :

```bash
cd docker-keycloak

# Première installation ou réimport (efface toutes les données Keycloak)
docker compose down -v
docker compose up -d

# Démarrage normal
docker compose up -d
```

Le realm **`douanes`** (SYREV + SysPay) est importé depuis `realm-config/realm-douanes.json` (option `--import-realm`).

> L'import ne s'exécute qu'au **premier démarrage** (base PostgreSQL vide). Pour forcer une réimportation : `docker compose down -v`.

### Vérifier que SysPay est prêt

```bash
curl http://localhost:8284/health/ready

curl http://localhost:8284/realms/douanes/.well-known/openid-configuration | jq .
```

Réponse attendue : JSON avec `"issuer": "http://localhost:8284/realms/douanes"`.

---

## 3. Paramètres de connexion

### URLs Keycloak — realm `douanes`

| Paramètre | Valeur |
|-----------|--------|
| Base URL | `http://localhost:8284` |
| Realm | `douanes` |
| Issuer | `http://localhost:8284/realms/douanes` |
| OpenID Configuration | `http://localhost:8284/realms/douanes/.well-known/openid-configuration` |
| JWKS | `http://localhost:8284/realms/douanes/protocol/openid-connect/certs` |
| Authorization | `http://localhost:8284/realms/douanes/protocol/openid-connect/auth` |
| Token | `http://localhost:8284/realms/douanes/protocol/openid-connect/token` |
| UserInfo | `http://localhost:8284/realms/douanes/protocol/openid-connect/userinfo` |
| Logout | `http://localhost:8284/realms/douanes/protocol/openid-connect/logout` |
| Account console | `http://localhost:8284/realms/douanes/account` |

### Console d'administration

| Paramètre | Valeur |
|-----------|--------|
| URL | http://localhost:8284/admin |
| Identifiants admin Keycloak | `admin` / `admin` (realm `master`) |
| Realm applicatif | **`douanes`** ← sélectionner en haut à gauche |

### Durées de session

| Paramètre | Durée |
|-----------|-------|
| Access token | 3600 s (1 h) |
| SSO idle timeout | 1800 s (30 min) |
| SSO max lifespan | 36000 s (10 h) |

---

## 4. Clients OAuth2

### Client `syspay-frontend` (Angular SPA)

| Paramètre | Valeur |
|-----------|--------|
| Client ID | `syspay-frontend` |
| Type | Public (pas de secret) |
| Flux | Authorization Code + **PKCE S256** |
| Redirect URIs | `http://localhost:4201/*`, `http://localhost:4201` |
| Web Origins | `http://localhost:4201` |
| Direct Access Grants | Activé (tests dev uniquement) |
| Post-logout redirect | `http://localhost:4201/*` |

### Client `syspay-backend` (Resource Server)

| Paramètre | Valeur |
|-----------|--------|
| Client ID | `syspay-backend` |
| Type | Confidential, Bearer-only |
| Usage | Validation JWT — pas de login utilisateur |
| Service accounts | Activé (appels machine-to-machine si besoin) |

Le backend **ne redirige jamais** vers Keycloak. Il reçoit le JWT via :

```
Authorization: Bearer eyJhbGciOiJSUzI1NiIsInR5cCI6...
```

---

## 5. Rôles et comptes de test

### Rôles realm SysPay

| Rôle | Description | Usage typique |
|------|-------------|---------------|
| `SUPER_ADMIN` | Super administrateur | Configuration globale |
| `ADMIN` | Administrateur | Gestion utilisateurs, paramètres |
| `DG` | Directeur général | Validation niveau DG |
| `DGA` | Directeur général adjoint | Validation niveau DGA |
| `DIS` | Direction informatique | Support technique, stats |
| `DOUANE` | Agent douane | SYREV + SysPay |
| `CHECK_DOUANE` | Contrôle douane | Contrôle et vérification |
| `SUIVI_DOUANE` | Suivi douane | Suivi des dossiers douane |
| `GUCEG` | Agent GUCEG | Opérations GUCEG |
| `SUIVI_GUCEG` | Suivi GUCEG | Suivi des dossiers GUCEG |
| `DECLARANT` | Déclarant | Consultation de ses propres dossiers |

### Comptes de démonstration

| Username | Mot de passe | Rôles | Accès |
|----------|--------------|-------|-------|
| `admin.dgd` | `Admin@123` | `SUPER_ADMIN`, `ADMIN` | Toutes les applications |
| `douane.demo` | `Douane@123` | `DOUANE`, `SUIVI_DOUANE` | SYREV + SysPay |

> `douane.demo` a un mot de passe **temporaire** — changement requis à la première connexion.

---

## 6. Structure du JWT

Exemple de payload après connexion avec `admin.dgd` (client `syspay-frontend`) :

```json
{
  "exp": 1710000000,
  "iat": 1709996400,
  "iss": "http://localhost:8284/realms/douanes",
  "aud": "syspay-frontend",
  "sub": "uuid-utilisateur",
  "preferred_username": "admin.dgd",
  "email": "admin@dgd.gov.gn",
  "given_name": "Admin",
  "family_name": "DGD",
  "realm_access": {
    "roles": [
      "SUPER_ADMIN",
      "ADMIN",
      "offline_access",
      "uma_authorization",
      "default-roles-douanes"
    ]
  },
  "resource_access": {
    "syspay-frontend": {
      "roles": []
    }
  }
}
```

### Lecture des rôles

| Emplacement | Recommandation |
|-------------|----------------|
| `realm_access.roles` | **Utiliser en priorité** — rôles métier SysPay |
| `resource_access.syspay-frontend.roles` | Rôles client (si configurés ultérieurement) |

### Validation backend obligatoire

1. **Signature** — JWKS : `/realms/douanes/protocol/openid-connect/certs`
2. **Issuer** — exactement `http://localhost:8284/realms/douanes`
3. **Expiration** — claim `exp`
4. **Audience** — `syspay-frontend` ou `account`
5. **Rôles** — présence du rôle requis dans `realm_access.roles`

---

## 7. Intégration Frontend Angular

### Dépendances

```bash
npm install keycloak-angular keycloak-js
```

### Configuration (`environment.ts`)

```typescript
export const environment = {
  production: false,
  keycloak: {
    url: 'http://localhost:8284',
    realm: 'douanes',
    clientId: 'syspay-frontend',
  },
  apiUrl: 'http://localhost:8082/api', // adapter au port de votre backend SysPay
};
```

### Initialisation (`app.config.ts` — Angular 17+)

```typescript
import { ApplicationConfig, APP_INITIALIZER } from '@angular/core';
import { provideRouter } from '@angular/router';
import {
  provideKeycloak,
  createInterceptorConditions,
  IncludeBearerTokenCondition,
  includeBearerTokenInterceptor,
  AUTO_REFRESH_TOKEN,
} from 'keycloak-angular';
import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { environment } from './environments/environment';
import { routes } from './app.routes';

export const appConfig: ApplicationConfig = {
  providers: [
    provideRouter(routes),
    provideKeycloak({
      config: {
        url: environment.keycloak.url,
        realm: environment.keycloak.realm,
        clientId: environment.keycloak.clientId,
      },
      initOptions: {
        onLoad: 'login-required',
        silentCheckSsoRedirectUri:
          window.location.origin + '/assets/silent-check-sso.html',
        pkceMethod: 'S256',
        checkLoginIframe: false,
      },
    }),
    {
      provide: APP_INITIALIZER,
      useFactory: AUTO_REFRESH_TOKEN,
      multi: true,
    },
    provideHttpClient(
      withInterceptors([
        includeBearerTokenInterceptor({
          urlCondition: createInterceptorConditions([
            {
              urlPattern: new RegExp(
                `^${environment.apiUrl.replace(/[.*+?^${}()|[\]\\]/g, '\\$&')}`
              ),
              bearerPrefix: 'Bearer',
            } as IncludeBearerTokenCondition,
          ]),
        }),
      ])
    ),
  ],
};
```

### Fichier silent SSO (`src/assets/silent-check-sso.html`)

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

### Garde de route

```typescript
import { inject } from '@angular/core';
import { CanActivateFn } from '@angular/router';
import Keycloak from 'keycloak-js';

export const authGuard: CanActivateFn = async () => {
  const keycloak = inject(Keycloak);

  if (keycloak.authenticated) {
    return true;
  }

  await keycloak.login({ redirectUri: window.location.href });
  return false;
};
```

### Garde par rôle SysPay

```typescript
import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import Keycloak from 'keycloak-js';

export function roleGuard(...roles: string[]): CanActivateFn {
  return () => {
    const keycloak = inject(Keycloak);
    const router = inject(Router);

    const hasRole = roles.some((role) => keycloak.hasRealmRole(role));
    if (!hasRole) {
      router.navigate(['/acces-refuse']);
      return false;
    }
    return true;
  };
}

// Exemples de routes SysPay :
// { path: 'admin',       canActivate: [authGuard, roleGuard('ADMIN', 'SUPER_ADMIN')] }
// { path: 'douane',      canActivate: [authGuard, roleGuard('DOUANE', 'CHECK_DOUANE', 'SUIVI_DOUANE')] }
// { path: 'guceg',       canActivate: [authGuard, roleGuard('GUCEG', 'SUIVI_GUCEG')] }
// { path: 'declarant',   canActivate: [authGuard, roleGuard('DECLARANT')] }
```

### Service d'authentification

```typescript
import Keycloak from 'keycloak-js';
import { inject, Injectable } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private keycloak = inject(Keycloak);

  login(): Promise<void> {
    return this.keycloak.login();
  }

  logout(): Promise<void> {
    return this.keycloak.logout({ redirectUri: window.location.origin });
  }

  getToken(): string | undefined {
    return this.keycloak.token;
  }

  getUsername(): string | undefined {
    return this.keycloak.tokenParsed?.['preferred_username'];
  }

  getEmail(): string | undefined {
    return this.keycloak.tokenParsed?.['email'];
  }

  hasRole(role: string): boolean {
    return this.keycloak.hasRealmRole(role);
  }

  hasAnyRole(...roles: string[]): boolean {
    return roles.some((role) => this.keycloak.hasRealmRole(role));
  }

  isAdmin(): boolean {
    return this.hasAnyRole('ADMIN', 'SUPER_ADMIN');
  }

  isDouane(): boolean {
    return this.hasAnyRole('DOUANE', 'CHECK_DOUANE', 'SUIVI_DOUANE');
  }

  isGuceg(): boolean {
    return this.hasAnyRole('GUCEG', 'SUIVI_GUCEG');
  }
}
```

### Lancer l'application sur le port 4201

SysPay est configuré pour tourner sur le port **4201** (SYREV utilise 4200) :

```bash
ng serve --port 4201
```

Ou dans `angular.json` :

```json
"serve": {
  "options": {
    "port": 4201
  }
}
```

---

## 8. Intégration Backend API

### Spring Boot

#### Dépendance (`pom.xml`)

```xml
<dependency>
  <groupId>org.springframework.boot</groupId>
  <artifactId>spring-boot-starter-oauth2-resource-server</artifactId>
</dependency>
```

#### Configuration (`application.yml`)

```yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: http://localhost:8284/realms/douanes
          jwk-set-uri: http://localhost:8284/realms/douanes/protocol/openid-connect/certs

server:
  port: 8082
```

#### Sécurité (`SecurityConfig.java`)

```java
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .cors(Customizer.withDefaults())
            .sessionManagement(sm ->
                sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/public/**").permitAll()
                .requestMatchers("/api/admin/**")
                    .hasAnyRole("ADMIN", "SUPER_ADMIN")
                .requestMatchers("/api/douane/**")
                    .hasAnyRole("DOUANE", "CHECK_DOUANE", "SUIVI_DOUANE", "ADMIN", "SUPER_ADMIN")
                .requestMatchers("/api/guceg/**")
                    .hasAnyRole("GUCEG", "SUIVI_GUCEG", "ADMIN", "SUPER_ADMIN")
                .requestMatchers("/api/declarant/**")
                    .hasAnyRole("DECLARANT", "ADMIN", "SUPER_ADMIN")
                .requestMatchers("/api/direction/**")
                    .hasAnyRole("DG", "DGA", "DIS", "SUPER_ADMIN")
                .anyRequest().authenticated()
            )
            .oauth2ResourceServer(oauth2 ->
                oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())));
        return http.build();
    }

    @Bean
    JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            Map<String, Object> realmAccess = jwt.getClaim("realm_access");
            if (realmAccess == null || realmAccess.get("roles") == null) {
                return List.of();
            }
            @SuppressWarnings("unchecked")
            List<String> roles = (List<String>) realmAccess.get("roles");
            return roles.stream()
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                .collect(Collectors.toList());
        });
        return converter;
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:4201"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        config.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
```

#### Endpoint profil utilisateur

```java
@GetMapping("/api/me")
public Map<String, Object> me(@AuthenticationPrincipal Jwt jwt) {
    return Map.of(
        "username", jwt.getClaimAsString("preferred_username"),
        "email", jwt.getClaimAsString("email"),
        "roles", jwt.getClaim("realm_access")
    );
}
```

### Node.js / Express

```javascript
const { expressjwt: jwt } = require('express-jwt');
const jwksRsa = require('jwks-rsa');

const ISSUER = 'http://localhost:8284/realms/douanes';
const JWKS_URI = `${ISSUER}/protocol/openid-connect/certs`;

const checkJwt = jwt({
  secret: jwksRsa.expressJwtSecret({ jwksUri: JWKS_URI }),
  audience: 'syspay-frontend',
  issuer: ISSUER,
  algorithms: ['RS256'],
});

function requireAnyRole(...roles) {
  return (req, res, next) => {
    const userRoles = req.auth?.realm_access?.roles ?? [];
    if (!roles.some((r) => userRoles.includes(r))) {
      return res.status(403).json({ error: 'Accès refusé' });
    }
    next();
  };
}

app.get('/api/douane/paiements',
  checkJwt,
  requireAnyRole('DOUANE', 'CHECK_DOUANE', 'SUIVI_DOUANE', 'ADMIN'),
  (req, res) => res.json({ data: [] })
);
```

---

## 9. Matrice des droits par rôle

Suggestion de répartition des accès SysPay :

| Module / Route | Rôles autorisés |
|----------------|-----------------|
| Administration | `ADMIN`, `SUPER_ADMIN` |
| Direction (DG/DGA) | `DG`, `DGA`, `SUPER_ADMIN` |
| Support / Stats | `DIS`, `SUPER_ADMIN` |
| Opérations douane | `DOUANE`, `CHECK_DOUANE`, `SUIVI_DOUANE` |
| Opérations GUCEG | `GUCEG`, `SUIVI_GUCEG` |
| Espace déclarant | `DECLARANT` |
| Lecture transverse admin | `ADMIN`, `SUPER_ADMIN` sur tous les modules |

> Les guards Angular contrôlent l'UI. Le backend **doit toujours** revalider les rôles indépendamment.

---

## 10. Tests manuels (curl / Postman)

### Obtenir un token — admin SysPay

```bash
curl -s -X POST "http://localhost:8284/realms/douanes/protocol/openid-connect/token" \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "grant_type=password" \
  -d "client_id=syspay-frontend" \
  -d "username=admin.dgd" \
  -d "password=Admin@123" \
  -d "scope=openid profile email" | jq .
```

### Obtenir un token — agent douane

```bash
curl -s -X POST "http://localhost:8284/realms/douanes/protocol/openid-connect/token" \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "grant_type=password" \
  -d "client_id=syspay-frontend" \
  -d "username=douane.demo" \
  -d "password=Douane@123" \
  -d "scope=openid profile email" | jq .
```

### Appeler l'API SysPay

```bash
TOKEN="<access_token>"

curl -s http://localhost:8082/api/me \
  -H "Authorization: Bearer $TOKEN" | jq .
```

### Vérifier les rôles dans le token

```bash
echo "$TOKEN" | cut -d. -f2 | base64 -d 2>/dev/null | jq '.realm_access.roles'
```

Résultat attendu pour `admin.dgd` :

```json
["SUPER_ADMIN", "ADMIN", "offline_access", "uma_authorization", "default-roles-douanes"]
```

### Rafraîchir le token

```bash
curl -s -X POST "http://localhost:8284/realms/douanes/protocol/openid-connect/token" \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "grant_type=refresh_token" \
  -d "client_id=syspay-frontend" \
  -d "refresh_token=<refresh_token>" | jq .
```

### Test logout

```bash
curl -s -X POST "http://localhost:8284/realms/douanes/protocol/openid-connect/logout" \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "client_id=syspay-frontend" \
  -d "refresh_token=<refresh_token>"
```

---

## 11. Bonnes pratiques et dépannage

### Checklist d'intégration

- [ ] Frontend sur port **4201** (`ng serve --port 4201`)
- [ ] `environment.ts` : realm = `douanes`, clientId = `syspay-frontend`
- [ ] Backend : `issuer-uri` = `http://localhost:8284/realms/douanes`
- [ ] CORS backend autorise `http://localhost:4201`
- [ ] Intercepteur Bearer actif vers l'API
- [ ] Rôles validés côté backend (pas seulement Angular)

### Bonnes pratiques

| Sujet | Recommandation |
|-------|----------------|
| Flux OAuth | Authorization Code + PKCE (jamais Implicit Flow) |
| Secret client | `syspay-frontend` est public — ne jamais mettre de secret dans Angular |
| Direct Access Grant | Désactiver en production sur le client `syspay-frontend` |
| HTTPS | Obligatoire en production |
| Realm | Toujours utiliser `douanes` (partagé avec SYREV) — seul le **clientId** change |
| Port | SysPay = `4201`, SYREV = `4200` — ne pas inverser les redirect URIs |

### Problèmes fréquents

| Symptôme | Cause probable | Solution |
|----------|----------------|----------|
| `Invalid redirect URI` | App sur mauvais port | Lancer Angular sur `:4201` ou mettre à jour Keycloak |
| `CORS error` | Origine non autorisée | Vérifier Web Origins = `http://localhost:4201` |
| `401 Unauthorized` | Token expiré ou mauvais realm | Vérifier issuer `.../realms/douanes` |
| `403 Forbidden` | Rôle insuffisant | Inspecter `realm_access.roles` dans le JWT |
| Realm `douanes` absent | Import non effectué | `docker compose down -v && docker compose up -d` |
| Accès refusé dans SysPay | Rôle insuffisant | Vérifier les rôles SysPay (`DOUANE`, `GUCEG`, etc.) dans le JWT |
| Mot de passe refusé (`douane.demo`) | Mot de passe temporaire | Réinitialiser via console admin realm `douanes` |

### Variables d'environnement

**Frontend**

```typescript
keycloak: {
  url: 'http://localhost:8284',
  realm: 'douanes',
  clientId: 'syspay-frontend',
}
```

**Backend**

```yaml
keycloak:
  issuer-uri: ${KEYCLOAK_ISSUER:http://localhost:8284/realms/douanes}
```

### Production

Mettre à jour :

1. `KC_HOSTNAME` dans `docker-compose.yml`
2. Redirect URIs / Web Origins du client `syspay-frontend` (ex. `https://syspay.dgd.gov.gn`)
3. URLs dans `environment.ts` et `application.yml`
4. Désactiver `start-dev` → utiliser `start` avec HTTPS
5. Désactiver Direct Access Grants sur `syspay-frontend`

---

## Références

- [Intégration SYREV (realm douanes)](./INTEGRATION_KEYCLOAK.md)
- [Guide admin — créer rôles, users, clients](./GUIDE_ADMIN_KEYCLOAK.md)
- [Documentation Keycloak — Securing apps](https://www.keycloak.org/docs/latest/securing_apps/)
- [keycloak-angular](https://github.com/mauriciovigolo/keycloak-angular)
- Fichier realm : [`realm-config/realm-douanes.json`](../realm-config/realm-douanes.json)
- Docker Compose : [`docker-compose.yml`](../docker-compose.yml)
