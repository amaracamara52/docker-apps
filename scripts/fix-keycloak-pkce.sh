#!/usr/bin/env bash
# Corrige Keycloak pour HTTP recette (192.168.x.x) :
# - PKCE optionnel sur les clients SPA (pas de Web Crypto en HTTP)
# - SSL/HTTPS non requis au niveau realm
# L'import realm ne met pas à jour une base Keycloak déjà initialisée.
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

ENV_FILE="${1:-.env.test}"
set -a
# shellcheck disable=SC1090
source "$ENV_FILE"
set +a

REALM="${KEYCLOAK_REALM:-douanes}"
KCADM="/opt/keycloak/bin/kcadm.sh"
ADMIN_USER="${KEYCLOAK_ADMIN:-admin}"
ADMIN_PASSWORD="${KEYCLOAK_ADMIN_PASSWORD:-admin}"
GATEWAY_PORT="${GATEWAY_PORT:-8284}"
REDIRECT_URI="${PORTAL_PUBLIC_URL:-http://127.0.0.1:${GATEWAY_PORT}/}"

KEYCLOAK_CID="$(docker compose --env-file "$ENV_FILE" ps -q keycloak 2>/dev/null | head -1 || true)"
if [[ -z "$KEYCLOAK_CID" ]]; then
  echo "✗ Conteneur Keycloak absent"
  exit 1
fi

if ! command -v python3 >/dev/null 2>&1; then
  echo "✗ python3 requis sur le serveur (apt install python3)"
  exit 1
fi

echo "▶ Keycloak : configuration HTTP recette (PKCE optionnel, SSL désactivé)"

ready=false
for _ in $(seq 1 45); do
  if docker exec "$KEYCLOAK_CID" sh -c "exec 3<>/dev/tcp/127.0.0.1/8080" 2>/dev/null; then
    ready=true
    break
  fi
  sleep 2
done
if [[ "$ready" != true ]]; then
  echo "✗ Keycloak non prêt"
  exit 1
fi

docker exec "$KEYCLOAK_CID" "$KCADM" config credentials \
  --server http://localhost:8080 \
  --realm master \
  --user "$ADMIN_USER" \
  --password "$ADMIN_PASSWORD" >/dev/null

kc_get() {
  docker exec "$KEYCLOAK_CID" "$KCADM" get "$1" -r "$REALM" 2>/dev/null
}

strip_pkce_attribute() {
  python3 -c '
import json, sys
data = json.load(sys.stdin)
attrs = data.get("attributes")
if isinstance(attrs, dict):
    attrs.pop("pkce.code.challenge.method", None)
    if attrs:
        data["attributes"] = attrs
    else:
        data.pop("attributes", None)
json.dump(data, sys.stdout)
'
}

disable_pkce_for_client() {
  local client_id="$1"
  local uuid pkce_value

  uuid="$(docker exec "$KEYCLOAK_CID" "$KCADM" get clients -r "$REALM" \
    -q "clientId=$client_id" --fields id --format csv --noquotes 2>/dev/null | tail -1 || true)"
  if [[ -z "$uuid" || "$uuid" == "id" ]]; then
    echo "  ⚠ Client $client_id introuvable"
    return 0
  fi

  kc_get "clients/$uuid" | strip_pkce_attribute \
    | docker exec -i "$KEYCLOAK_CID" "$KCADM" update "clients/$uuid" -r "$REALM" -f - >/dev/null

  pkce_value="$(docker exec "$KEYCLOAK_CID" "$KCADM" get "clients/$uuid" -r "$REALM" 2>/dev/null \
    | python3 -c 'import json,sys; d=json.load(sys.stdin); print((d.get("attributes") or {}).get("pkce.code.challenge.method",""))' \
    || true)"
  if [[ -n "$pkce_value" ]]; then
    echo "  ✗ $client_id : PKCE toujours imposé ($pkce_value)"
    return 1
  fi
  echo "  ✓ $client_id : PKCE optionnel"
}

echo "  → Clients SPA"
failed=0
for client in dgd-portal syrev-app syspay-frontend; do
  disable_pkce_for_client "$client" || failed=1
done

echo "  → Realm SSL (sslRequired=none)"
docker exec "$KEYCLOAK_CID" "$KCADM" update "realms/$REALM" -r master \
  -s sslRequired=none >/dev/null

ssl_required="$(docker exec "$KEYCLOAK_CID" "$KCADM" get "realms/$REALM" -r master \
  --fields sslRequired --format csv --noquotes 2>/dev/null | tail -1 || true)"
if [[ "$ssl_required" == "none" ]]; then
  echo "  ✓ Realm $REALM : HTTPS non requis"
else
  echo "  ⚠ sslRequired=$ssl_required (attendu: none)"
  failed=1
fi

echo "  → Client policies PKCE"
if policies_json="$(kc_get client-policies/policies 2>/dev/null)" && [[ -n "$policies_json" ]]; then
  cleaned="$(printf '%s' "$policies_json" | python3 -c '
import json, sys
try:
    data = json.load(sys.stdin)
except json.JSONDecodeError:
    sys.exit(0)
policies = data.get("policies") or []
changed = False
for policy in policies:
    executors = policy.get("executors") or []
    new_executors = [e for e in executors if e.get("executor") != "pkce-enforcer"]
    if len(new_executors) != len(executors):
        policy["executors"] = new_executors
        changed = True
if changed:
    json.dump(data, sys.stdout)
else:
    print("", end="")
' || true)"
  if [[ -n "$cleaned" ]]; then
    printf '%s' "$cleaned" | docker exec -i "$KEYCLOAK_CID" "$KCADM" update client-policies/policies -r "$REALM" -f - >/dev/null 2>&1 || true
    echo "  ✓ Exécuteur pkce-enforcer retiré des client policies"
  else
    echo "  ✓ Aucune client policy PKCE active"
  fi
else
  echo "  ✓ Client policies absentes ou non configurées"
fi

echo "  → Test authorization endpoint (sans PKCE)"
encoded_redirect="$(python3 -c "import urllib.parse; print(urllib.parse.quote('$REDIRECT_URI', safe=''))")"
auth_code="$(curl -s -o /dev/null -w '%{http_code}' --connect-timeout 5 \
  "http://127.0.0.1:${GATEWAY_PORT}/realms/${REALM}/protocol/openid-connect/auth?client_id=dgd-portal&redirect_uri=${encoded_redirect}&response_type=code&scope=openid&state=test" \
  2>/dev/null || echo "000")"
if [[ "$auth_code" == "200" || "$auth_code" == "302" ]]; then
  echo "  ✓ Auth endpoint OK (HTTP $auth_code — page login attendue)"
else
  echo "  ✗ Auth endpoint HTTP $auth_code (LOGIN_ERROR PKCE probable)"
  failed=1
fi

if [[ "$failed" -ne 0 ]]; then
  echo
  echo "✗ Correctif incomplet — dernier recours :"
  echo "  docker compose --env-file $ENV_FILE down"
  echo "  # Sauvegardez keycloak_test si besoin, puis recréez le realm :"
  echo "  docker compose --env-file $ENV_FILE up -d --force-recreate keycloak"
  exit 1
fi

echo "✓ Keycloak configuré pour HTTP recette ($REALM)"
