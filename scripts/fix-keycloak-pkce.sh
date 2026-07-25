#!/usr/bin/env bash
# Désactive l'obligation PKCE sur les clients SPA publics.
# Nécessaire en HTTP (192.168.x.x) : pas de Web Crypto → le frontend n'envoie pas de code_challenge.
# L'import realm (--import-realm) ne met pas à jour une base Keycloak déjà initialisée.
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

ENV_FILE="${1:-.env.test}"
set -a
# shellcheck disable=SC1090
source "$ENV_FILE"
set +a

PROJECT="${COMPOSE_PROJECT_NAME:-douanes-test}"
REALM="${KEYCLOAK_REALM:-douanes}"
KCADM="/opt/keycloak/bin/kcadm.sh"
ADMIN_USER="${KEYCLOAK_ADMIN:-admin}"
ADMIN_PASSWORD="${KEYCLOAK_ADMIN_PASSWORD:-admin}"

KEYCLOAK_CID="$(docker compose --env-file "$ENV_FILE" ps -q keycloak 2>/dev/null | head -1 || true)"
if [[ -z "$KEYCLOAK_CID" ]]; then
  echo "⚠  Conteneur Keycloak absent — skip fix PKCE"
  exit 0
fi

echo "▶ Keycloak : désactivation PKCE obligatoire (clients SPA HTTP)"

ready=false
for _ in $(seq 1 45); do
  if docker exec "$KEYCLOAK_CID" sh -c "exec 3<>/dev/tcp/127.0.0.1/8080" 2>/dev/null; then
    ready=true
    break
  fi
  sleep 2
done
if [[ "$ready" != true ]]; then
  echo "  ✗ Keycloak non prêt — relancez : ./scripts/fix-keycloak-pkce.sh $ENV_FILE"
  exit 1
fi

docker exec "$KEYCLOAK_CID" "$KCADM" config credentials \
  --server http://localhost:8080 \
  --realm master \
  --user "$ADMIN_USER" \
  --password "$ADMIN_PASSWORD" >/dev/null

disable_pkce_for_client() {
  local client_id="$1"
  local uuid method

  uuid="$(docker exec "$KEYCLOAK_CID" "$KCADM" get clients -r "$REALM" \
    -q "clientId=$client_id" --fields id --format csv --noquotes 2>/dev/null | tail -1 || true)"
  if [[ -z "$uuid" || "$uuid" == "id" ]]; then
    echo "  ⚠ Client $client_id introuvable dans le realm $REALM"
    return 0
  fi

  if command -v jq >/dev/null 2>&1; then
    local payload
    payload="$(docker exec "$KEYCLOAK_CID" "$KCADM" get "clients/$uuid" -r "$REALM" \
      | jq 'if .attributes then .attributes |= del(.["pkce.code.challenge.method"]) else . end')"
    printf '%s' "$payload" | docker exec -i "$KEYCLOAK_CID" "$KCADM" update "clients/$uuid" -r "$REALM" -f - >/dev/null
  else
    docker exec "$KEYCLOAK_CID" "$KCADM" update "clients/$uuid" -r "$REALM" \
      -s 'attributes.pkce.code.challenge.method=' >/dev/null 2>&1 || true
  fi

  method="$(docker exec "$KEYCLOAK_CID" "$KCADM" get "clients/$uuid" -r "$REALM" \
    --fields 'attributes.pkce.code.challenge.method' --format csv --noquotes 2>/dev/null | tail -1 || true)"
  if [[ -n "$method" && "$method" != "attributes.pkce.code.challenge.method" ]]; then
    echo "  ✗ $client_id : PKCE encore imposé ($method)"
    return 1
  fi
  echo "  ✓ $client_id : PKCE optionnel (compatible HTTP sans Web Crypto)"
}

failed=0
for client in dgd-portal syrev-app syspay-frontend; do
  disable_pkce_for_client "$client" || failed=1
done

if [[ "$failed" -ne 0 ]]; then
  echo "  → Installez jq sur le serveur ou réimportez le realm : docker compose down -v"
  exit 1
fi

echo "✓ Configuration Keycloak PKCE appliquée ($PROJECT / $REALM)"
