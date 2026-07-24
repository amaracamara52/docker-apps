# Thème login DGD — Keycloak

Thème personnalisé pour la page d'authentification de la Direction Générale des Douanes.

## Contenu

- Logo et en-tête institutionnel (République de Guinée / DGD)
- Bande tricolore Guinée (rouge · or · vert)
- Formulaire modernisé (champs, bouton doré)
- Messages en français
- Fond navy dégradé

## Application

Le thème est monté via Docker :

```yaml
- ./keycloak/themes:/opt/keycloak/themes:ro
```

Realm `douanes` : `"loginTheme": "dgd"`

## Activer manuellement (sans réimport)

1. http://localhost:8284/admin → realm **douanes**
2. **Realm settings** → onglet **Themes**
3. **Login theme** → `dgd`
4. **Save**

Ou via CLI :

```bash
docker exec syrev-keycloak /opt/keycloak/bin/kcadm.sh config credentials \
  --server http://localhost:8284 --realm master --user admin --password admin

docker exec syrev-keycloak /opt/keycloak/bin/kcadm.sh update realms/douanes -s loginTheme=dgd
```

## Tester

Ouvrir le portail http://localhost:4202 — la page Keycloak s'affiche avec le thème DGD.

## Personnaliser

| Fichier | Rôle |
|---------|------|
| `login/login.ftl` | Structure HTML (logo, titres) |
| `login/login-update-password.ftl` | Changement de mot de passe (1ère connexion) |
| `login/info.ftl` | Page d'action requise |
| `login/password-commons.ftl` | Options communes (déconnexion autres sessions) |
| `login/resources/js/passwordVisibility.js` | Afficher / masquer le mot de passe |
| `login/resources/css/login.css` | Styles |
| `login/messages/messages_fr.properties` | Libellés français |
| `login/theme.properties` | Configuration thème |
