# Portail DGD — Douanes Guinée

Portail Angular unifié pour la Direction Générale des Douanes. **Point d'entrée unique** : les utilisateurs se connectent ici avant d'accéder à SYREV (4200) ou SysPay (4201).

## Architecture d'accès

```
Utilisateur → Portail :4202 (login Keycloak)
                  ↓ clic SYREV
            SYREV :4200?from=portal (SSO, pas de re-login)
```

- Accès direct à `http://localhost:4200` → SYREV redirige vers le portail
- Modèles d'intégration SYREV : [`../templates/syrev/`](../templates/syrev/)

## Fonctionnalités

- Authentification Keycloak (realm `douanes`, client `dgd-portal`)
- SSO — identité unique partagée avec SYREV et SysPay
- Tableau de bord avec applications autorisées / restreintes
- Affichage des rôles et permissions de l'utilisateur
- Page profil avec détails du compte

## Prérequis

- Node.js 18+
- Keycloak démarré (`docker compose up -d` à la racine du projet)

## Démarrage

```bash
# 1. Keycloak (depuis la racine docker-keycloak)
docker compose down -v && docker compose up -d   # réimport si nouveau client

# 2. Portail
cd portal-dgd
npm install
npm start
```

Ouvrir : **http://localhost:4202**

## Comptes de test

| Utilisateur | Mot de passe | Applications visibles |
|-------------|--------------|------------------------|
| `admin.dgd` | `Admin@123` | SYREV, SysPay, Admin IAM |
| `sdt.demo` | `Sdt@1234` | SYREV uniquement |
| `douane.demo` | `Douane@123` | SYREV + SysPay |
| `livreur.demo` | `Livreur@123` | SYREV uniquement |

## Configuration Keycloak

| Paramètre | Valeur |
|-----------|--------|
| URL | `http://localhost:8284` |
| Realm | `douanes` |
| Client ID | `dgd-portal` |
| Port | `4202` |

## Structure

```
src/app/
├── core/
│   ├── auth/          # AuthService, guards
│   ├── config/        # Liste des applications et rôles requis
│   └── models/
├── layout/header/
├── pages/
│   ├── dashboard/     # Accueil — cartes applications
│   ├── profile/       # Profil utilisateur
│   └── unauthorized/
└── shared/components/
```

## Ajouter une application

Éditer `src/app/core/config/applications.config.ts` :

```typescript
{
  id: 'mon-app',
  name: 'Mon App',
  description: 'Description',
  url: 'http://localhost:4203',
  icon: 'admin',
  accent: '#1a5276',
  category: 'metier',
  roles: ['MON_ROLE', 'ADMIN', 'SUPER_ADMIN'],
  external: true,
}
```

Puis ajouter le client correspondant dans `realm-config/realm-douanes.json`.

## Voir aussi

- [Configuration par métier](../docs/CONFIGURATION_METIERS.md)
- [Intégration Keycloak](../docs/INTEGRATION_KEYCLOAK.md)
