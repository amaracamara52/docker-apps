#!/usr/bin/env bash
# Diagnostic syrev-backend PRODUCTION (ne démarre pas / 502)
set -uo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

ENV_FILE="${1:-.env.production}"
if [[ ! -f "$ENV_FILE" ]]; then
  echo "✗ $ENV_FILE introuvable"
  exit 1
fi

set -a
# shellcheck disable=SC1090
source "$ENV_FILE"
set +a

PROJECT="${COMPOSE_PROJECT_NAME:-douanes-prod}"
BACK="${PROJECT}-syrev-backend-1"
KC="${PROJECT}-keycloak-1"
GW="${PROJECT}-gateway-1"

echo "═══════════════════════════════════════════"
echo " Diagnostic PROD — backend SYREV"
echo "═══════════════════════════════════════════"
echo
echo "▶ Config DB (.env.production)"
echo "   SYREV_DB_NAME      = ${SYREV_DB_NAME:-?}"
echo "   KEYCLOAK_DB_NAME   = ${KEYCLOAK_DB_NAME:-?}"
echo "   DB_HOST_DOCKER     = ${DB_HOST_DOCKER:-?}"
echo "   DDL auto           = ${SPRING_JPA_HIBERNATE_DDL_AUTO:-?}"
echo "   KEYCLOAK_EXTRA_ARGS= ${KEYCLOAK_EXTRA_ARGS:-(vide)}"
echo

echo "▶ Conteneur syrev-backend"
if docker ps -a --format '{{.Names}}' | grep -q "^${BACK}$"; then
  docker inspect "$BACK" --format '   État: {{.State.Status}} | Health: {{if .State.Health}}{{.State.Health.Status}}{{else}}n/a{{end}} | Restarts: {{.RestartCount}}' 2>/dev/null || true
else
  echo "   ✗ ${BACK} absent"
fi
echo

echo "▶ Connexion PostgreSQL (syrev_prod + keycloak)"
for db in "${SYREV_DB_NAME:-syrev_prod}" "${KEYCLOAK_DB_NAME:-keycloak}"; do
  if docker run --rm --add-host=host.docker.internal:host-gateway \
    -e PGPASSWORD="${SYREV_DB_PASSWORD:-douane2025}" \
    postgres:16-alpine \
    psql -h "${DB_HOST_DOCKER:-192.168.4.143}" -U "${SYREV_DB_USER:-douane}" -d "$db" \
    -c "SELECT current_database();" >/dev/null 2>&1; then
    echo "   ✓ Base $db accessible"
  else
    echo "   ✗ Base $db inaccessible — lancez : ./scripts/init-prod.sh $ENV_FILE"
  fi
done
echo

echo "▶ Tables dans ${SYREV_DB_NAME:-syrev_prod}"
TABLE_COUNT="$(docker run --rm --add-host=host.docker.internal:host-gateway \
  -e PGPASSWORD="${SYREV_DB_PASSWORD:-douane2025}" \
  postgres:16-alpine \
  psql -h "${DB_HOST_DOCKER:-192.168.4.143}" -U "${SYREV_DB_USER:-douane}" -d "${SYREV_DB_NAME:-syrev_prod}" -tAc \
  "SELECT count(*) FROM information_schema.tables WHERE table_schema='public' AND table_type='BASE TABLE';" 2>/dev/null || echo "0")"
TABLE_COUNT="$(echo "$TABLE_COUNT" | tr -d '[:space:]')"
echo "   Tables public : ${TABLE_COUNT:-0}"
if [[ "${TABLE_COUNT:-0}" == "0" ]] && [[ "${SPRING_JPA_HIBERNATE_DDL_AUTO:-}" == "validate" ]]; then
  echo "   ⚠ validate + base vide → backend ne démarre pas. Mettez SPRING_JPA_HIBERNATE_DDL_AUTO=update"
fi
echo

echo "▶ Keycloak realm douanes"
if docker ps --format '{{.Names}}' | grep -q "^${KC}$"; then
  code=$(curl -s -o /dev/null -w '%{http_code}' --connect-timeout 5 \
    "${KEYCLOAK_PUBLIC_URL:-http://41.77.184.36:9084}/realms/${KEYCLOAK_REALM:-douanes}/.well-known/openid-configuration" 2>/dev/null || echo "000")
  if [[ "$code" == "200" ]]; then
    echo "   ✓ Realm ${KEYCLOAK_REALM:-douanes} OK (HTTP $code)"
  else
    echo "   ✗ Realm absent ou Keycloak KO (HTTP $code)"
    echo "     1ère install : KEYCLOAK_EXTRA_ARGS=--import-realm dans $ENV_FILE puis redémarrer keycloak"
  fi
else
  echo "   ✗ Keycloak ${KC} non démarré"
fi
echo

echo "▶ Health backend (direct conteneur)"
if docker ps --format '{{.Names}}' | grep -q "^${BACK}$"; then
  docker exec "$BACK" curl -sf http://127.0.0.1:8091/actuator/health 2>/dev/null && echo || echo "   ✗ /actuator/health KO"
fi
echo

echo "▶ Dernières erreurs syrev-backend"
docker logs "$BACK" 2>&1 | grep -E 'ERROR|FATAL|Schema-validation|Failed to|Connection refused|password authentication|OutOfMemory|Killed|Started ScheduleParc|Application run failed' | tail -15 || true
echo

echo "═══════════════════════════════════════════"
echo " Correctifs usuels :"
echo "   ./scripts/init-prod.sh $ENV_FILE"
echo "   SPRING_JPA_HIBERNATE_DDL_AUTO=update   # base syrev_prod vide"
echo "   KEYCLOAK_EXTRA_ARGS=--import-realm    # 1ère install Keycloak"
echo "   docker compose --env-file $ENV_FILE up -d --build syrev-backend"
echo "   docker compose --env-file $ENV_FILE logs -f syrev-backend"
echo "═══════════════════════════════════════════"
