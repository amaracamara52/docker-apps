#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"
ENV_FILE="${1:-.env.test}"
echo "⏹ Arrêt — $ENV_FILE"
docker compose --env-file "$ENV_FILE" down
