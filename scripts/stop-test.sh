#!/usr/bin/env bash
# Arrête l'environnement TEST / recette
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"
ENV_FILE="${1:-.env.test}"
echo "⏹ Arrêt environnement TEST — $ENV_FILE"
docker compose --env-file "$ENV_FILE" down
