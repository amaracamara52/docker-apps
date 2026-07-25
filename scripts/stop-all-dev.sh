#!/usr/bin/env bash
# Arrête toutes les stacks dev connues (libère le port 8284)
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
cd "$ROOT"

PORT="${1:-8284}"
echo "⏹ Arrêt des stacks utilisant le port $PORT..."

for PROJECT in douane-dev douanes-dev postgress-dev version_1; do
  if docker ps -a --format '{{.Names}}' 2>/dev/null | grep -q "^${PROJECT}-"; then
    echo "  → docker compose -p $PROJECT down"
    docker compose -p "$PROJECT" down 2>/dev/null || true
  fi
done

# Conteneurs gateway orphelins
while IFS= read -r name; do
  [[ -z "$name" ]] && continue
  echo "  → docker stop $name"
  docker stop "$name" 2>/dev/null || true
  docker rm "$name" 2>/dev/null || true
done < <(docker ps --format '{{.Names}}\t{{.Ports}}' 2>/dev/null | grep ":${PORT}->" | cut -f1 || true)

echo "✅ Port $PORT libéré"
