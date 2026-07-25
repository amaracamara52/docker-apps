#!/usr/bin/env bash
# Arrête l'environnement DEV
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"
ENV_FILE="${1:-.env}"
echo "⏹ Arrêt environnement DEV — $ENV_FILE"
docker compose --env-file "$ENV_FILE" down
