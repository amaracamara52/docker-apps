#!/usr/bin/env bash
# Applique la configuration "accès via portail" sur les clients SYREV et SysPay.
set -euo pipefail

CONTAINER="${KEYCLOAK_CONTAINER:-syrev-keycloak}"
REALM="${KEYCLOAK_REALM:-douanes}"
KCADM="/opt/keycloak/bin/kcadm.sh"
PORTAL_URL="http://localhost:4202"

echo "→ Connexion admin Keycloak..."
docker exec "$CONTAINER" "$KCADM" config credentials \
  --server http://localhost:8080 \
  --realm master \
  --user "${KEYCLOAK_ADMIN:-admin}" \
  --password "${KEYCLOAK_ADMIN_PASSWORD:-admin}" >/dev/null

apply_portal_client() {
  local client_id="$1"
  local app_url="$2"
  local client_uuid
  client_uuid=$(docker exec "$CONTAINER" "$KCADM" get clients -r "$REALM" \
    -q "clientId=$client_id" --fields id --format csv --noquotes | tail -1)

  echo "→ Client $client_id : accès via portail"
  docker exec "$CONTAINER" "$KCADM" update "clients/$client_uuid" -r "$REALM" \
    -s directAccessGrantsEnabled=false \
    -s "webOrigins=[\"$app_url\",\"$PORTAL_URL\",\"+\"]"
}

apply_portal_client "syrev-app" "http://localhost:4200"
apply_portal_client "syspay-frontend" "http://localhost:4201"

echo "✓ Clients SYREV et SysPay configurés (directAccessGrants=false, webOrigins portail)."
echo "  Pour réimporter les attributs realm complets : docker compose down -v && docker compose up -d"
