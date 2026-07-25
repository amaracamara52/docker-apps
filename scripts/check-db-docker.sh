#!/usr/bin/env bash
# Teste la connexion PostgreSQL depuis un conteneur Docker (comme Keycloak/backend).
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

ENV_FILE="${1:-.env}"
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

echo "▶ Test PostgreSQL depuis Docker"
echo "  Host conteneur : $DB_HOST_DOCKER:$DB_PORT"
echo "  User           : $SYREV_DB_USER"
echo "  Bases          : $SYREV_DB_NAME, $KEYCLOAK_DB_NAME"
echo

docker run --rm \
  --add-host=host.docker.internal:host-gateway \
  -e PGPASSWORD="$SYREV_DB_PASSWORD" \
  postgres:16-alpine \
  psql -h "$DB_HOST_DOCKER" -U "$SYREV_DB_USER" -d "$SYREV_DB_NAME" -c "SELECT current_user, current_database();"

docker run --rm \
  --add-host=host.docker.internal:host-gateway \
  -e PGPASSWORD="$SYREV_DB_PASSWORD" \
  postgres:16-alpine \
  psql -h "$DB_HOST_DOCKER" -U "$SYREV_DB_USER" -d "$KEYCLOAK_DB_NAME" -c "SELECT current_user, current_database();"

echo
echo "✅ Connexion PostgreSQL OK depuis Docker"
