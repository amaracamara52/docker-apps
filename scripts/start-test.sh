#!/usr/bin/env bash
# Démarre l'environnement TEST / recette — port 8284, bases *_test
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

REPLACE=false
if [[ "${1:-}" == "--replace" ]]; then
  REPLACE=true
  shift
fi

ENV_FILE="${1:-.env.test}"
if [[ ! -f "$ENV_FILE" ]]; then
  echo "⚠  $ENV_FILE absent — copie depuis .env.test.example"
  cp .env.test.example "$ENV_FILE"
fi

"$ROOT/scripts/init-test.sh" "$ENV_FILE"

set -a
# shellcheck disable=SC1090
source "$ENV_FILE"
set +a

if [[ -f "$ROOT/.db_host_docker.resolved" ]]; then
  DB_HOST_DOCKER="$(tr -d '[:space:]' < "$ROOT/.db_host_docker.resolved")"
  export DB_HOST_DOCKER
fi

GATEWAY_PORT="${GATEWAY_PORT:-8284}"
PROJECT="${COMPOSE_PROJECT_NAME:-douanes-test}"

echo "▶ Environnement TEST — projet: $PROJECT, port: $GATEWAY_PORT"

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
      if [[ "$other_project" == "$container" ]]; then
        docker stop "$container" 2>/dev/null || true
        continue
      fi
      docker compose -p "$other_project" down 2>/dev/null || docker stop "$container" 2>/dev/null || true
    done <<< "$BLOCKING"
    for known in douane-dev douanes-dev douanes-test douanes-prod; do
      [[ "$known" == "$PROJECT" ]] && continue
      docker compose -p "$known" down 2>/dev/null || true
    done
    sleep 3
  else
    echo
    echo "✗ Port $GATEWAY_PORT occupé. Relancez avec : ./scripts/start-test.sh --replace"
    exit 1
  fi
fi

UP_FLAGS=(-d --build)
if [[ "$REPLACE" == true ]]; then
  UP_FLAGS+=(--force-recreate)
  export BUILD_ID="$(date +%s)"
  echo "▶ Rebuild frontends (--no-cache) BUILD_ID=$BUILD_ID"
  docker compose --env-file "$ENV_FILE" build --no-cache portal-dgd syrev-frontend
fi

docker compose --env-file "$ENV_FILE" up "${UP_FLAGS[@]}"

echo
echo "▶ Keycloak : HTTP recette (PKCE S256, SSL désactivé)"
FIX_KC_ARGS=("$ENV_FILE")
if [[ "$REPLACE" == true ]]; then
  FIX_KC_ARGS+=(--reset-realm)
fi
"$ROOT/scripts/fix-keycloak-pkce.sh" "${FIX_KC_ARGS[@]}" || {
  echo "⚠ Correctif Keycloak échoué — relance : sudo ./scripts/fix-keycloak-pkce.sh --reset-realm $ENV_FILE"
}

echo
echo "▶ Redémarrage services dépendants de Keycloak"
docker compose --env-file "$ENV_FILE" up -d portal-dgd syrev-backend syrev-frontend

echo
echo "▶ Recréation gateway (résolution DNS upstream à jour — important sur Ubuntu)"
docker compose --env-file "$ENV_FILE" up -d --force-recreate --no-deps gateway

echo "▶ Attente backend SYREV (/actuator/health)..."
BACKEND_OK=false
for _ in $(seq 1 60); do
  code=$(curl -s -o /dev/null -w '%{http_code}' --connect-timeout 5 "http://127.0.0.1:${GATEWAY_PORT}/actuator/health" 2>/dev/null || echo "000")
  if [[ "$code" == "200" ]]; then
    BACKEND_OK=true
    break
  fi
  sleep 3
done
if [[ "$BACKEND_OK" != true ]]; then
  echo "  ⚠ Backend SYREV indisponible (HTTP $code) — voir : docker compose --env-file $ENV_FILE logs syrev-backend"
fi

echo "▶ Attente SYREV frontend..."
for _ in $(seq 1 30); do
  code=$(curl -s -o /dev/null -w '%{http_code}' --connect-timeout 3 "http://127.0.0.1:${GATEWAY_PORT}/syrev/" 2>/dev/null || echo "000")
  if [[ "$code" == "200" ]]; then
    break
  fi
  sleep 2
done

echo "▶ Vérification i18n SYREV (/syrev/assets/i18n/fr.json)..."
I18N_OK=false
i18n_body="$(curl -s --connect-timeout 5 "http://127.0.0.1:${GATEWAY_PORT}/syrev/assets/i18n/fr.json" 2>/dev/null || true)"
if [[ "$i18n_body" == \{* ]]; then
  I18N_OK=true
else
  echo "  ⚠ i18n renvoie du HTML ou est absent — rebuild syrev-frontend + recreate gateway"
fi

echo "▶ Attente disponibilité portail..."
READY=false
ASSETS_OK=false
for _ in $(seq 1 45); do
  code=$(curl -s -o /dev/null -w '%{http_code}' --connect-timeout 3 "http://127.0.0.1:${GATEWAY_PORT}/" 2>/dev/null || echo "000")
  if [[ "$code" == "200" ]]; then
    READY=true
    main_js="$(curl -s "http://127.0.0.1:${GATEWAY_PORT}/" 2>/dev/null | grep -oE 'main-[A-Z0-9]+\.js' | head -1 || true)"
    if [[ -n "$main_js" ]]; then
      mime="$(curl -sI "http://127.0.0.1:${GATEWAY_PORT}/${main_js}" 2>/dev/null | grep -i '^content-type:' | head -1 || true)"
      if echo "$mime" | grep -qi 'javascript'; then
        ASSETS_OK=true
      else
        echo "  ⚠ ${main_js} → ${mime:-Content-Type manquant} (attendu: application/javascript)"
      fi
    fi
    break
  fi
  sleep 2
done

echo
if [[ "$READY" == true ]]; then
  echo "✅ Stack TEST démarrée ($PROJECT)"
  if [[ "$BACKEND_OK" != true ]]; then
    echo "⚠ API SYREV en 502 — ./scripts/diagnose-test.sh $ENV_FILE"
  fi
  if [[ "$ASSETS_OK" != true ]]; then
    echo "⚠ Bundles JS — relancez : ./scripts/start-test.sh --replace"
    echo "  Puis hard refresh navigateur (Ctrl+Shift+R)"
  fi
  if [[ "$I18N_OK" != true ]]; then
    echo "⚠ i18n SYREV — docker compose --env-file $ENV_FILE up -d --force-recreate gateway syrev-frontend"
  fi
else
  echo "⚠ Stack démarrée mais le portail répond HTTP $code (502 ?)"
  echo "  Lancez le diagnostic : ./scripts/diagnose-test.sh"
fi

echo "   Portail  : ${PORTAL_PUBLIC_URL:-http://localhost:$GATEWAY_PORT}"
echo "   SYREV    : ${SYREV_FRONTEND_PUBLIC_URL:-http://localhost:$GATEWAY_PORT/syrev/}"
echo "   Keycloak : ${KEYCLOAK_PUBLIC_URL:-http://localhost:$GATEWAY_PORT}/admin"
echo
echo "   Logs     : docker compose --env-file $ENV_FILE logs -f"
echo "   Diagnostic: ./scripts/diagnose-test.sh"
echo "   Arrêt    : ./scripts/stop-test.sh"

if [[ "$READY" != true ]]; then
  exit 1
fi
