#!/usr/bin/env bash
# Initialise l'environnement PRODUCTION : bases syrev_prod + keycloak sur PostgreSQL
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
exec "$ROOT/scripts/init-test.sh" "${1:-.env.production}" "${2:-.env.production.example}"
