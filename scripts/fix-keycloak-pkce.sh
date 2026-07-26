#!/usr/bin/env bash
# Keycloak HTTP recette : PKCE S256 + SSL/HTTPS désactivé (tous realms).
# Frontend : polyfill crypto.subtle pour PKCE S256 sur http://IP.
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
PKCE_METHOD="S256"
SPA_CLIENTS=(dgd-portal syrev-app syspay-frontend)

echo "▶ Keycloak : HTTP recette — PKCE $PKCE_METHOD, SSL désactivé ($REALM)"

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

apply_pkce_s256_sql() {
  psql_kc -t -A <<SQL
DELETE FROM client_attributes ca
USING client c, realm r
WHERE ca.client_id = c.id
  AND c.client_id = ANY(ARRAY['dgd-portal','syrev-app','syspay-frontend'])
  AND c.realm_id = r.id
  AND r.name = '${REALM}'
  AND ca.name = 'pkce.code.challenge.method';

INSERT INTO client_attributes (client_id, name, value)
SELECT c.id, 'pkce.code.challenge.method', '${PKCE_METHOD}'
FROM client c
JOIN realm r ON c.realm_id = r.id
WHERE r.name = '${REALM}'
  AND c.client_id = ANY(ARRAY['dgd-portal','syrev-app','syspay-frontend']);

UPDATE realm SET ssl_required = 'none';

SELECT count(*)
FROM client_attributes ca
JOIN client c ON ca.client_id = c.id
JOIN realm r ON c.realm_id = r.id
WHERE r.name = '${REALM}'
  AND c.client_id = ANY(ARRAY['dgd-portal','syrev-app','syspay-frontend'])
  AND ca.name = 'pkce.code.challenge.method'
  AND ca.value = '${PKCE_METHOD}';
SQL
}

import_realm_override() {
  echo "  → Import realm (--override) depuis realm-douanes.json"
  docker compose --env-file "$ENV_FILE" stop keycloak 2>/dev/null || true
  sleep 2
  docker compose --env-file "$ENV_FILE" run --rm --no-deps keycloak \
    /opt/keycloak/bin/kc.sh import \
    --file /opt/keycloak/data/import/realm-douanes.json \
    --override true
}

verify_auth_s256_pkce() {
  local encoded_redirect auth_url auth_code location body
  encoded_redirect="$(python3 -c "import urllib.parse; print(urllib.parse.quote('${REDIRECT_URI}', safe=''))")"
  auth_url="http://127.0.0.1:${GATEWAY_PORT}/realms/${REALM}/protocol/openid-connect/auth?client_id=dgd-portal&redirect_uri=${encoded_redirect}&response_type=code&scope=openid&state=test&code_challenge=E9Melhoa2OwvFrEMTJguCHaoeK_ORLQ0Z&code_challenge_method=S256"
  auth_code="$(curl -s -o /dev/null -w '%{http_code}' --connect-timeout 8 "$auth_url" 2>/dev/null || echo "000")"
  location="$(curl -s -o /dev/null -w '%{redirect_url}' --connect-timeout 8 "$auth_url" 2>/dev/null || true)"
  body="$(curl -s --connect-timeout 8 "$auth_url" 2>/dev/null | head -c 500 || true)"

  if [[ "$auth_code" == "200" ]] && echo "$body" | grep -qi 'login'; then
    return 0
  fi
  if [[ "$auth_code" == "302" ]] && ! echo "$location" | grep -q 'error=invalid_request'; then
    return 0
  fi
  return 1
}

verify_ssl_disabled_kcadm() {
  [[ -z "${KEYCLOAK_CID:-}" ]] && return 1
  echo "  → Vérification SSL désactivé (sslRequired=none)"
  local failed=0 realm_name ssl_val
  for realm_name in master "$REALM"; do
    ssl_val="$(docker exec "$KEYCLOAK_CID" "$KCADM" get "realms/$realm_name" \
      --fields sslRequired --format csv --noquotes 2>/dev/null | tail -1 || true)"
    if [[ "$ssl_val" == "none" || "$ssl_val" == "NONE" ]]; then
      echo "  ✓ realm $realm_name : sslRequired=none"
    else
      echo "  → realm $realm_name : correction sslRequired ($ssl_val → none)"
      docker exec "$KEYCLOAK_CID" "$KCADM" update "realms/$realm_name" \
        -s sslRequired=none >/dev/null 2>&1 || true
      ssl_val="$(docker exec "$KEYCLOAK_CID" "$KCADM" get "realms/$realm_name" \
        --fields sslRequired --format csv --noquotes 2>/dev/null | tail -1 || true)"
      if [[ "$ssl_val" == "none" || "$ssl_val" == "NONE" ]]; then
        echo "  ✓ realm $realm_name : sslRequired=none"
      else
        echo "  ✗ realm $realm_name : sslRequired=$ssl_val"
        failed=1
      fi
    fi
  done
  return "$failed"
}

verify_roles_scope_kcadm() {
  local failed=0 client_id internal_id roles_scope_id scope_name assigned
  [[ -z "${KEYCLOAK_CID:-}" ]] && return 1

  roles_scope_id="$(docker exec "$KEYCLOAK_CID" "$KCADM" get client-scopes -r "$REALM" \
    -q 'name=roles' --fields id --format csv --noquotes 2>/dev/null | tail -1 || true)"

  if [[ -z "$roles_scope_id" || "$roles_scope_id" == "id" ]]; then
    echo "  ✗ Client scope 'roles' introuvable dans le realm $REALM"
    echo "    → Relancez : ./scripts/fix-keycloak-pkce.sh --reset-realm $ENV_FILE"
    return 1
  fi

  echo "  → Vérification client scope 'roles' (default) sur clients SPA"
  for client_id in "${SPA_CLIENTS[@]}"; do
    internal_id="$(docker exec "$KEYCLOAK_CID" "$KCADM" get clients -r "$REALM" \
      -q "clientId=$client_id" --fields id --format csv --noquotes 2>/dev/null | tail -1 || true)"
    if [[ -z "$internal_id" || "$internal_id" == "id" ]]; then
      echo "  ✗ $client_id : client introuvable"
      failed=1
      continue
    fi

    assigned="$(docker exec "$KEYCLOAK_CID" "$KCADM" get "clients/$internal_id/default-client-scopes" -r "$REALM" \
      --fields name --format csv --noquotes 2>/dev/null | tail -n +2 | tr -d '\r' || true)"
    if echo "$assigned" | grep -qx 'roles'; then
      echo "  ✓ $client_id : scope roles (default)"
      continue
    fi

    if docker exec "$KEYCLOAK_CID" "$KCADM" create "clients/$internal_id/default-client-scopes/$roles_scope_id" \
      -r "$REALM" >/dev/null 2>&1; then
      echo "  ✓ $client_id : scope roles assigné (default)"
      continue
    fi

    assigned="$(docker exec "$KEYCLOAK_CID" "$KCADM" get "clients/$internal_id/default-client-scopes" -r "$REALM" \
      --fields name --format csv --noquotes 2>/dev/null | tail -n +2 | tr -d '\r' || true)"
    if echo "$assigned" | grep -qx 'roles'; then
      echo "  ✓ $client_id : scope roles (default)"
    else
      echo "  ✗ $client_id : scope roles absent (default/optional)"
      failed=1
    fi
  done
  return "$failed"
}

verify_clients_kcadm() {
  local failed=0 client_id pkce_val internal_id
  [[ -z "${KEYCLOAK_CID:-}" ]] && return 1

  docker exec "$KEYCLOAK_CID" "$KCADM" config credentials \
    --server http://localhost:8080 \
    --realm master \
    --user "$ADMIN_USER" \
    --password "$ADMIN_PASSWORD" >/dev/null 2>&1 || true

  echo "  → Vérification clients SPA (PKCE $PKCE_METHOD)"
  for client_id in "${SPA_CLIENTS[@]}"; do
    internal_id="$(docker exec "$KEYCLOAK_CID" "$KCADM" get clients -r "$REALM" \
      -q "clientId=$client_id" --fields id --format csv --noquotes 2>/dev/null | tail -1 || true)"
    pkce_val="$(docker exec "$KEYCLOAK_CID" "$KCADM" get clients -r "$REALM" \
      -q "clientId=$client_id" --fields 'attributes.pkce.code.challenge.method' --format csv --noquotes 2>/dev/null \
      | tail -1 || true)"
    if [[ "$pkce_val" != "$PKCE_METHOD" && -n "$internal_id" && "$internal_id" != "id" ]]; then
      docker exec "$KEYCLOAK_CID" "$KCADM" update "clients/$internal_id" -r "$REALM" \
        -s "attributes.pkce.code.challenge.method=${PKCE_METHOD}" >/dev/null 2>&1 || true
      pkce_val="$(docker exec "$KEYCLOAK_CID" "$KCADM" get clients -r "$REALM" \
        -q "clientId=$client_id" --fields 'attributes.pkce.code.challenge.method' --format csv --noquotes 2>/dev/null \
        | tail -1 || true)"
    fi
    if [[ "$pkce_val" == "$PKCE_METHOD" ]]; then
      echo "  ✓ $client_id : PKCE $PKCE_METHOD"
    else
      echo "  ✗ $client_id : PKCE=$pkce_val (attendu $PKCE_METHOD)"
      failed=1
    fi

    if [[ -n "$internal_id" && "$internal_id" != "id" ]]; then
      docker exec "$KEYCLOAK_CID" "$KCADM" update "clients/$internal_id" -r "$REALM" \
        -s 'attributes.client.use.lightweight.access.token.enabled=false' >/dev/null 2>&1 || true
    fi
  done
  return "$failed"
}

# --- Exécution ---
if [[ "$RESET_REALM" == true ]]; then
  import_realm_override || exit 1
else
  echo "  → Arrêt Keycloak"
  docker compose --env-file "$ENV_FILE" stop keycloak 2>/dev/null || true
  sleep 2
  echo "  → État PKCE en base (avant)"
  show_pkce_in_db | sed 's/^/    /' || true
  echo "  → PostgreSQL : PKCE → $PKCE_METHOD, sslRequired=none"
  S256_COUNT="$(apply_pkce_s256_sql | tail -1 | tr -d '[:space:]')"
  echo "  ✓ Clients PKCE $PKCE_METHOD : ${S256_COUNT:-0} — SSL désactivé en base"
fi

echo "  → Redémarrage Keycloak"
docker compose --env-file "$ENV_FILE" up -d keycloak
wait_keycloak || { echo "✗ Keycloak non disponible"; exit 1; }
sleep 5
KEYCLOAK_CID="$(docker compose --env-file "$ENV_FILE" ps -q keycloak 2>/dev/null | head -1 || true)"

failed=0
verify_ssl_disabled_kcadm || failed=1
verify_clients_kcadm || failed=1
verify_roles_scope_kcadm || failed=1

if verify_auth_s256_pkce; then
  echo "  ✓ Auth PKCE S256 OK"
else
  echo "  ✗ Auth PKCE S256 échoue"
  failed=1
fi

if [[ "$failed" -ne 0 && "$RESET_REALM" == false ]]; then
  echo
  echo "  → Réimport realm (--override)..."
  import_realm_override || exit 1
  docker compose --env-file "$ENV_FILE" up -d keycloak
  wait_keycloak || exit 1
  sleep 5
  KEYCLOAK_CID="$(docker compose --env-file "$ENV_FILE" ps -q keycloak 2>/dev/null | head -1 || true)"
  failed=0
  verify_ssl_disabled_kcadm || failed=1
  verify_clients_kcadm || failed=1
  verify_roles_scope_kcadm || failed=1
  verify_auth_s256_pkce && echo "  ✓ Auth PKCE S256 OK (après réimport)" || failed=1
fi

if [[ "$failed" -ne 0 ]]; then
  echo
  echo "✗ Correctif incomplet"
  show_pkce_in_db | sed 's/^/    /'
  exit 1
fi

echo "✓ Keycloak prêt — ${PORTAL_PUBLIC_URL:-http://${DB_HOST_DOCKER}:${GATEWAY_PORT}}"
