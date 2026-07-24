# Guide pas à pas — Administration Keycloak (realm `douanes`)

Ce guide explique **étape par étape** comment créer un **rôle**, un **utilisateur**, un **groupe** et un **client** dans Keycloak, dans le contexte du projet SYREV.

> **Prérequis :** Keycloak démarré avec `docker compose up -d`  
> **Version :** Keycloak 24.0.5  
> **Realm unique :** `douanes` — identité partagée pour SYREV, SysPay et futures applications DGD

---

## Sommaire

1. [Accéder à la console d'administration](#1-accéder-à-la-console-dadministration)
2. [Créer un rôle](#2-créer-un-rôle)
3. [Créer un utilisateur](#3-créer-un-utilisateur)
4. [Créer un groupe](#4-créer-un-groupe)
5. [Créer un client](#5-créer-un-client)
6. [Scénario complet (exemple SYREV)](#6-scénario-complet-exemple-syrev)
7. [Vérifier que tout fonctionne](#7-vérifier-que-tout-fonctionne)
8. [Exporter / sauvegarder la configuration](#8-exporter--sauvegarder-la-configuration)

---

## 1. Accéder à la console d'administration

### Étape 1.1 — Démarrer Keycloak

```bash
cd docker-keycloak
docker compose up -d
```

Attendre que le service soit prêt (~1 min) :

```bash
curl http://localhost:8284/health/ready
```

### Étape 1.2 — Ouvrir la console admin

1. Ouvrir un navigateur
2. Aller sur : **http://localhost:8284/admin**
3. Se connecter avec :
   - **Username :** `admin`
   - **Password :** `admin`

> Ces identifiants concernent le realm **`master`** (administration Keycloak). Ce n'est **pas** un compte utilisateur de l'application SYREV.

### Étape 1.3 — Sélectionner le realm `douanes`

1. En haut à gauche, cliquer sur le menu déroulant du realm (par défaut : **`master`**)
2. Cliquer sur **`douanes`** dans la liste

```
┌─────────────────────────────────────────┐
│  [ master ▼ ]  ← cliquer ici            │
│    ├─ master                            │
│    └─ douanes   ← sélectionner          │
└─────────────────────────────────────────┘
```

Toutes les opérations suivantes se font **dans le realm `douanes`**.

---

## 2. Créer un rôle

Les rôles contrôlent les droits d'accès. Dans SYREV, les rôles métier (`ADMIN`, `DOUANE`, `SDT`, etc.) sont des **rôles realm** (visibles dans le JWT sous `realm_access.roles`).

### 2.1 — Rôle realm (recommandé pour SYREV)

#### Étape 2.1.1 — Ouvrir la section Rôles

1. Menu gauche → **Realm roles**
2. Cliquer sur le bouton **Create role** (en haut à droite)

#### Étape 2.1.2 — Renseigner le rôle

| Champ | Exemple | Description |
|-------|---------|-------------|
| **Role name** | `DOUANE` | Nom technique (MAJUSCULES, sans espace) |
| **Description** | `Agent douane` | Description lisible (optionnel) |

3. Cliquer sur **Save**

#### Étape 2.1.3 — Vérifier

Le rôle apparaît dans la liste **Realm roles**.

---

### 2.2 — Rôle client (optionnel)

Utiliser un rôle **client** uniquement si le droit est spécifique à une application (ex. `syrev-app:manage-reports`).

#### Étape 2.2.1 — Accéder aux rôles du client

1. Menu gauche → **Clients**
2. Cliquer sur le client cible (ex. `syrev-app`)
3. Onglet **Roles**
4. Cliquer sur **Create role**

#### Étape 2.2.2 — Renseigner et enregistrer

| Champ | Exemple |
|-------|---------|
| **Role name** | `manage-reports` |
| **Description** | `Gestion des rapports` |

5. Cliquer sur **Save**

> Les rôles client apparaissent dans le JWT sous `resource_access.syrev-app.roles`.

---

## 3. Créer un utilisateur

### Étape 3.1 — Créer le compte

1. Menu gauche → **Users**
2. Cliquer sur **Add user** (ou **Create new user**)
3. Remplir le formulaire :

| Champ | Exemple | Obligatoire |
|-------|---------|-------------|
| **Username** | `douane.demo` | Oui |
| **Email** | `douane@syrev.local` | Recommandé |
| **First name** | `Agent` | Recommandé |
| **Last name** | `Douane` | Recommandé |
| **Email verified** | ON | Recommandé |
| **Enabled** | ON | Oui |

4. Cliquer sur **Create**

---

### Étape 3.2 — Définir le mot de passe

1. Sur la fiche de l'utilisateur, aller à l'onglet **Credentials**
2. Cliquer sur **Set password**
3. Renseigner :

| Champ | Exemple |
|-------|---------|
| **Password** | `Douane@123` |
| **Password confirmation** | `Douane@123` |
| **Temporary** | OFF (dev) / ON (prod) |

4. Cliquer sur **Save**
5. Confirmer dans la boîte de dialogue si demandé

> Si **Temporary = ON**, l'utilisateur devra changer son mot de passe à la première connexion.
> Keycloak ajoute automatiquement l'action requise **UPDATE_PASSWORD**.

**Flux à la première connexion :**

1. L'utilisateur saisit son mot de passe temporaire sur la page login DGD
2. Keycloak affiche la page **Mise à jour du mot de passe** (thème DGD)
3. L'utilisateur définit un mot de passe personnel conforme à la politique du realm
4. Redirection automatique vers l'application (portail, SYREV ou SysPay)

**Politique mot de passe (realm `douanes`) :** 8 caractères min., majuscule, minuscule, chiffre, caractère spécial.

**Réinitialiser les comptes démo** (mot de passe temporaire) :

```bash
./scripts/reset-demo-passwords.sh
```

---

### Étape 3.3 — Assigner un rôle realm à l'utilisateur

1. Onglet **Role mapping**
2. Cliquer sur **Assign role**
3. Filtrer ou chercher le rôle (ex. `DOUANE`)
4. Cocher le rôle souhaité
5. Cliquer sur **Assign**

```
Utilisateur: douane.demo
    └── Role mapping
            └── DOUANE  ✓
```

---

### Étape 3.4 — (Optionnel) Assigner un rôle client

1. Onglet **Role mapping** → **Assign role**
2. Changer le filtre de **Filter by realm roles** vers **Filter by clients**
3. Sélectionner le client (ex. `syrev-app`)
4. Cocher le rôle client
5. Cliquer sur **Assign**

---

## 4. Créer un groupe

Les groupes permettent d'organiser les utilisateurs et de leur attribuer des rôles **en masse**.

Exemple : le groupe `Agents Douane` regroupe tous les agents avec le rôle `DOUANE`.

### Étape 4.1 — Créer le groupe

1. Menu gauche → **Groups**
2. Cliquer sur **Create group**
3. Renseigner :

| Champ | Exemple |
|-------|---------|
| **Name** | `Agents Douane` |

4. Cliquer sur **Create**

---

### Étape 4.2 — Assigner des rôles au groupe

1. Cliquer sur le groupe créé (`Agents Douane`)
2. Onglet **Role mapping**
3. Cliquer sur **Assign role**
4. Sélectionner le rôle realm (ex. `DOUANE`)
5. Cliquer sur **Assign**

> Tout utilisateur ajouté à ce groupe héritera automatiquement du rôle `DOUANE`.

---

### Étape 4.3 — Ajouter un utilisateur au groupe

**Méthode A — depuis l'utilisateur (recommandée)**

1. Menu gauche → **Users**
2. Cliquer sur l'utilisateur (ex. `douane.demo`)
3. Onglet **Groups**
4. Cliquer sur **Join group**
5. Sélectionner `Agents Douane`
6. Cliquer sur **Join**

**Méthode B — depuis le groupe**

1. Menu gauche → **Groups** → `Agents Douane`
2. Onglet **Members**
3. Cliquer sur **Add member**
4. Sélectionner l'utilisateur
5. Confirmer

---

### Étape 4.4 — (Optionnel) Créer des sous-groupes

1. Menu **Groups** → sélectionner un groupe parent
2. Onglet **Child groups**
3. Cliquer sur **Create group**
4. Nommer le sous-groupe (ex. `Douane — Conakry`)

Les rôles du groupe parent peuvent être hérités par les sous-groupes selon la configuration.

---

## 5. Créer un client

Un **client** représente une application qui s'authentifie via Keycloak (frontend, backend, mobile, etc.).

---

### 5.1 — Client Frontend SPA (comme `syrev-app`)

Pour une application Angular/React/Vue sans secret côté navigateur.

#### Étape 5.1.1 — Créer le client

1. Menu gauche → **Clients**
2. Cliquer sur **Create client**

**General settings**

| Champ | Valeur |
|-------|--------|
| **Client type** | OpenID Connect |
| **Client ID** | `mon-app-frontend` |

3. Cliquer sur **Next**

**Capability config**

| Option | Valeur |
|--------|--------|
| **Client authentication** | OFF (client public) |
| **Authorization** | OFF |
| **Authentication flow** | Cocher **Standard flow** |
| | Cocher **Direct access grants** (dev uniquement) |
| | Décocher **Implicit flow** |

4. Cliquer sur **Next**

**Login settings**

| Champ | Valeur exemple |
|-------|----------------|
| **Root URL** | `http://localhost:4200` |
| **Home URL** | `http://localhost:4200` |
| **Valid redirect URIs** | `http://localhost:4200/*` |
| **Valid post logout redirect URIs** | `http://localhost:4200/*` |
| **Web origins** | `http://localhost:4200` |

5. Cliquer sur **Save**

#### Étape 5.1.2 — Activer PKCE (recommandé)

1. Onglet **Advanced**
2. Section **Advanced settings**
3. **Proof Key for Code Exchange Code Challenge Method** → `S256`
4. Cliquer sur **Save**

#### Étape 5.1.3 — Vérifier les scopes

1. Onglet **Client scopes**
2. Vérifier que les scopes par défaut incluent : `profile`, `email`, `roles`

---

### 5.2 — Client Backend API (comme `syrev-backend`)

Pour une API qui **valide** les JWT sans login utilisateur (resource server).

#### Étape 5.2.1 — Créer le client

1. Menu gauche → **Clients** → **Create client**

**General settings**

| Champ | Valeur |
|-------|--------|
| **Client type** | OpenID Connect |
| **Client ID** | `mon-backend-api` |

2. Cliquer sur **Next**

**Capability config**

| Option | Valeur |
|--------|--------|
| **Client authentication** | ON (client confidentiel) |
| **Authorization** | OFF |
| **Authentication flow** | Tout décocher sauf si service account nécessaire |
| **Service accounts roles** | ON (optionnel, M2M) |

3. Cliquer sur **Next** → **Save**

#### Étape 5.2.2 — Configurer en Bearer-only

1. Onglet **Settings**
2. Activer **Bearer only** : ON
3. Cliquer sur **Save**

> Un client Bearer-only ne participe pas au flux de login. Il sert uniquement à identifier l'API et éventuellement à gérer des rôles client.

#### Étape 5.2.3 — Récupérer le secret (si client confidentiel)

1. Onglet **Credentials**
2. Copier le **Client secret** (utile pour service account, pas pour validation JWT côté API)

---

### 5.3 — Client mobile / autre origine

Si l'application tourne sur une autre URL ou un schéma custom :

1. Adapter **Valid redirect URIs** :
   - Web : `https://app.syrev.gn/*`
   - Mobile : `myapp://callback`
2. Adapter **Web origins** :
   - Web : `https://app.syrev.gn`
   - Mobile : souvent `+` ou l'origine exacte

---

## 6. Scénario complet (exemple SYREV)

Objectif : créer un agent douane complet avec groupe, rôle et accès application.

### Récapitulatif des étapes

```
1. Créer le rôle realm     → DOUANE
2. Créer le groupe          → Agents Douane
3. Assigner DOUANE au groupe
4. Créer l'utilisateur      → douane.demo
5. Définir le mot de passe  → Douane@123
6. Ajouter l'utilisateur au groupe Agents Douane
7. (Auto) L'utilisateur hérite du rôle DOUANE
```

### Détail rapide

| # | Action | Menu | Résultat |
|---|--------|------|----------|
| 1 | Create role | Realm roles | Rôle `DOUANE` |
| 2 | Create group | Groups | Groupe `Agents Douane` |
| 3 | Assign role → DOUANE | Groups → Role mapping | Groupe a le rôle |
| 4 | Add user | Users | `douane.demo` |
| 5 | Set password | Users → Credentials | Mot de passe défini |
| 6 | Join group | Users → Groups | Membre de `Agents Douane` |

### Connexion application

| Paramètre | Valeur |
|-----------|--------|
| URL Keycloak | `http://localhost:8284` |
| Realm | `douanes` |
| Client | `syrev-app` |
| Username | `douane.demo` |
| Password | `Douane@123` |

---

## 7. Vérifier que tout fonctionne

### 7.1 — Vérifier les rôles de l'utilisateur

1. **Users** → `douane.demo` → onglet **Role mapping**
2. Vérifier que `DOUANE` apparaît (directement ou via le groupe `Agents Douane`)

### 7.2 — Obtenir un token JWT (test)

```bash
curl -s -X POST "http://localhost:8284/realms/douanes/protocol/openid-connect/token" \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "grant_type=password" \
  -d "client_id=syrev-app" \
  -d "username=douane.demo" \
  -d "password=Douane@123" \
  -d "scope=openid profile email" | jq -r '.access_token'
```

### 7.3 — Vérifier le rôle dans le token

```bash
TOKEN="<coller_le_access_token>"

echo "$TOKEN" | cut -d. -f2 | base64 -d 2>/dev/null | jq '.realm_access.roles'
```

Résultat attendu :

```json
[
  "DOUANE",
  "offline_access",
  "uma_authorization",
  "default-roles-douanes"
]
```

### 7.4 — Tester la connexion via l'interface Keycloak

1. Ouvrir : http://localhost:8284/realms/douanes/account
2. Se connecter avec `douane.demo` / `Douane@123`
3. Vérifier que le profil s'affiche correctement

---

## 8. Exporter / sauvegarder la configuration

Pour versionner la configuration (comme `realm-config/realm-douanes.json`) :

### Méthode console (export partiel)

1. Menu gauche → **Realm settings**
2. Onglet **Action** (ou menu **Partial export** selon version)
3. Cocher : **Export groups and roles**, **Export clients**, **Export users**
4. Cliquer sur **Export**

### Méthode CLI (export complet, recommandé)

```bash
docker exec -it syrev-keycloak /opt/keycloak/bin/kc.sh export \
  --dir /tmp/export \
  --realm douanes \
  --users realm_file

docker cp syrev-keycloak:/tmp/export/douanes-realm.json ./realm-config/realm-douanes.json
```

> Après export, relancer `docker compose down -v && docker compose up -d` pour tester la réimportation.

---

## Aide-mémoire — Où trouver quoi ?

| Je veux… | Menu Keycloak |
|----------|---------------|
| Créer un rôle métier | **Realm roles** → Create role |
| Créer un rôle applicatif | **Clients** → [client] → **Roles** |
| Créer un utilisateur | **Users** → Add user |
| Définir un mot de passe | **Users** → [user] → **Credentials** |
| Assigner un rôle | **Users** → [user] → **Role mapping** |
| Créer un groupe | **Groups** → Create group |
| Donner un rôle à un groupe | **Groups** → [group] → **Role mapping** |
| Ajouter un user à un groupe | **Users** → [user] → **Groups** → Join group |
| Créer une application | **Clients** → Create client |
| Configurer redirect URLs | **Clients** → [client] → **Settings** |

---

## Erreurs fréquentes

| Problème | Cause | Solution |
|----------|-------|----------|
| Rôle absent du JWT | Rôle client au lieu de realm role | Utiliser un **realm role** ou vérifier le mapper `roles` |
| Utilisateur ne peut pas se connecter | Compte désactivé | Vérifier **Enabled = ON** dans Users |
| Mot de passe refusé | Mot de passe temporaire | Réinitialiser dans **Credentials** ou changer via l'UI |
| `Invalid redirect URI` | URL non autorisée | Ajouter l'URL dans **Valid redirect URIs** du client |
| Modifications dans `master` | Mauvais realm sélectionné | Basculer sur le realm **`douanes`** |
| Rôle de groupe non appliqué | Utilisateur pas dans le groupe | **Users** → **Groups** → Join group |

---

## Voir aussi

- [Configuration par métier](./CONFIGURATION_METIERS.md)
- [Intégration SysPay](./INTEGRATION_SYSPAY.md)
- [Intégration Keycloak dans les applications (SYREV)](./INTEGRATION_KEYCLOAK.md)
- Fichier realm : [`realm-config/realm-douanes.json`](../realm-config/realm-douanes.json)
