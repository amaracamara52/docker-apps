# Intégration Keycloak — Applications Douanes Guinée

Ce guide décrit comment consommer Keycloak dans vos applications avec la configuration fournie par ce dépôt Docker.

Toutes les applications de la **Direction Générale des Douanes** partagent un **realm unique** `douanes` : une identité utilisateur, un login, accès aux applications selon les rôles.

| Application | Realm | Client frontend | Port dev |
|-------------|-------|-----------------|----------|
| **Portail DGD** | `douanes` | `dgd-portal` | `4202` |
| **SYREV** (Schedule Parc) | `douanes` | `syrev-app` | `4200` |
| **SysPay** | `douanes` | `syspay-frontend` | `4201` |

Fichier d'import unique : [`realm-config/realm-douanes.json`](../realm-config/realm-douanes.json)

Guide SysPay : [INTEGRATION_SYSPAY.md](./INTEGRATION_SYSPAY.md)

Configuration par métier : [CONFIGURATION_METIERS.md](./CONFIGURATION_METIERS.md)

Portail Angular : [portal-dgd/README.md](../portal-dgd/README.md)

---

## Sommaire

1. [Vue d'ensemble](#1-vue-densemble)
2. [Démarrage de Keycloak](#2-démarrage-de-keycloak)
3. [Paramètres de connexion](#3-paramètres-de-connexion)
4. [Clients et flux OAuth2/OIDC](#4-clients-et-flux-oauth2oidc)
5. [Rôles et comptes de test](#5-rôles-et-comptes-de-test)
6. [Structure du JWT](#6-structure-du-jwt)
7. [Intégration Frontend Angular](#7-intégration-frontend-angular)
8. [Intégration Backend API](#8-intégration-backend-api)
9. [Tests manuels (curl / Postman)](#9-tests-manuels-curl--postman)
10. [Bonnes pratiques et dépannage](#10-bonnes-pratiques-et-dépannage)

---

## 1. Vue d'ensemble

```
                         ┌─────────────────────────────────────────┐
                         │         Portail DGD (point d'entrée)     │
                         │   dgd-portal · http://localhost:4202    │
                         │   Login Keycloak + choix des applications │
                         └───────────────────┬─────────────────────┘
                                             │ SSO (session partagée)
              ┌──────────────────────────────┼──────────────────────────────┐
              │                              │                              │
              ▼                              ▼                              ▼
   ┌────────────────────┐        ┌────────────────────┐        ┌────────────────────┐
   │  SYREV Angular     │        │  SysPay Angular    │        │  Admin Keycloak    │
   │  syrev-app :4200   │        │  syspay-frontend   │        │  :8284/admin       │
   │  via ?from=portal  │        │  :4201             │        │                    │
   └─────────┬──────────┘        └─────────┬──────────┘        └────────────────────┘
             │                             │
             └──────────────┬──────────────┘
                            ▼
              ┌─────────────────────────────────────────┐
              │  Keycloak · realm douanes · :8284        │
              │  Identité unique · rôles · SSO            │
              └─────────────────────────────────────────┘
```

### Règle d'accès SYREV / SysPay

| Étape | Action |
|-------|--------|
| 1 | L'utilisateur ouvre **http://localhost:4202** (portail) |
| 2 | Authentification Keycloak (client `dgd-portal`) |
| 3 | Clic sur **SYREV** → ouverture de `http://localhost:4200?from=portal&app=syrev` |
| 4 | SYREV vérifie `from=portal`, puis `check-sso` Keycloak (pas de re-login) |
| 5 | Accès direct à `:4200` sans passer par le portail → **redirection vers :4202** |

Modèles d'intégration SYREV : [`templates/syrev/`](../templates/syrev/)

| Composant | Client Keycloak | Type | Usage |
|-----------|-----------------|------|-------|
| **Portail DGD** | `dgd-portal` | Public (SPA) | **Point d'entrée unique** — login utilisateur |
| Frontend SYREV | `syrev-app` | Public (SPA) | Accès via portail, SSO, PKCE |
| Backend SYREV | `syrev-backend` | Bearer-only | Validation JWT SYREV |
| Frontend SysPay | `syspay-frontend` | Public (SPA) | Accès via portail, SSO, PKCE |
| Backend SysPay | `syspay-backend` | Bearer-only | Validation JWT SysPay |

---

## 2. Démarrage de Keycloak

```bash
# Première installation ou réimport du realm
docker compose down -v
docker compose up -d

# Démarrage normal (données conservées)
docker compose up -d

# Arrêt
docker compose down
```

Le realm **`douanes`** est importé automatiquement depuis `realm-config/realm-douanes.json` (option `--import-realm`).

> **Important :** l'import ne s'exécute qu'au **premier démarrage** (base vide). Pour forcer une réimportation, utilisez `docker compose down -v`.

### Vérifier que Keycloak est prêt

```bash
curl http://localhost:8284/health/ready
curl http://localhost:8284/realms/douanes/.well-known/openid-configuration
```

---

## 3. Paramètres de connexion

### URLs Keycloak (développement local)

| Paramètre | Valeur |
|-----------|--------|
| Base URL | `http://localhost:8284` |
| Realm | `douanes` |
| Issuer | `http://localhost:8284/realms/douanes` |
| OpenID Configuration | `http://localhost:8284/realms/douanes/.well-known/openid-configuration` |
| JWKS (clés publiques) | `http://localhost:8284/realms/douanes/protocol/openid-connect/certs` |
| Authorization endpoint | `http://localhost:8284/realms/douanes/protocol/openid-connect/auth` |
| Token endpoint | `http://localhost:8284/realms/douanes/protocol/openid-connect/token` |
| UserInfo endpoint | `http://localhost:8284/realms/douanes/protocol/openid-connect/userinfo` |
| Logout endpoint | `http://localhost:8284/realms/douanes/protocol/openid-connect/logout` |

### Console d'administration Keycloak

| Paramètre | Valeur |
|-----------|--------|
| URL | http://localhost:8284/admin |
| Realm admin | `master` |
| Utilisateur | `admin` |
| Mot de passe | `admin` |

### Durées de session (realm `douanes`)

| Paramètre | Durée |
|-----------|-------|
| Access token | 3600 s (1 h) |
| SSO idle timeout | 1800 s (30 min) |
| SSO max lifespan | 36000 s (10 h) |

---

## 4. Clients et flux OAuth2/OIDC

### Client `dgd-portal` (Portail DGD — point d'entrée)

| Paramètre | Valeur |
|-----------|--------|
| Client ID | `dgd-portal` |
| Type | Public (SPA) |
| Port | `http://localhost:4202` |
| Flux | Authorization Code + PKCE |
| Rôle | **Seul point de login utilisateur** pour SYREV et SysPay |

### Client `syrev-app` (Frontend Angular)

| Paramètre | Valeur |
|-----------|--------|
| Client ID | `syrev-app` |
| Type | Public (pas de secret) |
| Port | `http://localhost:4200` |
| Flux activé | Authorization Code + PKCE (S256) |
| Redirect URIs | `http://localhost:4200/*`, `http://localhost:4200` |
| Web Origins | `http://localhost:4200`, `http://localhost:4202` |
| Direct Access Grants | **Désactivé** (pas de login mot de passe direct) |
| Logout redirect | Portail `http://localhost:4202/*` en priorité |
| Accès | Uniquement via portail (`?from=portal`) + SSO |

**Flux recommandé :** portail (4202) → SYREV (4200) avec `check-sso` (session Keycloak déjà ouverte).

### Client `syrev-backend` (Backend API)

| Paramètre | Valeur |
|-----------|--------|
| Client ID | `syrev-backend` |
| Type | Confidential, Bearer-only |
| Usage | Resource server — ne sert pas au login utilisateur |
| Service accounts | Activé (appels machine-to-machine si besoin) |

Le backend **ne redirige jamais** l'utilisateur vers Keycloak. Il reçoit le JWT du frontend dans l'en-tête `Authorization: Bearer <token>` et le valide.

---

## 5. Rôles et comptes de test

### Rôles realm disponibles

| Rôle | Description |
|------|-------------|
| `SUPER_ADMIN` | Super administrateur — accès à toutes les applications |
| `ADMIN` | Administrateur système |
| `DOUANE` | Agent douane | SYREV + SysPay |
| `CHECK_DOUANE` | Contrôle douane (SysPay) |
| `SUIVI_DOUANE` | Suivi douane (SysPay) |
| `GUCEG` | Agent GUCEG (SysPay) |
| `SUIVI_GUCEG` | Suivi GUCEG (SysPay) |
| `DECLARANT` | Déclarant |
| `OPERATOR` | Opérateur (SYREV) |
| `SDT` | Service des transports (SYREV) |
| `DG` | Directeur général |
| `DGA` | Directeur général adjoint |
| `CHEF_BUREAU_PARC` | Chef bureau parc (SYREV) |
| `DIS` | Direction informatique et statistiques |
| `CHEF_LIVREUR` | Chef livreur (SYREV) |
| `LIVREUR` | Livreur (SYREV) |
| `CKT` | Compagnie de transport (SYREV) |
| `CHAUFFEUR` | Chauffeur (SYREV) |
| `DRIVER` | Conducteur (legacy, SYREV) |

### Comptes de démonstration

| Username | Mot de passe | Rôles | Accès |
|----------|--------------|-------|-------|
| `admin.dgd` | `Admin@123` | `SUPER_ADMIN`, `ADMIN` | Toutes les applications |
| `sdt.demo` | `Sdt@1234` | `SDT` | SYREV |
| `douane.demo` | `Douane@123` | `DOUANE`, `SUIVI_DOUANE` | SYREV + SysPay |
| `livreur.demo` | `Livreur@123` | `LIVREUR` | SYREV |

> Les mots de passe sont **temporaires** : Keycloak demandera un changement à la première connexion.

---

## 6. Structure du JWT

Après authentification, le **access token** est un JWT signé par Keycloak. Exemple de claims utiles :

```json
{
  "exp": 1710000000,
  "iat": 1709996400,
  "iss": "http://localhost:8284/realms/douanes",
  "aud": "syrev-app",
  "sub": "uuid-utilisateur",
  "preferred_username": "admin.syrev",
  "email": "admin@syrev.local",
  "given_name": "Admin",
  "family_name": "SYREV",
  "realm_access": {
    "roles": ["ADMIN", "offline_access", "uma_authorization", "default-roles-douanes"]
  },
  "resource_access": {
    "syrev-app": {
      "roles": []
    }
  }
}
```

### Où lire les rôles applicatifs

| Emplacement | Quand l'utiliser |
|-------------|------------------|
| `realm_access.roles` | Rôles métier SYREV (`ADMIN`, `DOUANE`, `SDT`, etc.) — **recommandé** |
| `resource_access.<clientId>.roles` | Rôles spécifiques au client (si configurés côté Keycloak) |

### Validation côté backend

Vérifier systématiquement :

1. **Signature** — via JWKS (`/protocol/openid-connect/certs`)
2. **Issuer** — `http://localhost:8284/realms/douanes`
3. **Expiration** — claim `exp`
4. **Audience** — `aud` contient `syrev-app` ou `account` selon la config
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
  /** Portail DGD — redirection si accès direct à SYREV */
  portalUrl: 'http://localhost:4202',
  keycloak: {
    url: 'http://localhost:8284',
    realm: 'douanes',
    clientId: 'syrev-app',
  },
  apiUrl: 'http://localhost:8081/api',
};
```

> Fichier complet : [`templates/syrev/environment.example.ts`](../templates/syrev/environment.example.ts)

### Initialisation (`app.config.ts` — Angular 17+)

```typescript
initOptions: {
  onLoad: 'check-sso',       // SSO — session ouverte par le portail
  silentCheckSsoRedirectUri:
    window.location.origin + '/assets/silent-check-sso.html',
  pkceMethod: 'S256',
  checkLoginIframe: false,
},
```

> **Ne pas utiliser** `onLoad: 'login-required'` sur SYREV — le login se fait sur le portail (`dgd-portal`).

> Fichier complet : [`templates/syrev/app.config.example.ts`](../templates/syrev/app.config.example.ts)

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

### Garde d'accès portail + authentification

Copier depuis [`templates/syrev/portal-auth.guard.ts`](../templates/syrev/portal-auth.guard.ts) :

```typescript
/** Bloque l'accès direct — exige ?from=portal dans l'URL */
export const portalEntryGuard: CanActivateFn = () => {
  const params = new URLSearchParams(window.location.search);
  if (params.get('from') !== 'portal') {
    window.location.href = environment.portalUrl + '?app=syrev';
    return false;
  }
  return true;
};

/** Si pas de session SSO → retour au portail (pas de login Keycloak direct) */
export const authGuard: CanActivateFn = async () => {
  const keycloak = inject(Keycloak);
  if (keycloak.authenticated) return true;
  window.location.href = environment.portalUrl;
  return false;
};
```

Usage dans `app.routes.ts` :

```typescript
{
  path: '',
  canActivate: [portalEntryGuard, authGuard],
  loadChildren: () => import('./features/syrev.routes'),
}
```

### Garde de route (login Keycloak direct — déconseillé)

```typescript
import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import Keycloak from 'keycloak-js';

export const authGuard: CanActivateFn = async () => {
  const keycloak = inject(Keycloak);
  const router = inject(Router);

  if (keycloak.authenticated) {
    return true;
  }

  await keycloak.login({ redirectUri: window.location.href });
  return false;
};
```

### Garde par rôle

```typescript
import { inject } from '@angular/core';
import { CanActivateFn } from '@angular/router';
import Keycloak from 'keycloak-js';

export function roleGuard(requiredRole: string): CanActivateFn {
  return () => {
    const keycloak = inject(Keycloak);
    return keycloak.hasRealmRole(requiredRole);
  };
}

// Usage dans routes :
// { path: 'admin', canActivate: [authGuard, roleGuard('ADMIN')] }
```

### Login / Logout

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

  hasRole(role: string): boolean {
    return this.keycloak.hasRealmRole(role);
  }
}
```

### Appels API avec le token

L'intercepteur `includeBearerTokenInterceptor` ajoute automatiquement :

```
Authorization: Bearer eyJhbGciOiJSUzI1NiIsInR5cCI6...
```

---

## 8. Intégration Backend API

Le backend agit en **Resource Server OAuth2** : il valide le JWT sans gérer de session utilisateur.

### Spring Boot (recommandé)

#### Dépendances (`pom.xml`)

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
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/public/**").permitAll()
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/douane/**").hasAnyRole("DOUANE", "ADMIN")
                .anyRequest().authenticated()
            )
            .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));
        return http.build();
    }

    @Bean
    JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtGrantedAuthoritiesConverter granted = new JwtGrantedAuthoritiesConverter();
        granted.setAuthoritiesClaimName("realm_access.roles");
        granted.setAuthorityPrefix("ROLE_");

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
}
```

> Keycloak envoie les rôles dans `realm_access.roles` sans préfixe `ROLE_`. Spring Security attend `ROLE_ADMIN`, d'où le converter ci-dessus.

#### Contrôleur — lire l'utilisateur connecté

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

### Node.js / Express (alternative)

```bash
npm install express-jwt jwks-rsa
```

```javascript
const { expressjwt: jwt } = require('express-jwt');
const jwksRsa = require('jwks-rsa');

const checkJwt = jwt({
  secret: jwksRsa.expressJwtSecret({
    jwksUri: 'http://localhost:8284/realms/douanes/protocol/openid-connect/certs',
  }),
  audience: 'syrev-app',
  issuer: 'http://localhost:8284/realms/douanes',
  algorithms: ['RS256'],
});

function requireRole(role) {
  return (req, res, next) => {
    const roles = req.auth?.realm_access?.roles ?? [];
    if (!roles.includes(role)) {
      return res.status(403).json({ error: 'Forbidden' });
    }
    next();
  };
}

app.get('/api/admin', checkJwt, requireRole('ADMIN'), (req, res) => {
  res.json({ message: 'Accès admin OK' });
});
```

### CORS (Frontend → Backend)

Autoriser l'origine Angular et l'en-tête `Authorization` :

```java
// Spring Boot
@Bean
CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration config = new CorsConfiguration();
    config.setAllowedOrigins(List.of("http://localhost:4200"));
    config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
    config.setAllowedHeaders(List.of("Authorization", "Content-Type"));
    config.setAllowCredentials(true);
    UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", config);
    return source;
}
```

---

## 9. Tests manuels (curl / Postman)

### Obtenir un token (Direct Access Grant — dev uniquement)

```bash
curl -s -X POST "http://localhost:8284/realms/douanes/protocol/openid-connect/token" \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "grant_type=password" \
  -d "client_id=syrev-app" \
  -d "username=admin.syrev" \
  -d "password=Admin@123" \
  -d "scope=openid profile email" | jq .
```

Réponse :

```json
{
  "access_token": "eyJ...",
  "expires_in": 3600,
  "refresh_token": "eyJ...",
  "token_type": "Bearer",
  "id_token": "eyJ..."
}
```

### Appeler une API protégée

```bash
TOKEN="<access_token>"

curl -s http://localhost:8081/api/me \
  -H "Authorization: Bearer $TOKEN"
```

### Décoder le JWT (debug)

```bash
# Payload (partie centrale du JWT, base64)
echo "$TOKEN" | cut -d. -f2 | base64 -d 2>/dev/null | jq .
```

### Rafraîchir le token

```bash
curl -s -X POST "http://localhost:8284/realms/douanes/protocol/openid-connect/token" \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "grant_type=refresh_token" \
  -d "client_id=syrev-app" \
  -d "refresh_token=<refresh_token>" | jq .
```

---

## 10. Bonnes pratiques et dépannage

### Bonnes pratiques

| Sujet | Recommandation |
|-------|----------------|
| Flux OAuth | Authorization Code + PKCE pour le SPA (jamais Implicit Flow) |
| Secret client | `syrev-app` est public — **ne jamais** mettre de secret dans le frontend |
| Stockage token | Laisser `keycloak-js` gérer la session (pas de localStorage manuel) |
| Direct Access Grant | Désactiver en production (`directAccessGrantsEnabled: false`) |
| HTTPS | Obligatoire en production (`sslRequired: external` déjà configuré) |
| Rôles | Toujours valider les rôles **côté backend**, pas seulement côté Angular |

### Problèmes fréquents

| Symptôme | Cause probable | Solution |
|----------|----------------|----------|
| `Invalid redirect URI` | URL de callback non autorisée | Ajouter l'URL dans **Valid redirect URIs** du client `syrev-app` |
| `CORS error` | Web Origins manquant | Ajouter `http://localhost:4200` dans **Web Origins** |
| `401 Unauthorized` (API) | Token expiré ou absent | Vérifier l'intercepteur Bearer ; rafraîchir le token |
| `403 Forbidden` | Rôle insuffisant | Vérifier `realm_access.roles` dans le JWT |
| `Invalid issuer` | Mauvaise URL Keycloak | Aligner `issuer-uri` sur `http://localhost:8284/realms/douanes` |
| Realm non importé | Base déjà initialisée | `docker compose down -v && docker compose up -d` |
| Mot de passe refusé | Mot de passe temporaire | Se connecter une fois via la console admin ou l'UI Keycloak pour le réinitialiser |

### Variables d'environnement recommandées

**Frontend (`environment.ts`)**

```typescript
keycloak: {
  url: process.env['NG_APP_KEYCLOAK_URL'] ?? 'http://localhost:8284',
  realm: 'douanes',
  clientId: 'syrev-app',
}
```

**Backend (`application.yml`)**

```yaml
keycloak:
  issuer-uri: ${KEYCLOAK_ISSUER:http://localhost:8284/realms/douanes}
```

### Production

Pour un déploiement hors localhost, mettre à jour :

1. `KC_HOSTNAME` dans `docker-compose.yml`
2. Les **Redirect URIs** et **Web Origins** du client `syrev-app`
3. Les URLs dans `environment.ts` et `application.yml`
4. Désactiver `start-dev` → utiliser `start` avec HTTPS

---

## Références

- [Configuration par métier (rôles, groupes, accès)](./CONFIGURATION_METIERS.md)
- [Intégration SysPay (realm douanes)](./INTEGRATION_SYSPAY.md)
- [Guide pas à pas — Créer rôles, utilisateurs, groupes et clients](./GUIDE_ADMIN_KEYCLOAK.md)
- [Documentation Keycloak — Securing apps](https://www.keycloak.org/docs/latest/securing_apps/)
- [keycloak-angular](https://github.com/mauriciovigolo/keycloak-angular)
- [Spring Security OAuth2 Resource Server](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html)
- Fichier realm : [`realm-config/realm-douanes.json`](../realm-config/realm-douanes.json)
- Docker Compose : [`docker-compose.yml`](../docker-compose.yml)
