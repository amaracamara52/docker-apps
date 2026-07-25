#!/usr/bin/env bash
# Corrige Keycloak pour HTTP recette (192.168.x.x) :
# - Supprime PKCE obligatoire en base PostgreSQL (fiable) + kcadm (secours)
# - SSL/HTTPS non requis au niveau realm
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

ENV_FILE="${1:-.env.test}"
set -a
# shellcheck disable=SC1090
source "$ENV_FILE"
set +a

if [[ -f "$ROOT/.db_host_docker.resolved" ]]; then
  DB_HOST_DOCKER="$(tr -d '[:space:]' < "$ROOT/.db_host_docker.resolved")"
fi

REALM="${KEYCLOAK_REALM:-douanes}"
KCADM="/opt/keycloak/bin/kcadm.sh"
ADMIN_USER="${KEYCLOAK_ADMIN:-admin}"
ADMIN_PASSWORD="${KEYCLOAK_ADMIN_PASSWORD:-admin}"
GATEWAY_PORT="${GATEWAY_PORT:-8284}"
REDIRECT_URI="${PORTAL_PUBLIC_URL:-http://127.0.0.1:${GATEWAY_PORT}/}"
KEYCLOAK_DB_NAME="${KEYCLOAK_DB_NAME:-keycloak_test}"
DB_HOST_DOCKER="${DB_HOST_DOCKER:-${DB_HOST:-192.168.4.143}}"
DB_PORT="${DB_PORT:-5432}"
DB_ADMIN_USER="${DB_ADMIN_USER:-postgres}"
DB_ADMIN_PASSWORD="${DB_ADMIN_PASSWORD:-}"

KEYCLOAK_CID="$(docker compose --env-file "$ENV_FILE" ps -q keycloak 2>/dev/null | head -1 || true)"
if [[ -z "$KEYCLOAK_CID" ]]; then
  echo "✗ Conteneur Keycloak absent"
  exit 1
fi

echo "▶ Keycloak : configuration HTTP recette ($REALM)"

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

failed=0

echo "  → PostgreSQL : suppression PKCE obligatoire + sslRequired=none"
if [[ -n "$DB_ADMIN_PASSWORD" ]]; then
  if docker run --rm \
    --add-host=host.docker.internal:host-gateway \
    -e PGPASSWORD="$DB_ADMIN_PASSWORD" \
    postgres:16-alpine \
    psql -h "$DB_HOST_DOCKER" -p "$DB_PORT" -U "$DB_ADMIN_USER" -d "$KEYCLOAK_DB_NAME" -v ON_ERROR_STOP=1 <<SQL
DELETE FROM client_attributes ca
USING client c, realm r
WHERE ca.client_id = c.id
  AND c.client_id IN ('dgd-portal', 'syrev-app', 'syspay-frontend')
  AND c.realm_id = r.id
  AND r.name = '${REALM}'
  AND ca.name = 'pkce.code.challenge.method';

UPDATE realm SET ssl_required = 'none' WHERE name = '${REALM}';
SQL
  then
    echo "  ✓ Base $KEYCLOAK_DB_NAME mise à jour"
  else
    echo "  ⚠ Échec SQL direct — tentative kcadm"
    failed=1
  fi
else
  echo "  ⚠ DB_ADMIN_PASSWORD absent — skip SQL direct"
  failed=1
fi

docker exec "$KEYCLOAK_CID" "$KCADM" config credentials \
  --server http://localhost:8080 \
  --realm master \
  --user "$ADMIN_USER" \
  --password "$ADMIN_PASSWORD" >/dev/null 2>&1 || true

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

echo "  → kcadm : vérification clients SPA"
for client_id in dgd-portal syrev-app syspay-frontend; do
  uuid="$(docker exec "$KEYCLOAK_CID" "$KCADM" get clients -r "$REALM" \
    -q "clientId=$client_id" --fields id --format csv --noquotes 2>/dev/null | tail -1 || true)"
  if [[ -z "$uuid" || "$uuid" == "id" ]]; then
    echo "  ⚠ $client_id introuvable"
    continue
  fi

  pkce_before="$(docker exec "$KEYCLOAK_CID" "$KCADM" get "clients/$uuid" -r "$REALM" 2>/dev/null \
    | python3 -c 'import json,sys; d=json.load(sys.stdin); print((d.get("attributes") or {}).get("pkce.code.challenge.method",""))' 2>/dev/null || true)"

  if [[ -n "$pkce_before" ]]; then
    if docker exec "$KEYCLOAK_CID" "$KCADM" get "clients/$uuid" -r "$REALM" 2>/dev/null \
      | strip_pkce_attribute \
      | docker exec -i "$KEYCLOAK_CID" "$KCADM" update "clients/$uuid" -r "$REALM" -f - 2>/dev/null; then
      :
    else
      docker exec "$KEYCLOAK_CID" "$KCADM" update "clients/$uuid" -r "$REALM" \
        -s 'attributes.pkce.code.challenge.method=' 2>/dev/null || true
    fi
  fi

  pkce_after="$(docker exec "$KEYCLOAK_CID" "$KCADM" get "clients/$uuid" -r "$REALM" 2>/dev/null \
    | python3 -c 'import json,sys; d=json.load(sys.stdin); print((d.get("attributes") or {}).get("pkce.code.challenge.method",""))' 2>/dev/null || true)"

  if [[ -n "$pkce_after" ]]; then
    echo "  ✗ $client_id : PKCE encore imposé ($pkce_after)"
    failed=1
  else
    echo "  ✓ $client_id : PKCE optionnel"
  fi
done

docker exec "$KEYCLOAK_CID" "$KCADM" update "realms/$REALM" -s sslRequired=none 2>/dev/null || true

echo "  → Test authorization avec PKCE S256"
encoded_redirect="$(python3 -c "import urllib.parse; print(urllib.parse.quote('${REDIRECT_URI}', safe=''))")"
# Simule une requête avec code_challenge (comme le frontend avec polyfill)
verifier="test-verifier-012345678901234567890123456789"
challenge="$(python3 -c "
import hashlib, base64, sys
v = b'${verifier}'
d = hashlib.sha256(v).digest()
print(base64.urlsafe_b64encode(d).decode().rstrip('='))
")"
auth_url="http://127.0.0.1:${GATEWAY_PORT}/realms/${REALM}/protocol/openid-connect/auth?client_id=dgd-portal&redirect_uri=${encoded_redirect}&response_type=code&scope=openid&state=test&code_challenge=${challenge}&code_challenge_method=S256"
auth_code="$(curl -s -o /dev/null -w '%{http_code}' --connect-timeout 5 "$auth_url" 2>/dev/null || echo "000")"
if [[ "$auth_code" == "200" || "$auth_code" == "302" ]]; then
  echo "  ✓ Auth endpoint OK avec PKCE (HTTP $auth_code)"
else
  echo "  ✗ Auth endpoint HTTP $auth_code"
  failed=1
fi

if [[ "$failed" -ne 0 ]]; then
  echo
  echo "✗ Correctif incomplet"
  exit 1
fi

echo "✓ Keycloak prêt pour http://${DB_HOST_DOCKER}:${GATEWAY_PORT}"
