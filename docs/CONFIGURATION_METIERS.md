# Configuration par métier — Keycloak (realm `douanes`)

Guide de référence pour configurer les accès de chaque **métier** de la Direction Générale des Douanes (DGD) dans Keycloak.

> **Principe :** un utilisateur = un compte unique dans le realm `douanes`. L'accès aux applications (SYREV, SysPay) dépend des **rôles realm** assignés.

---

## Sommaire

1. [Vue d'ensemble](#1-vue-densemble)
2. [Matrice d'accès par application](#2-matrice-daccès-par-application)
3. [Administration et direction](#3-administration-et-direction)
4. [Métiers SysPay (paiement)](#4-métiers-syspay-paiement)
5. [Métiers SYREV (Schedule Parc)](#5-métiers-syrev-schedule-parc)
6. [Métiers transverses et partenaires](#6-métiers-transverses-et-partenaires)
7. [Procédure standard — créer un utilisateur par métier](#7-procédure-standard--créer-un-utilisateur-par-métier)
8. [Groupes Keycloak recommandés](#8-groupes-keycloak-recommandés)
9. [Configuration applicative (guards et API)](#9-configuration-applicative-guards-et-api)
10. [Comptes de démonstration](#10-comptes-de-démonstration)

---

## 1. Vue d'ensemble

```
                    realm: douanes
                          │
        ┌─────────────────┼─────────────────┐
        │                 │                 │
   SUPER_ADMIN         DOUANE              SDT
   ADMIN               CHECK_DOUANE        CKT
   DIS                 SUIVI_DOUANE        CHAUFFEUR
   DG / DGA            GUCEG               ...
                       SUIVI_GUCEG
                       DECLARANT
        │                 │                 │
        ▼                 ▼                 ▼
   SYREV + SysPay     SysPay (+ SYREV*)   SYREV
   (tout accès)       selon rôle          uniquement

   * si l'application autorise le rôle (ex. DOUANE)
```

| Élément | Valeur |
|---------|--------|
| Realm | `douanes` |
| Console admin | http://localhost:8284/admin |
| Fichier realm | [`realm-config/realm-douanes.json`](../realm-config/realm-douanes.json) |
| Client SYREV | `syrev-app` (port `4200`) |
| Client SysPay | `syspay-frontend` (port `4201`) |

---

## 2. Matrice d'accès par application

| Rôle | Portail | SYREV | SysPay | Niveau |
|------|:-------:|:-----:|:------:|--------|
| `SUPER_ADMIN` | ✅ | ✅ | ✅ | Complet |
| `ADMIN` | ✅ | ✅ | ✅ | Complet |
| `DIS` | ✅ | ✅ | ✅ | Admin technique + stats |
| `DG` | ✅ | ✅ | ✅ | Lecture / validation direction |
| `DGA` | ✅ | ✅ | ✅ | Lecture / validation direction |
| `DOUANE` | ✅ | ✅ | ✅ | Opérations douane (SYREV + SysPay) |
| `CHECK_DOUANE` | ❌ | ✅ | ✅ | Contrôle paiements |
| `SUIVI_DOUANE` | ❌ | ✅ | ✅ | Suivi dossiers douane |
| `GUCEG` | ❌ | ✅ | ✅ | Opérations GUCEG |
| `SUIVI_GUCEG` | ❌ | ✅ | ✅ | Suivi dossiers GUCEG |
| `DECLARANT` | ⚠️ | ✅ | ✅ | Espace déclarant |
| `SDT` | ✅ | ❌ | ✅ | Service des transports |
| `OPERATOR` | ✅ | ❌ | ✅ | Opérations parc |
| `CHEF_BUREAU_PARC` | ✅ | ❌ | ✅ | Gestion bureau parc |
| `CHEF_LIVREUR` | ✅ | ❌ | ✅ | Gestion livraisons |
| `LIVREUR` | ✅ | ❌ | ✅ | Livraisons (SYREV) |
| `CKT` | ✅ | ❌ | ✅ | Compagnie transport |
| `CHAUFFEUR` | ✅ | ❌ | ✅ | Conducteur |
| `DRIVER` | ✅ | ❌ | ✅ | Conducteur (legacy) |

> **Portail DGD** (`dgd-portal`, port 4202) : point d'entrée unique — affiche les applications selon les rôles ci-dessus.

> ✅ = accès prévu · ❌ = pas d'accès par défaut · ⚠️ = selon modules ouverts dans l'app

---

## 3. Administration et direction

### 3.1 SUPER_ADMIN

| | |
|---|---|
| **Métier** | Super administrateur DGD |
| **Rôle Keycloak** | `SUPER_ADMIN` |
| **Applications** | SYREV + SysPay (accès total) |
| **Groupe suggéré** | `Direction / Super Admin` |

**Permissions typiques :**
- Gestion de tous les utilisateurs et rôles
- Configuration des paramètres applicatifs
- Accès à tous les modules et rapports

**Configuration Keycloak :**
1. **Users** → Add user
2. **Role mapping** → Assign role → `SUPER_ADMIN`
3. Optionnel : ajouter aussi `ADMIN`

**Guard Angular :**
```typescript
roleGuard('SUPER_ADMIN', 'ADMIN')
```

**Backend Spring :**
```java
.requestMatchers("/api/**").hasAnyRole("SUPER_ADMIN", "ADMIN")
```

---

### 3.2 ADMIN

| | |
|---|---|
| **Métier** | Administrateur système |
| **Rôle Keycloak** | `ADMIN` |
| **Applications** | SYREV + SysPay |
| **Groupe suggéré** | `Direction / Admin` |

**Permissions typiques :**
- Gestion des utilisateurs de son périmètre
- Paramétrage métier (sans config infrastructure)
- Tableaux de bord administratifs

**Configuration Keycloak :**
1. Créer l'utilisateur
2. Assigner le rôle `ADMIN`

---

### 3.3 DIS — Direction Informatique et Statistiques

| | |
|---|---|
| **Métier** | Support informatique, statistiques |
| **Rôle Keycloak** | `DIS` |
| **Applications** | SYREV + SysPay |
| **Groupe suggéré** | `Direction / DIS` |

**Permissions typiques :**
- Consultation des logs et statistiques
- Support utilisateurs
- Rapports transverses

---

### 3.4 DG — Directeur Général

| | |
|---|---|
| **Métier** | Directeur général des douanes |
| **Rôle Keycloak** | `DG` |
| **Applications** | SYREV + SysPay |
| **Groupe suggéré** | `Direction / DG` |

**Permissions typiques :**
- Validation niveau DG
- Tableaux de bord direction
- Consultation transverse (lecture + validation)

---

### 3.5 DGA — Directeur Général Adjoint

| | |
|---|---|
| **Métier** | Directeur général adjoint |
| **Rôle Keycloak** | `DGA` |
| **Applications** | SYREV + SysPay |
| **Groupe suggéré** | `Direction / DGA` |

**Permissions typiques :**
- Mêmes accès direction que DG (selon politique interne)
- Validation niveau DGA

---

## 4. Métiers SysPay (paiement)

Application : **SysPay** — client `syspay-frontend` — port `4201`

### 4.1 DOUANE — Agent douane

| | |
|---|---|
| **Métier** | Agent des douanes |
| **Rôle Keycloak** | `DOUANE` |
| **Application principale** | **SYREV + SysPay** |
| **Groupe suggéré** | `Agents Douane` (ou `SysPay / Agents Douane`) |

**Modules SysPay :**
- Traitement des paiements douaniers
- Consultation des dossiers douane
- Validation opérationnelle

**Modules SYREV :**
- Consultation des flux au parc liés aux opérations douane
- Suivi des véhicules et dossiers douane au parc

**Compte demo :** `douane.demo` / `Douane@123`

**Configuration Keycloak :**
```
Users → douane.xxx → Role mapping → DOUANE
Groups → SysPay / Agents Douane → Join group
```

**Guard Angular (SYREV) :**
```typescript
{ path: 'douane', canActivate: [authGuard, roleGuard('DOUANE', 'ADMIN', 'SUPER_ADMIN')] }
```

**Guard Angular (SysPay) :**
```typescript
{ path: 'douane', canActivate: [authGuard, roleGuard('DOUANE', 'CHECK_DOUANE', 'SUIVI_DOUANE', 'ADMIN', 'SUPER_ADMIN')] }
```

**Backend SysPay :**
```java
.requestMatchers("/api/douane/**").hasAnyRole("DOUANE", "CHECK_DOUANE", "SUIVI_DOUANE", "ADMIN", "SUPER_ADMIN")
```

---

### 4.2 CHECK_DOUANE — Contrôle douane

| | |
|---|---|
| **Métier** | Agent de contrôle douane |
| **Rôle Keycloak** | `CHECK_DOUANE` |
| **Application** | SysPay uniquement |
| **Groupe suggéré** | `SysPay / Contrôle Douane` |

**Modules SysPay :**
- Vérification et contrôle des paiements
- Validation / rejet de transactions
- Audit des opérations

**Combinaison de rôles possible :**
- `DOUANE` + `CHECK_DOUANE` pour un agent avec double fonction

---

### 4.3 SUIVI_DOUANE — Suivi douane

| | |
|---|---|
| **Métier** | Agent suivi des dossiers douane |
| **Rôle Keycloak** | `SUIVI_DOUANE` |
| **Application** | SysPay uniquement |
| **Groupe suggéré** | `SysPay / Suivi Douane` |

**Modules SysPay :**
- Suivi de l'état des dossiers
- Historique des paiements
- Reporting suivi

---

### 4.4 GUCEG — Agent GUCEG

| | |
|---|---|
| **Métier** | Agent GUCEG (Guichet Unique du Commerce Extérieur) |
| **Rôle Keycloak** | `GUCEG` |
| **Application** | SysPay uniquement |
| **Groupe suggéré** | `SysPay / Agents GUCEG` |

**Modules SysPay :**
- Opérations GUCEG
- Traitement des dossiers commerce extérieur

**Guard Angular :**
```typescript
roleGuard('GUCEG', 'SUIVI_GUCEG', 'ADMIN', 'SUPER_ADMIN')
```

**Backend :**
```java
.requestMatchers("/api/guceg/**").hasAnyRole("GUCEG", "SUIVI_GUCEG", "ADMIN", "SUPER_ADMIN")
```

---

### 4.5 SUIVI_GUCEG — Suivi GUCEG

| | |
|---|---|
| **Métier** | Agent suivi GUCEG |
| **Rôle Keycloak** | `SUIVI_GUCEG` |
| **Application** | SysPay uniquement |
| **Groupe suggéré** | `SysPay / Suivi GUCEG` |

**Modules SysPay :**
- Suivi des dossiers GUCEG
- Reporting et statistiques GUCEG

---

## 5. Métiers SYREV (Schedule Parc)

Application : **SYREV** — client `syrev-app` — port `4200`

### 5.0 DOUANE — Agent douane (partagé SYREV + SysPay)

| | |
|---|---|
| **Métier** | Agent des douanes |
| **Rôle Keycloak** | `DOUANE` |
| **Applications** | **SYREV + SysPay** |
| **Groupe suggéré** | `Agents Douane` |

**Modules SYREV :**
- Suivi des opérations douane au parc
- Consultation des flux véhicules liés aux dossiers douane

> Voir aussi [§ 4.1 DOUANE — Agent douane](#41-douane--agent-douane) pour les modules SysPay et la configuration Keycloak détaillée.

---

### 5.1 SDT — Service des Transports

| | |
|---|---|
| **Métier** | Agent du service des transports |
| **Rôle Keycloak** | `SDT` |
| **Application** | SYREV uniquement |
| **Groupe suggéré** | `SYREV / SDT` |

**Modules SYREV :**
- Planification des transports
- Gestion des créneaux au parc
- Supervision des flux véhicules

**Compte demo :** `sdt.demo` / `Sdt@1234`

**Guard Angular (SYREV) :**
```typescript
{ path: 'sdt', canActivate: [authGuard, roleGuard('SDT', 'ADMIN', 'SUPER_ADMIN')] }
```

---

### 5.2 OPERATOR — Opérateur

| | |
|---|---|
| **Métier** | Opérateur parc / logistique |
| **Rôle Keycloak** | `OPERATOR` |
| **Application** | SYREV uniquement |
| **Groupe suggéré** | `SYREV / Opérateurs` |

**Modules SYREV :**
- Opérations quotidiennes au parc
- Saisie et mise à jour des données

---

### 5.3 CHEF_BUREAU_PARC — Chef bureau parc

| | |
|---|---|
| **Métier** | Chef de bureau du parc |
| **Rôle Keycloak** | `CHEF_BUREAU_PARC` |
| **Application** | SYREV uniquement |
| **Groupe suggéré** | `SYREV / Chefs Bureau Parc` |

**Modules SYREV :**
- Supervision du parc
- Validation des opérations
- Rapports bureau parc

---

### 5.4 CHEF_LIVREUR — Chef livreur

| | |
|---|---|
| **Métier** | Responsable livraisons |
| **Rôle Keycloak** | `CHEF_LIVREUR` |
| **Application** | SYREV uniquement |
| **Groupe suggéré** | `SYREV / Chefs Livreurs` |

**Modules SYREV :**
- Coordination des livraisons
- Affectation des missions

---

### 5.5 LIVREUR — Livreur

| | |
|---|---|
| **Métier** | Livreur |
| **Rôle Keycloak** | `LIVREUR` |
| **Application** | SYREV uniquement |
| **Groupe suggéré** | `SYREV / Livreurs` |

**Modules SYREV :**
- Consultation de ses missions de livraison
- Mise à jour du statut de livraison
- Suivi des colis assignés

**Guard Angular :**
```typescript
roleGuard('LIVREUR', 'CHEF_LIVREUR', 'ADMIN', 'SUPER_ADMIN')
```

**Backend :**
```java
.requestMatchers("/api/livreur/**").hasAnyRole("LIVREUR", "CHEF_LIVREUR", "ADMIN", "SUPER_ADMIN")
```

---

### 5.6 CKT — Compagnie de Transport

| | |
|---|---|
| **Métier** | Représentant compagnie de transport |
| **Rôle Keycloak** | `CKT` |
| **Application** | SYREV uniquement |
| **Groupe suggéré** | `SYREV / Compagnies Transport` |

**Modules SYREV :**
- Consultation de ses créneaux
- Réservation / planification transport
- Suivi de ses véhicules

---

### 5.7 CHAUFFEUR — Chauffeur

| | |
|---|---|
| **Métier** | Chauffeur |
| **Rôle Keycloak** | `CHAUFFEUR` |
| **Application** | SYREV uniquement |
| **Groupe suggéré** | `SYREV / Chauffeurs` |

**Modules SYREV :**
- Consultation de ses missions
- Mise à jour statut de livraison

---

### 5.8 DRIVER — Conducteur (legacy)

| | |
|---|---|
| **Métier** | Conducteur (ancien rôle, compatibilité) |
| **Rôle Keycloak** | `DRIVER` |
| **Application** | SYREV uniquement |
| **Groupe suggéré** | `SYREV / Chauffeurs` |

> Préférer `CHAUFFEUR` pour les nouveaux comptes. Conserver `DRIVER` pour la rétrocompatibilité.

---

## 6. Métiers transverses et partenaires

### 6.1 DECLARANT — Déclarant

| | |
|---|---|
| **Métier** | Déclarant en douane (externe ou interne) |
| **Rôle Keycloak** | `DECLARANT` |
| **Applications** | SysPay (+ SYREV si module déclarant ouvert) |
| **Groupe suggéré** | `Partenaires / Déclarants` |

**Modules SysPay :**
- Consultation de ses propres dossiers
- Paiement de ses déclarations
- Suivi de l'état de ses transactions

**Modules SYREV (si activé) :**
- Consultation de ses rendez-vous parc

**Guard Angular :**
```typescript
roleGuard('DECLARANT')
```

**Backend :**
```java
.requestMatchers("/api/declarant/**").hasRole("DECLARANT")
// Filtrer les données par username / email du JWT
```

> **Important :** un déclarant ne doit voir **que ses propres données**. Filtrer côté backend avec `jwt.getClaim("preferred_username")`.

---

## 7. Procédure standard — créer un utilisateur par métier

### Étape 1 — Identifier le métier et le rôle

| Métier demandé | Rôle à assigner |
|----------------|-----------------|
| Agent douane SysPay | `DOUANE` |
| Contrôleur douane | `CHECK_DOUANE` |
| Agent GUCEG | `GUCEG` |
| Agent SDT | `SDT` |
| Compagnie transport | `CKT` |
| Déclarant | `DECLARANT` |
| Administrateur | `ADMIN` |

### Étape 2 — Console Keycloak

1. http://localhost:8284/admin
2. Sélectionner le realm **`douanes`**
3. **Users** → **Add user**

| Champ | Convention |
|-------|------------|
| Username | `prenom.nom` ou matricule (ex. `mamadou.diallo`) |
| Email | `@dgd.gov.gn` (interne) ou email pro (externe) |
| Enabled | ON |
| Email verified | ON |

### Étape 3 — Mot de passe

1. Onglet **Credentials** → **Set password**
2. Production : **Temporary = ON** (changement à la 1ère connexion)
3. Dev / demo : **Temporary = OFF**

### Étape 4 — Assigner le rôle

1. Onglet **Role mapping** → **Assign role**
2. Sélectionner le rôle métier (ex. `SDT`)
3. Pour plusieurs rôles : répéter l'opération

### Étape 5 — (Recommandé) Ajouter au groupe

1. Onglet **Groups** → **Join group**
2. Choisir le groupe métier (ex. `SYREV / SDT`)

### Étape 6 — Vérifier l'accès

```bash
# Remplacer CLIENT, USERNAME, PASSWORD
curl -s -X POST "http://localhost:8284/realms/douanes/protocol/openid-connect/token" \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "grant_type=password" \
  -d "client_id=syspay-frontend" \
  -d "username=USERNAME" \
  -d "password=PASSWORD" | jq '.access_token' -r | \
  cut -d. -f2 | base64 -d 2>/dev/null | jq '.realm_access.roles'
```

---

## 8. Groupes Keycloak recommandés

Créer ces groupes dans **Groups** pour simplifier la gestion des rôles :

```
douanes (realm)
├── Direction
│   ├── Super Admin        → rôles: SUPER_ADMIN, ADMIN
│   ├── Admin              → rôle: ADMIN
│   ├── DIS                → rôle: DIS
│   ├── DG                 → rôle: DG
│   └── DGA                → rôle: DGA
├── SysPay
│   ├── Agents Douane      → rôle: DOUANE
│   ├── Contrôle Douane    → rôle: CHECK_DOUANE
│   ├── Suivi Douane       → rôle: SUIVI_DOUANE
│   ├── Agents GUCEG       → rôle: GUCEG
│   └── Suivi GUCEG        → rôle: SUIVI_GUCEG
├── SYREV
│   ├── SDT                → rôle: SDT
│   ├── Opérateurs         → rôle: OPERATOR
│   ├── Chefs Bureau Parc  → rôle: CHEF_BUREAU_PARC
│   ├── Chefs Livreurs     → rôle: CHEF_LIVREUR
│   ├── Livreurs           → rôle: LIVREUR
│   ├── Compagnies Transport → rôle: CKT
│   └── Chauffeurs         → rôles: CHAUFFEUR, DRIVER
└── Partenaires
    └── Déclarants         → rôle: DECLARANT
```

### Créer un groupe avec rôle (rappel)

1. **Groups** → **Create group** → nommer
2. Cliquer sur le groupe → **Role mapping** → **Assign role**
3. **Users** → [utilisateur] → **Groups** → **Join group**

---

## 9. Configuration applicative (guards et API)

### 9.1 Helper Angular — vérification multi-rôles

```typescript
import Keycloak from 'keycloak-js';
import { inject } from '@angular/core';
import { CanActivateFn } from '@angular/router';

export function roleGuard(...roles: string[]): CanActivateFn {
  return () => {
    const keycloak = inject(Keycloak);
    return roles.some((r) => keycloak.hasRealmRole(r));
  };
}
```

### 9.2 Routes SYREV par métier

```typescript
export const SYREV_ROUTES = [
  { path: 'admin',       canActivate: [authGuard, roleGuard('ADMIN', 'SUPER_ADMIN', 'DIS')] },
  { path: 'direction',   canActivate: [authGuard, roleGuard('DG', 'DGA', 'SUPER_ADMIN')] },
  { path: 'sdt',         canActivate: [authGuard, roleGuard('SDT', 'ADMIN', 'SUPER_ADMIN')] },
  { path: 'operateur',   canActivate: [authGuard, roleGuard('OPERATOR', 'ADMIN', 'SUPER_ADMIN')] },
  { path: 'bureau-parc', canActivate: [authGuard, roleGuard('CHEF_BUREAU_PARC', 'ADMIN', 'SUPER_ADMIN')] },
  { path: 'livreur',     canActivate: [authGuard, roleGuard('LIVREUR', 'CHEF_LIVREUR', 'ADMIN', 'SUPER_ADMIN')] },
  { path: 'ckt',         canActivate: [authGuard, roleGuard('CKT')] },
  { path: 'chauffeur',   canActivate: [authGuard, roleGuard('CHAUFFEUR', 'DRIVER')] },
];
```

### 9.3 Routes SysPay par métier

```typescript
export const SYSPAY_ROUTES = [
  { path: 'admin',     canActivate: [authGuard, roleGuard('ADMIN', 'SUPER_ADMIN', 'DIS')] },
  { path: 'direction', canActivate: [authGuard, roleGuard('DG', 'DGA', 'SUPER_ADMIN')] },
  { path: 'douane',    canActivate: [authGuard, roleGuard('DOUANE', 'CHECK_DOUANE', 'SUIVI_DOUANE', 'ADMIN', 'SUPER_ADMIN')] },
  { path: 'controle',  canActivate: [authGuard, roleGuard('CHECK_DOUANE', 'ADMIN', 'SUPER_ADMIN')] },
  { path: 'suivi',     canActivate: [authGuard, roleGuard('SUIVI_DOUANE', 'SUIVI_GUCEG', 'ADMIN', 'SUPER_ADMIN')] },
  { path: 'guceg',     canActivate: [authGuard, roleGuard('GUCEG', 'SUIVI_GUCEG', 'ADMIN', 'SUPER_ADMIN')] },
  { path: 'declarant', canActivate: [authGuard, roleGuard('DECLARANT')] },
];
```

### 9.4 Backend Spring Boot — règles par métier

```java
.authorizeHttpRequests(auth -> auth
    // Public
    .requestMatchers("/api/public/**").permitAll()

    // Direction
    .requestMatchers("/api/direction/**")
        .hasAnyRole("DG", "DGA", "SUPER_ADMIN")

    // Administration
    .requestMatchers("/api/admin/**")
        .hasAnyRole("ADMIN", "SUPER_ADMIN", "DIS")

    // SysPay — Douane
    .requestMatchers("/api/douane/**")
        .hasAnyRole("DOUANE", "CHECK_DOUANE", "SUIVI_DOUANE", "ADMIN", "SUPER_ADMIN")

    // SysPay — GUCEG
    .requestMatchers("/api/guceg/**")
        .hasAnyRole("GUCEG", "SUIVI_GUCEG", "ADMIN", "SUPER_ADMIN")

    // SysPay — Déclarant
    .requestMatchers("/api/declarant/**")
        .hasAnyRole("DECLARANT", "ADMIN", "SUPER_ADMIN")

    // SYREV — SDT
    .requestMatchers("/api/sdt/**")
        .hasAnyRole("SDT", "ADMIN", "SUPER_ADMIN")

    // SYREV — Transport
    .requestMatchers("/api/ckt/**")
        .hasAnyRole("CKT", "ADMIN", "SUPER_ADMIN")

    .requestMatchers("/api/chauffeur/**")
        .hasAnyRole("CHAUFFEUR", "DRIVER", "ADMIN", "SUPER_ADMIN")

    .anyRequest().authenticated()
)
```

### 9.5 Ajouter un utilisateur dans le fichier realm (import)

Exemple à ajouter dans [`realm-config/realm-douanes.json`](../realm-config/realm-douanes.json) :

```json
{
  "username": "agent.guceg",
  "enabled": true,
  "emailVerified": true,
  "firstName": "Agent",
  "lastName": "GUCEG",
  "email": "agent.guceg@dgd.gov.gn",
  "credentials": [
    {
      "type": "password",
      "value": "Guceg@123",
      "temporary": true
    }
  ],
  "realmRoles": ["GUCEG"]
}
```

Puis réimporter : `docker compose down -v && docker compose up -d`

---

## 10. Comptes de démonstration

| Username | Mot de passe | Rôles | Métier simulé | Application |
|----------|--------------|-------|---------------|-------------|
| `admin.dgd` | `Admin@123` | SUPER_ADMIN, ADMIN | Super admin | SYREV + SysPay |
| `sdt.demo` | `Sdt@1234` | SDT | Service des transports | SYREV |
| `douane.demo` | `Douane@123` | DOUANE, SUIVI_DOUANE | Agent douane | SYREV + SysPay |
| `livreur.demo` | `Livreur@123` | LIVREUR | Livreur | SYREV |

### Tester l'accès par métier

```bash
# Agent douane → SysPay
curl -s -X POST "http://localhost:8284/realms/douanes/protocol/openid-connect/token" \
  -d "grant_type=password" -d "client_id=syspay-frontend" \
  -d "username=douane.demo" -d "password=Douane@123" | jq -r '.access_token'

# SDT → SYREV
curl -s -X POST "http://localhost:8284/realms/douanes/protocol/openid-connect/token" \
  -d "grant_type=password" -d "client_id=syrev-app" \
  -d "username=sdt.demo" -d "password=Sdt@1234" | jq -r '.access_token'

# Livreur → SYREV
curl -s -X POST "http://localhost:8284/realms/douanes/protocol/openid-connect/token" \
  -d "grant_type=password" -d "client_id=syrev-app" \
  -d "username=livreur.demo" -d "password=Livreur@123" | jq -r '.access_token'

# Admin → les deux
curl -s -X POST "http://localhost:8284/realms/douanes/protocol/openid-connect/token" \
  -d "grant_type=password" -d "client_id=syrev-app" \
  -d "username=admin.dgd" -d "password=Admin@123" | jq -r '.access_token'
```

---

## Aide-mémoire rapide

| Besoin | Action Keycloak |
|--------|-----------------|
| Nouvel agent douane SysPay | User + rôle `DOUANE` + groupe `SysPay / Agents Douane` |
| Nouveau livreur SYREV | User + rôle `LIVREUR` + groupe `SYREV / Livreurs` |
| Nouveau chauffeur SYREV | User + rôle `CHAUFFEUR` + groupe `SYREV / Chauffeurs` |
| Nouveau déclarant | User + rôle `DECLARANT` + groupe `Partenaires / Déclarants` |
| Accès total | Rôle `SUPER_ADMIN` |
| Agent avec 2 métiers | Assigner les 2 rôles (ex. `DOUANE` + `CHECK_DOUANE`) |
| Retirer un accès | Users → Role mapping → Unassign role |

---

## Voir aussi

- [Guide admin Keycloak — créer rôles, users, groupes](./GUIDE_ADMIN_KEYCLOAK.md)
- [Intégration SYREV](./INTEGRATION_KEYCLOAK.md)
- [Intégration SysPay](./INTEGRATION_SYSPAY.md)
- Fichier realm : [`realm-config/realm-douanes.json`](../realm-config/realm-douanes.json)
