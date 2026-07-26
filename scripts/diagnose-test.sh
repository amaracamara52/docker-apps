#!/usr/bin/env bash
# Diagnostic rapide 502 / stack TEST (Ubuntu ou local)
set -uo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

ENV_FILE="${1:-.env.test}"
set -a
# shellcheck disable=SC1090
source "$ENV_FILE" 2>/dev/null || { echo "✗ $ENV_FILE introuvable"; exit 1; }
set +a

PROJECT="${COMPOSE_PROJECT_NAME:-douanes-test}"
GATEWAY_PORT="${GATEWAY_PORT:-8284}"
GW="${PROJECT}-gateway-1"
PORTAL="${PROJECT}-portal-dgd-1"

echo "═══════════════════════════════════════════"
echo " Diagnostic TEST — projet: $PROJECT"
echo "═══════════════════════════════════════════"
echo

echo "▶ 1. Conteneurs"
docker compose --env-file "$ENV_FILE" ps 2>/dev/null || docker ps --filter "name=${PROJECT}-" --format 'table {{.Names}}\t{{.Status}}\t{{.Ports}}'
echo

echo "▶ 2. Variables critiques (.env.test)"
echo "   SYREV_DB_NAME      = ${SYREV_DB_NAME:-?}"
echo "   DB_HOST            = ${DB_HOST:-?}"
echo "   DB_HOST_DOCKER     = ${DB_HOST_DOCKER:-?}"
echo "   KEYCLOAK_PUBLIC_URL= ${KEYCLOAK_PUBLIC_URL:-?}"
echo

echo "▶ 3. HTTP depuis l'hôte"
for path in "/" "/syrev/" "/actuator/health"; do
  code=$(curl -s -o /dev/null -w '%{http_code}' --connect-timeout 5 "http://127.0.0.1:${GATEWAY_PORT}${path}" 2>/dev/null || echo "000")
  echo "   ${GATEWAY_PORT}${path} → HTTP $code"
done
echo

if docker ps --format '{{.Names}}' | grep -q "^${GW}$"; then
  echo "▶ 4. Upstream depuis le gateway"
  docker exec "$GW" wget -qO- -S --timeout=5 http://portal_dgd/ 2>&1 | head -3 || docker exec "$GW" wget -qO- -S --timeout=5 http://portal-dgd/ 2>&1 | head -3 || echo "   ✗ portal-dgd inaccessible depuis gateway"
  docker exec "$GW" wget -qO- -S --timeout=5 http://syrev_frontend/ 2>&1 | head -3 || docker exec "$GW" wget -qO- -S --timeout=5 http://syrev-frontend/ 2>&1 | head -3 || echo "   ✗ syrev-frontend inaccessible"
  docker exec "$GW" wget -qO- -S --timeout=5 http://syrev_backend/actuator/health 2>&1 | head -5 || docker exec "$GW" wget -qO- -S --timeout=5 http://syrev-backend:8091/actuator/health 2>&1 | head -5 || echo "   ✗ syrev-backend inaccessible (502 API)"
  echo
  echo "▶ 5. Dernières erreurs nginx"
  docker logs "$GW" 2>&1 | grep -E 'error|502|upstream' | tail -8 || echo "   (aucune erreur récente)"
else
  echo "▶ 4. Gateway ${GW} non démarré"
fi
echo

if docker ps --format '{{.Names}}' | grep -q "^${PORTAL}$"; then
  echo "▶ 6. Portail (portal-dgd)"
  docker inspect "$PORTAL" --format '   Health: {{.State.Health.Status}}' 2>/dev/null || true
  docker logs "$PORTAL" 2>&1 | tail -5
else
  echo "▶ 6. Portail ${PORTAL} absent ou arrêté"
fi
echo

echo "▶ 7. Backend SYREV (si crash → APIs en 502)"
BACK="${PROJECT}-syrev-backend-1"
if docker ps --format '{{.Names}}' | grep -q "^${BACK}$"; then
  docker inspect "$BACK" --format '   État: {{.State.Status}} | Health: {{if .State.Health}}{{.State.Health.Status}}{{else}}n/a{{end}} | Restarts: {{.RestartCount}}' 2>/dev/null || true
  docker logs "$BACK" 2>&1 | grep -E 'FATAL|ERROR|Started ScheduleParc|Started schedule|Application run failed|Connection refused|password authentication|OutOfMemory|Killed' | tail -10 || true
else
  echo "   ✗ Conteneur ${BACK} absent — docker compose up -d syrev-backend"
fi
echo

KC="${PROJECT}-keycloak-1"
if docker ps --format '{{.Names}}' | grep -q "^${KC}$"; then
  echo "▶ 8. Keycloak PKCE (dgd-portal)"
  docker logs "$KC" 2>&1 | grep -E 'PKCE enforced|LOGIN_ERROR.*dgd-portal' | tail -5 || echo "   (aucune erreur PKCE récente)"
  echo "   Correctif : ./scripts/fix-keycloak-pkce.sh $ENV_FILE"
else
  echo "▶ 8. Keycloak ${KC} absent"
fi
echo

echo "═══════════════════════════════════════════"
echo " Correctifs usuels :"
echo "   ./scripts/init-test.sh"
echo "   ./scripts/start-test.sh --replace"
echo "   ./scripts/fix-keycloak-pkce.sh   # LOGIN_ERROR PKCE sur HTTP"
echo "   Sur Ubuntu : DB_HOST_DOCKER=${DB_HOST:-192.168.4.143} si host.docker.internal échoue"
echo "═══════════════════════════════════════════"
