#!/usr/bin/env bash
# Corrige Keycloak pour HTTP recette (192.168.x.x) :
# - Arrête Keycloak, supprime PKCE en PostgreSQL, redémarre (évite réécriture cache)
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

echo "▶ Keycloak : configuration HTTP recette ($REALM)"

if [[ -z "$DB_ADMIN_PASSWORD" ]]; then
  echo "✗ DB_ADMIN_PASSWORD requis dans $ENV_FILE"
  exit 1
fi

psql_kc() {
  docker run --rm \
    --add-host=host.docker.internal:host-gateway \
    -e PGPASSWORD="$DB_ADMIN_PASSWORD" \
    postgres:16-alpine \
    psql -h "$DB_HOST_DOCKER" -p "$DB_PORT" -U "$DB_ADMIN_USER" -d "$KEYCLOAK_DB_NAME" -v ON_ERROR_STOP=1 "$@"
}

echo "  → Arrêt Keycloak (évite réécriture PKCE depuis le cache)"
docker compose --env-file "$ENV_FILE" stop keycloak 2>/dev/null || true
sleep 2

echo "  → PostgreSQL : suppression PKCE + sslRequired=none"
SQL_RESULT="$(psql_kc -t -A <<SQL
WITH deleted AS (
  DELETE FROM client_attributes ca
  USING client c, realm r
  WHERE ca.client_id = c.id
    AND c.client_id IN ('dgd-portal', 'syrev-app', 'syspay-frontend')
    AND c.realm_id = r.id
    AND r.name = '${REALM}'
    AND ca.name = 'pkce.code.challenge.method'
  RETURNING c.client_id
)
SELECT count(*) FROM deleted;

UPDATE realm SET ssl_required = 'none' WHERE name = '${REALM}';
SQL
)" || {
  echo "✗ Échec SQL sur $KEYCLOAK_DB_NAME"
  docker compose --env-file "$ENV_FILE" start keycloak 2>/dev/null || true
  exit 1
}

DELETED_COUNT="$(echo "$SQL_RESULT" | head -1 | tr -d '[:space:]')"
echo "  ✓ Attributs PKCE supprimés en base : ${DELETED_COUNT:-0} client(s)"

REMAINING="$(psql_kc -t -A <<SQL
SELECT count(*)
FROM client_attributes ca
JOIN client c ON ca.client_id = c.id
JOIN realm r ON c.realm_id = r.id
WHERE r.name = '${REALM}'
  AND c.client_id IN ('dgd-portal', 'syrev-app', 'syspay-frontend')
  AND ca.name = 'pkce.code.challenge.method';
SQL
)" || REMAINING="?"
REMAINING="$(echo "$REMAINING" | tr -d '[:space:]')"
if [[ "$REMAINING" != "0" ]]; then
  echo "  ⚠ Encore $REMAINING attribut(s) PKCE en base — vérifiez KEYCLOAK_DB_NAME=$KEYCLOAK_DB_NAME"
fi

echo "  → Redémarrage Keycloak"
docker compose --env-file "$ENV_FILE" up -d keycloak

KEYCLOAK_CID=""
for _ in $(seq 1 60); do
  KEYCLOAK_CID="$(docker compose --env-file "$ENV_FILE" ps -q keycloak 2>/dev/null | head -1 || true)"
  if [[ -n "$KEYCLOAK_CID" ]] && docker exec "$KEYCLOAK_CID" sh -c "exec 3<>/dev/tcp/127.0.0.1/8080" 2>/dev/null; then
    if curl -sf --connect-timeout 3 "http://127.0.0.1:${GATEWAY_PORT}/realms/${REALM}" >/dev/null 2>&1 \
      || curl -sf --connect-timeout 3 "http://127.0.0.1:8284/realms/${REALM}" >/dev/null 2>&1; then
      break
    fi
  fi
  sleep 3
done

if [[ -z "$KEYCLOAK_CID" ]]; then
  echo "✗ Keycloak non redémarré"
  exit 1
fi

sleep 5

docker exec "$KEYCLOAK_CID" "$KCADM" config credentials \
  --server http://localhost:8080 \
  --realm master \
  --user "$ADMIN_USER" \
  --password "$ADMIN_PASSWORD" >/dev/null 2>&1 || true

failed=0
echo "  → Vérification clients SPA (sans PKCE)"
for client_id in dgd-portal syrev-app syspay-frontend; do
  pkce_val="$(docker exec "$KEYCLOAK_CID" "$KCADM" get clients -r "$REALM" \
    -q "clientId=$client_id" --fields 'attributes.pkce.code.challenge.method' --format csv --noquotes 2>/dev/null \
    | tail -1 || true)"
  if [[ -n "$pkce_val" && "$pkce_val" != "attributes.pkce.code.challenge.method" && "$pkce_val" != '""' && "$pkce_val" != "" ]]; then
    echo "  → $client_id : retrait PKCE via kcadm"
    internal_id="$(docker exec "$KEYCLOAK_CID" "$KCADM" get clients -r "$REALM" \
      -q "clientId=$client_id" --fields id --format csv --noquotes 2>/dev/null | tail -1 || true)"
    if [[ -n "$internal_id" && "$internal_id" != "id" ]]; then
      docker exec "$KEYCLOAK_CID" "$KCADM" update "clients/$internal_id" -r "$REALM" \
        -s 'attributes.pkce.code.challenge.method=' >/dev/null 2>&1 || true
      pkce_val="$(docker exec "$KEYCLOAK_CID" "$KCADM" get clients -r "$REALM" \
        -q "clientId=$client_id" --fields 'attributes.pkce.code.challenge.method' --format csv --noquotes 2>/dev/null \
        | tail -1 || true)"
    fi
  fi
  if [[ -n "$pkce_val" && "$pkce_val" != "attributes.pkce.code.challenge.method" && "$pkce_val" != '""' && "$pkce_val" != "" ]]; then
    echo "  ✗ $client_id : PKCE encore actif ($pkce_val)"
    failed=1
  else
    echo "  ✓ $client_id : PKCE optionnel"
  fi
done

encoded_redirect="$(python3 -c "import urllib.parse; print(urllib.parse.quote('${REDIRECT_URI}', safe=''))")"
auth_url="http://127.0.0.1:${GATEWAY_PORT}/realms/${REALM}/protocol/openid-connect/auth?client_id=dgd-portal&redirect_uri=${encoded_redirect}&response_type=code&scope=openid&state=test"
auth_code="$(curl -s -o /dev/null -w '%{http_code}' --connect-timeout 8 "$auth_url" 2>/dev/null || echo "000")"
location="$(curl -s -o /dev/null -w '%{redirect_url}' --connect-timeout 8 "$auth_url" 2>/dev/null || true)"

if [[ "$auth_code" == "200" || "$auth_code" == "302" ]]; then
  if echo "$location" | grep -q 'error=invalid_request'; then
    echo "  ✗ Auth sans PKCE → invalid_request (PKCE toujours imposé côté serveur)"
    failed=1
  else
    echo "  ✓ Auth sans PKCE OK (HTTP $auth_code)"
  fi
else
  echo "  ✗ Auth endpoint HTTP $auth_code"
  failed=1
fi

if [[ "$failed" -ne 0 ]]; then
  echo
  echo "✗ Correctif incomplet — dernier recours (réimport realm) :"
  echo "  docker compose --env-file $ENV_FILE stop keycloak"
  echo "  psql -d $KEYCLOAK_DB_NAME -c \"DELETE FROM realm WHERE name='${REALM}';\""
  echo "  docker compose --env-file $ENV_FILE up -d keycloak"
  exit 1
fi

echo "✓ Keycloak prêt pour HTTP — ${PORTAL_PUBLIC_URL:-http://${DB_HOST_DOCKER}:${GATEWAY_PORT}}"
