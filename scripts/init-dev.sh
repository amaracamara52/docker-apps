#!/usr/bin/env bash
# Initialise l'environnement DEV : .env + bases PostgreSQL
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

ENV_FILE="${1:-.env}"
ENV_EXAMPLE="${2:-.env.dev.example}"

echo "▶ Initialisation environnement DEV"

if [[ ! -f "$ENV_FILE" ]]; then
  if [[ -f "$ENV_EXAMPLE" ]]; then
    cp "$ENV_EXAMPLE" "$ENV_FILE"
    echo "  ✓ $ENV_FILE créé depuis $ENV_EXAMPLE"
  elif [[ -f .env.example ]]; then
    cp .env.example "$ENV_FILE"
    echo "  ✓ $ENV_FILE créé depuis .env.example"
  else
    echo "  ✗ Aucun modèle .env.dev.example / .env.example trouvé"
    exit 1
  fi
else
  echo "  ✓ $ENV_FILE existe déjà"
fi

set -a
# shellcheck disable=SC1090
source "$ENV_FILE"
set +a

DB_HOST_DOCKER="${DB_HOST_DOCKER:-host.docker.internal}"
DB_PORT="${DB_PORT:-5432}"
SYREV_DB_NAME="${SYREV_DB_NAME:-schedule-parc_db}"
KEYCLOAK_DB_NAME="${KEYCLOAK_DB_NAME:-keycloak}"
SYREV_DB_USER="${SYREV_DB_USER:-douane}"
SYREV_DB_PASSWORD="${SYREV_DB_PASSWORD:-douane2025}"
GATEWAY_PORT="${GATEWAY_PORT:-8284}"

create_db() {
  local db_name="$1"
  docker run --rm \
    --add-host=host.docker.internal:host-gateway \
    -e PGPASSWORD="$SYREV_DB_PASSWORD" \
    postgres:16-alpine \
    psql -h "$DB_HOST_DOCKER" -U "$SYREV_DB_USER" -d postgres \
    -tc "SELECT 1 FROM pg_database WHERE datname = '$db_name'" \
    | grep -q 1 \
    && echo "  ✓ Base $db_name existe" \
    || {
      echo "  → Création de la base $db_name..."
      docker run --rm \
        --add-host=host.docker.internal:host-gateway \
        -e PGPASSWORD="$SYREV_DB_PASSWORD" \
        postgres:16-alpine \
        psql -h "$DB_HOST_DOCKER" -U "$SYREV_DB_USER" -d postgres \
        -c "CREATE DATABASE \"$db_name\";"
      echo "  ✓ Base $db_name créée"
    }
}

echo
echo "▶ Vérification PostgreSQL depuis Docker ($DB_HOST_DOCKER:$DB_PORT)"
if ! docker run --rm \
  --add-host=host.docker.internal:host-gateway \
  -e PGPASSWORD="$SYREV_DB_PASSWORD" \
  postgres:16-alpine \
  psql -h "$DB_HOST_DOCKER" -U "$SYREV_DB_USER" -d postgres -c "SELECT 1;" >/dev/null 2>&1; then
  echo "  ✗ Impossible de joindre PostgreSQL"
  echo "    Vérifiez DB_HOST_DOCKER, utilisateur/mot de passe et que PostgreSQL écoute sur l'hôte."
  exit 1
fi
echo "  ✓ Connexion PostgreSQL OK"

create_db "$SYREV_DB_NAME"
create_db "$KEYCLOAK_DB_NAME"

if lsof -i ":$GATEWAY_PORT" -sTCP:LISTEN >/dev/null 2>&1; then
  echo
  echo "  ⚠ Port $GATEWAY_PORT déjà utilisé :"
  lsof -i ":$GATEWAY_PORT" -sTCP:LISTEN | tail -n +2 || true
  echo "    Arrêtez l'autre stack : ./scripts/stop-dev.sh"
fi

echo
echo "✅ Environnement DEV prêt — lancez : ./scripts/start-dev.sh"
