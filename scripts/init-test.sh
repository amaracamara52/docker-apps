#!/usr/bin/env bash
# Initialise l'environnement TEST : bases PostgreSQL + droits schema public (PG 15+)
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

ENV_FILE="${1:-.env.test}"
ENV_EXAMPLE="${2:-.env.test.example}"

echo "▶ Initialisation environnement TEST"

if [[ ! -f "$ENV_FILE" ]]; then
  if [[ -f "$ENV_EXAMPLE" ]]; then
    cp "$ENV_EXAMPLE" "$ENV_FILE"
    echo "  ✓ $ENV_FILE créé depuis $ENV_EXAMPLE"
  else
    echo "  ✗ $ENV_EXAMPLE introuvable"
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
SYREV_DB_NAME="${SYREV_DB_NAME:-schedule-parc_db_test}"
KEYCLOAK_DB_NAME="${KEYCLOAK_DB_NAME:-keycloak_test}"
SYREV_DB_USER="${SYREV_DB_USER:-douane}"
SYREV_DB_PASSWORD="${SYREV_DB_PASSWORD:-douane2025}"
KEYCLOAK_DB_USER="${KEYCLOAK_DB_USER:-$SYREV_DB_USER}"
DB_ADMIN_USER="${DB_ADMIN_USER:-postgres}"
DB_ADMIN_PASSWORD="${DB_ADMIN_PASSWORD:-}"

if [[ -z "$DB_ADMIN_PASSWORD" ]]; then
  echo "  ✗ DB_ADMIN_PASSWORD requis dans $ENV_FILE (compte superuser PostgreSQL)"
  echo "    Exemple : DB_ADMIN_USER=postgres / DB_ADMIN_PASSWORD=..."
  exit 1
fi

try_psql_admin() {
  local host="$1"
  docker run --rm \
    --add-host=host.docker.internal:host-gateway \
    -e PGPASSWORD="$DB_ADMIN_PASSWORD" \
    postgres:16-alpine \
    psql -h "$host" -U "$DB_ADMIN_USER" -d postgres -c "SELECT 1;" >/dev/null 2>&1
}

# Détection automatique de l'hôte PG accessible depuis Docker (Ubuntu vs Mac)
resolve_db_host_docker() {
  local candidate seen=""
  for candidate in "${DB_HOST_DOCKER:-host.docker.internal}" "${DB_HOST:-}" "host.docker.internal"; do
    [[ -z "$candidate" ]] && continue
    [[ " $seen " == *" $candidate "* ]] && continue
    seen="$seen $candidate"
    if try_psql_admin "$candidate"; then
      if [[ "$candidate" != "${DB_HOST_DOCKER:-}" ]]; then
        echo "  ⚠ Connexion via $candidate (DB_HOST_DOCKER=${DB_HOST_DOCKER:-} inaccessible)"
        echo "    → Mettez à jour $ENV_FILE : DB_HOST_DOCKER=$candidate"
      fi
      DB_HOST_DOCKER="$candidate"
      return 0
    fi
  done
  return 1
}

if ! resolve_db_host_docker; then
  echo "  ✗ Aucun hôte PostgreSQL accessible depuis Docker"
  echo "    Essayez DB_HOST_DOCKER=${DB_HOST:-192.168.4.143} dans $ENV_FILE"
  exit 1
fi

psql_admin() {
  docker run --rm \
    --add-host=host.docker.internal:host-gateway \
    -e PGPASSWORD="$DB_ADMIN_PASSWORD" \
    postgres:16-alpine \
    psql -h "$DB_HOST_DOCKER" -U "$DB_ADMIN_USER" "$@"
}

psql_app() {
  docker run --rm \
    --add-host=host.docker.internal:host-gateway \
    -e PGPASSWORD="$SYREV_DB_PASSWORD" \
    postgres:16-alpine \
    psql -h "$DB_HOST_DOCKER" -U "$SYREV_DB_USER" "$@"
}

create_db() {
  local db_name="$1"
  if psql_admin -d postgres -tc "SELECT 1 FROM pg_database WHERE datname = '$db_name'" | grep -q 1; then
    echo "  ✓ Base $db_name existe"
  else
    echo "  → Création de la base $db_name..."
    psql_admin -d postgres -c "CREATE DATABASE \"$db_name\";"
    echo "  ✓ Base $db_name créée"
  fi
}

grant_app_user() {
  local db_name="$1"
  local app_user="$2"
  echo "  → Droits schema public sur $db_name pour $app_user"
  psql_admin -d "$db_name" -c "
    ALTER DATABASE \"$db_name\" OWNER TO \"$app_user\";
    GRANT ALL ON SCHEMA public TO \"$app_user\";
    GRANT CREATE ON SCHEMA public TO \"$app_user\";
    GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO \"$app_user\";
    GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO \"$app_user\";
    ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON TABLES TO \"$app_user\";
    ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT ALL ON SEQUENCES TO \"$app_user\";
  " >/dev/null
}

echo
echo "▶ Vérification PostgreSQL ($DB_HOST_DOCKER:$DB_PORT)"
if ! psql_admin -d postgres -c "SELECT 1;" >/dev/null 2>&1; then
  echo "  ✗ Connexion admin PostgreSQL impossible ($DB_ADMIN_USER)"
  exit 1
fi
echo "  ✓ Connexion admin OK"

create_db "$SYREV_DB_NAME"
create_db "$KEYCLOAK_DB_NAME"
grant_app_user "$SYREV_DB_NAME" "$SYREV_DB_USER"
grant_app_user "$KEYCLOAK_DB_NAME" "$KEYCLOAK_DB_USER"

echo
echo "▶ Test connexion application ($SYREV_DB_USER)"
psql_app -d "$SYREV_DB_NAME" -c "SELECT current_user, current_database();" >/dev/null
psql_app -d "$KEYCLOAK_DB_NAME" -c "SELECT current_user, current_database();" >/dev/null
psql_app -d "$KEYCLOAK_DB_NAME" -c "CREATE TABLE IF NOT EXISTS _init_perm_check (id int); DROP TABLE _init_perm_check;" >/dev/null
echo "  ✓ Droits CREATE sur schema public OK"

echo "$DB_HOST_DOCKER" > "$ROOT/.db_host_docker.resolved"
echo "  ✓ Hôte Docker PostgreSQL retenu : $DB_HOST_DOCKER"

echo
echo "✅ Environnement TEST prêt — lancez : ./scripts/start-test.sh"
