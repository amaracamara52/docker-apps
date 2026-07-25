#!/usr/bin/env bash
# Démarre l'environnement DEV (port 8284)
# Usage :
#   ./scripts/start-dev.sh              # démarre .env
#   ./scripts/start-dev.sh --replace    # arrête l'autre stack sur le même port puis démarre
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

REPLACE=false
if [[ "${1:-}" == "--replace" ]]; then
  REPLACE=true
  shift
fi

ENV_FILE="${1:-.env}"

if [[ ! -f "$ENV_FILE" ]]; then
  echo "▶ $ENV_FILE absent — initialisation..."
  "$ROOT/scripts/init-dev.sh" "$ENV_FILE"
fi

set -a
# shellcheck disable=SC1090
source "$ENV_FILE"
set +a

GATEWAY_PORT="${GATEWAY_PORT:-8284}"
PROJECT="${COMPOSE_PROJECT_NAME:-douanes-dev}"

echo "▶ Environnement DEV — projet: $PROJECT, port: $GATEWAY_PORT"

# Détecter une autre stack sur le même port (compatible macOS / bash 3.2)
BLOCKING=""
while IFS= read -r line; do
  name="${line%%$'\t'*}"
  [[ -z "$name" ]] && continue
  case "$name" in
    "${PROJECT}-gateway-"*) continue ;;
  esac
  BLOCKING="${BLOCKING}${name}"$'\n'
done < <(docker ps --format '{{.Names}}\t{{.Ports}}' 2>/dev/null | grep ":${GATEWAY_PORT}->" || true)

if [[ -n "$BLOCKING" ]]; then
  echo "⚠ Port $GATEWAY_PORT déjà utilisé par :"
  while IFS= read -r container; do
    [[ -z "$container" ]] && continue
    echo "    - $container"
  done <<< "$BLOCKING"

  if [[ "$REPLACE" == true ]]; then
    echo "  → Arrêt des stacks conflictuelles (--replace)..."
    while IFS= read -r container; do
      [[ -z "$container" ]] && continue
      other_project="${container%-gateway-*}"
      docker compose -p "$other_project" down 2>/dev/null || docker stop "$container" 2>/dev/null || true
    done <<< "$BLOCKING"
    sleep 2
  else
    echo
    echo "✗ Impossible de démarrer : port $GATEWAY_PORT occupé."
    echo "  Option 1 — Remplacer l'ancienne stack :"
    echo "    ./scripts/start-dev.sh --replace"
    echo "  Option 2 — Tout arrêter puis relancer :"
    echo "    ./scripts/stop-all-dev.sh && ./scripts/start-dev.sh"
    echo "  Option 3 — Changer le port dans $ENV_FILE :"
    echo "    GATEWAY_PORT=8285"
    exit 1
  fi
fi

docker compose --env-file "$ENV_FILE" up -d --build

echo
echo "▶ Keycloak : HTTP recette (PKCE optionnel, SSL désactivé)"
"$ROOT/scripts/fix-keycloak-pkce.sh" "$ENV_FILE" || {
  echo "⚠ Correctif Keycloak échoué — relance manuelle : ./scripts/fix-keycloak-pkce.sh $ENV_FILE"
}

echo
echo "✅ Stack DEV démarrée ($PROJECT)"
echo "   Portail  : ${PORTAL_PUBLIC_URL:-http://localhost:$GATEWAY_PORT}"
echo "   SYREV    : ${SYREV_FRONTEND_PUBLIC_URL:-http://localhost:$GATEWAY_PORT/syrev/}"
echo "   Keycloak : ${KEYCLOAK_PUBLIC_URL:-http://localhost:$GATEWAY_PORT}/admin"
echo
echo "   Logs     : docker compose --env-file $ENV_FILE logs -f"
echo "   Arrêt    : ./scripts/stop-dev.sh"
