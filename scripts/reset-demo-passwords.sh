#!/usr/bin/env bash
# Réinitialise les mots de passe temporaires des comptes démo du realm douanes.
# À exécuter après un import ou pour forcer le changement de mot de passe à la 1ère connexion.
set -euo pipefail

CONTAINER="${KEYCLOAK_CONTAINER:-syrev-keycloak}"
REALM="${KEYCLOAK_REALM:-douanes}"
KCADM="/opt/keycloak/bin/kcadm.sh"

echo "→ Connexion admin Keycloak..."
docker exec "$CONTAINER" "$KCADM" config credentials \
  --server http://localhost:8080 \
  --realm master \
  --user "${KEYCLOAK_ADMIN:-admin}" \
  --password "${KEYCLOAK_ADMIN_PASSWORD:-admin}" >/dev/null

reset_temp_password() {
  local username="$1"
  local password="$2"
  echo "→ $username : mot de passe temporaire + action UPDATE_PASSWORD"
  docker exec "$CONTAINER" "$KCADM" set-password \
    -r "$REALM" \
    --username "$username" \
    --new-password "$password" \
    --temporary
}

reset_temp_password "sdt.demo" "Sdt@1234"
reset_temp_password "douane.demo" "Douane@123"
reset_temp_password "livreur.demo" "Livreur@123"

echo "✓ Comptes démo prêts — changement de mot de passe requis à la première connexion."
