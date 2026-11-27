#!/usr/bin/env sh
# Runs the Postman collection against the running service with Newman, inside a container.
# Usage: ./scripts/api-tests.sh [baseUrl]   (default: http://host.docker.internal:8080)
set -eu

PROJECT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
BASE_URL="${1:-http://host.docker.internal:8080}"

# Credentials are read from .env when present, so the collection works with your own values
if [ -f "${PROJECT_DIR}/.env" ]; then
  set -a; . "${PROJECT_DIR}/.env"; set +a
fi

exec docker run --rm --add-host=host.docker.internal:host-gateway \
  -v "${PROJECT_DIR}/postman":/etc/newman \
  postman/newman:6-alpine run employee-service.postman_collection.json \
  --env-var "baseUrl=${BASE_URL}" \
  --env-var "readerUser=${API_READER_USERNAME:-reader}" \
  --env-var "readerPassword=${API_READER_PASSWORD:-ChangeMe_Reader_2025}" \
  --env-var "adminUser=${API_ADMIN_USERNAME:-admin}" \
  --env-var "adminPassword=${API_ADMIN_PASSWORD:-ChangeMe_Admin_2025}"
