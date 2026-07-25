#!/usr/bin/env bash
# Keycloak HTTP recette : PKCE optionnel pour dgd-portal, syrev-app, syspay-frontend.
# 1) Arrêt Keycloak → SQL → redémarrage
# 2) Si échec : suppression realm + réimport realm-douanes.json (--reset-realm ou auto)
set -euo pipefail

ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

ENV_FILE=".env.test"
RESET_REALM=false
for arg in "$@"; do
  case "$arg" in
    --reset-realm) RESET_REALM=true ;;
    *.env*) ENV_FILE="$arg" ;;
  esac
done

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
SPA_CLIENTS=(dgd-portal syrev-app syspay-frontend)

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

wait_keycloak() {
  KEYCLOAK_CID=""
  for _ in $(seq 1 90); do
    KEYCLOAK_CID="$(docker compose --env-file "$ENV_FILE" ps -q keycloak 2>/dev/null | head -1 || true)"
    if [[ -n "$KEYCLOAK_CID" ]] && docker exec "$KEYCLOAK_CID" sh -c "exec 3<>/dev/tcp/127.0.0.1/8080" 2>/dev/null; then
      if curl -sf --connect-timeout 3 "http://127.0.0.1:${GATEWAY_PORT}/realms/${REALM}" >/dev/null 2>&1; then
        return 0
      fi
    fi
    sleep 2
  done
  return 1
}

show_pkce_in_db() {
  psql_kc -t -A <<SQL || true
SELECT c.client_id || '=' || ca.value
FROM client_attributes ca
JOIN client c ON ca.client_id = c.id
JOIN realm r ON c.realm_id = r.id
WHERE r.name = '${REALM}'
  AND ca.name = 'pkce.code.challenge.method'
ORDER BY c.client_id;
SQL
}

delete_pkce_sql() {
  psql_kc -t -A <<SQL
WITH deleted AS (
  DELETE FROM client_attributes ca
  USING client c, realm r
  WHERE ca.client_id = c.id
    AND c.client_id = ANY(ARRAY['dgd-portal','syrev-app','syspay-frontend'])
    AND c.realm_id = r.id
    AND r.name = '${REALM}'
    AND ca.name = 'pkce.code.challenge.method'
  RETURNING c.client_id
)
SELECT count(*) FROM deleted;

UPDATE realm SET ssl_required = 'none' WHERE name = '${REALM}';
SQL
}

reset_realm_sql() {
  psql_kc -t -A <<SQL
SELECT count(*) FROM realm WHERE name = '${REALM}';
DELETE FROM realm WHERE name = '${REALM}';
SQL
}

verify_auth_no_pkce() {
  local encoded_redirect auth_url auth_code location body
  encoded_redirect="$(python3 -c "import urllib.parse; print(urllib.parse.quote('${REDIRECT_URI}', safe=''))")"
  auth_url="http://127.0.0.1:${GATEWAY_PORT}/realms/${REALM}/protocol/openid-connect/auth?client_id=dgd-portal&redirect_uri=${encoded_redirect}&response_type=code&scope=openid&state=test"
  auth_code="$(curl -s -o /dev/null -w '%{http_code}' --connect-timeout 8 "$auth_url" 2>/dev/null || echo "000")"
  location="$(curl -s -o /dev/null -w '%{redirect_url}' --connect-timeout 8 "$auth_url" 2>/dev/null || true)"
  body="$(curl -s --connect-timeout 8 "$auth_url" 2>/dev/null | head -c 500 || true)"

  if [[ "$auth_code" == "200" ]]; then
    if echo "$body" | grep -qi 'login'; then
      return 0
    fi
  fi
  if [[ "$auth_code" == "302" ]] && ! echo "$location" | grep -q 'error=invalid_request'; then
    return 0
  fi
  return 1
}

verify_clients_kcadm() {
  local failed=0 client_id pkce_val internal_id
  [[ -z "${KEYCLOAK_CID:-}" ]] && return 1

  docker exec "$KEYCLOAK_CID" "$KCADM" config credentials \
    --server http://localhost:8080 \
    --realm master \
    --user "$ADMIN_USER" \
    --password "$ADMIN_PASSWORD" >/dev/null 2>&1 || true

  echo "  → Vérification clients SPA (sans PKCE)"
  for client_id in "${SPA_CLIENTS[@]}"; do
    pkce_val="$(docker exec "$KEYCLOAK_CID" "$KCADM" get clients -r "$REALM" \
      -q "clientId=$client_id" --fields 'attributes.pkce.code.challenge.method' --format csv --noquotes 2>/dev/null \
      | tail -1 || true)"
    if [[ -n "$pkce_val" && "$pkce_val" != "attributes.pkce.code.challenge.method" && "$pkce_val" != '""' && "$pkce_val" != "" ]]; then
      internal_id="$(docker exec "$KEYCLOAK_CID" "$KCADM" get clients -r "$REALM" \
        -q "clientId=$client_id" --fields id --format csv --noquotes 2>/dev/null | tail -1 || true)"
      if [[ -n "$internal_id" && "$internal_id" != "id" ]]; then
        docker exec "$KEYCLOAK_CID" "$KCADM" update "clients/$internal_id" -r "$REALM" \
          -s 'attributes.pkce.code.challenge.method=' >/dev/null 2>&1 || true
      fi
      pkce_val="$(docker exec "$KEYCLOAK_CID" "$KCADM" get clients -r "$REALM" \
        -q "clientId=$client_id" --fields 'attributes.pkce.code.challenge.method' --format csv --noquotes 2>/dev/null \
        | tail -1 || true)"
    fi
    if [[ -n "$pkce_val" && "$pkce_val" != "attributes.pkce.code.challenge.method" && "$pkce_val" != '""' && "$pkce_val" != "" ]]; then
      echo "  ✗ $client_id : PKCE actif ($pkce_val)"
      failed=1
    else
      echo "  ✓ $client_id : PKCE optionnel"
    fi
  done
  return "$failed"
}

apply_sql_fix() {
  echo "  → Arrêt Keycloak"
  docker compose --env-file "$ENV_FILE" stop keycloak 2>/dev/null || true
  sleep 2

  echo "  → État PKCE en base (avant)"
  while IFS= read -r line; do
    [[ -z "$line" ]] && continue
    echo "    $line"
  done <<< "$(show_pkce_in_db)"

  echo "  → PostgreSQL : suppression PKCE + sslRequired=none"
  DELETED_COUNT="$(delete_pkce_sql | head -1 | tr -d '[:space:]')"
  echo "  ✓ Lignes PKCE supprimées : ${DELETED_COUNT:-0}"

  echo "  → Redémarrage Keycloak"
  docker compose --env-file "$ENV_FILE" up -d keycloak
  wait_keycloak || { echo "✗ Keycloak non disponible"; return 1; }
  sleep 5
  KEYCLOAK_CID="$(docker compose --env-file "$ENV_FILE" ps -q keycloak 2>/dev/null | head -1 || true)"
}

apply_realm_reset() {
  echo "  → Réimport realm '$REALM' (suppression + import realm-douanes.json)"
  docker compose --env-file "$ENV_FILE" stop keycloak 2>/dev/null || true
  sleep 2

  REALM_COUNT="$(reset_realm_sql | head -1 | tr -d '[:space:]')"
  echo "  ✓ Realm supprimé (existait : ${REALM_COUNT:-0})"

  docker compose --env-file "$ENV_FILE" up -d keycloak
  wait_keycloak || { echo "✗ Keycloak non disponible après réimport"; return 1; }
  sleep 8
  KEYCLOAK_CID="$(docker compose --env-file "$ENV_FILE" ps -q keycloak 2>/dev/null | head -1 || true)"

  if ! docker logs "$KEYCLOAK_CID" 2>&1 | tail -30 | grep -q "Import finished successfully\|Realm '${REALM}' imported"; then
    if ! curl -sf "http://127.0.0.1:${GATEWAY_PORT}/realms/${REALM}" >/dev/null 2>&1; then
      echo "✗ Realm non réimporté — vérifiez les logs Keycloak"
      return 1
    fi
  fi
  echo "  ✓ Realm réimporté"
}

# --- Exécution ---
if [[ "$RESET_REALM" == true ]]; then
  apply_realm_reset || exit 1
else
  apply_sql_fix || exit 1
fi

failed=0
verify_clients_kcadm || failed=1

if verify_auth_no_pkce; then
  echo "  ✓ Auth sans PKCE OK"
else
  echo "  ✗ Auth sans PKCE → PKCE toujours imposé"
  failed=1
fi

if [[ "$failed" -ne 0 && "$RESET_REALM" == false ]]; then
  echo
  echo "  → Correctif SQL insuffisant — réimport automatique du realm..."
  apply_realm_reset || exit 1
  failed=0
  verify_clients_kcadm || failed=1
  if verify_auth_no_pkce; then
    echo "  ✓ Auth sans PKCE OK (après réimport)"
  else
    echo "  ✗ Auth sans PKCE échoue encore après réimport"
    failed=1
  fi
fi

if [[ "$failed" -ne 0 ]]; then
  echo
  echo "✗ Correctif incomplet — diagnostic :"
  echo "  Base : $KEYCLOAK_DB_NAME @ $DB_HOST_DOCKER"
  echo "  PKCE restants :"
  show_pkce_in_db | sed 's/^/    /'
  exit 1
fi

echo "✓ Keycloak prêt pour HTTP — ${PORTAL_PUBLIC_URL:-http://${DB_HOST_DOCKER}:${GATEWAY_PORT}}"
