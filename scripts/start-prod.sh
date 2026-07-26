#!/usr/bin/env bash
# Démarre l'environnement PRODUCTION
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

ENV_FILE=".env.production"
EXAMPLE=".env.production.example"

if [[ ! -f "$ENV_FILE" ]]; then
  if [[ -f "$EXAMPLE" ]]; then
    cp "$EXAMPLE" "$ENV_FILE"
    echo "▶ $ENV_FILE créé depuis $EXAMPLE"
    echo "  Vérifiez KEYCLOAK_ADMIN_PASSWORD avant mise en prod réelle."
  else
    echo "❌ $ENV_FILE et $EXAMPLE absents."
    exit 1
  fi
fi

if grep -q "CHANGER_MOI" "$ENV_FILE"; then
  echo "❌ Mot de passe par défaut (CHANGER_MOI) dans $ENV_FILE."
  echo "   Éditez : nano $ENV_FILE  → KEYCLOAK_ADMIN_PASSWORD=..."
  exit 1
fi

set -a
# shellcheck disable=SC1090
source "$ENV_FILE"
set +a

"$ROOT/scripts/init-prod.sh" "$ENV_FILE"

GATEWAY_PORT="${GATEWAY_PORT:-8283}"
GATEWAY_PORT_EXTERNAL="${GATEWAY_PORT_EXTERNAL:-9084}"

echo "▶ Environnement PRODUCTION — projet: ${COMPOSE_PROJECT_NAME:-douanes-prod}"
echo "   LAN interne  : http://192.168.4.143:${GATEWAY_PORT}"
echo "   Internet     : http://${PUBLIC_HOST_EXTERNAL:-41.77.184.36}:${GATEWAY_PORT_EXTERNAL}"
echo "   PostgreSQL   : ${DB_HOST:-192.168.4.143}:${DB_PORT:-5432}"

docker compose --env-file "$ENV_FILE" up -d --build

echo
echo "▶ Attente syrev-backend (/actuator/health)..."
BACKEND_OK=false
for _ in $(seq 1 40); do
  code=$(curl -s -o /dev/null -w '%{http_code}' --connect-timeout 5 \
    "http://127.0.0.1:${GATEWAY_PORT_EXTERNAL}/actuator/health" 2>/dev/null || echo "000")
  if [[ "$code" == "200" ]]; then
    BACKEND_OK=true
    break
  fi
  sleep 5
done
if [[ "$BACKEND_OK" != true ]]; then
  echo "  ⚠ Backend indisponible (HTTP $code) — diagnostic :"
  echo "    ./scripts/diagnose-prod.sh $ENV_FILE"
  echo "    docker compose --env-file $ENV_FILE logs syrev-backend --tail 80"
fi

echo
echo "▶ Recréation gateway (DNS upstream à jour)"
docker compose --env-file "$ENV_FILE" up -d --force-recreate --no-deps gateway

echo
echo "✅ Stack PRODUCTION démarrée"
echo "   Portail  : ${PORTAL_PUBLIC_URL:-http://41.77.184.36:9084}"
echo "   SYREV    : ${SYREV_FRONTEND_PUBLIC_URL:-http://41.77.184.36:9084/syrev/}"
echo "   Keycloak : ${KEYCLOAK_PUBLIC_URL:-http://41.77.184.36:9084}/admin"
echo "   Logs     : docker compose --env-file $ENV_FILE logs -f"
