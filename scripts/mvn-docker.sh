#!/usr/bin/env sh
# Runs Maven inside a container so nothing needs to be installed on the host.
# The local repository lives in a Docker volume, not in the host home directory.
# Usage: ./scripts/mvn-docker.sh clean verify
set -eu

PROJECT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
MAVEN_IMAGE="${MAVEN_IMAGE:-maven:3.9-eclipse-temurin-17}"
M2_VOLUME="${M2_VOLUME:-employee-service-m2}"

exec docker run --rm \
  -v "${PROJECT_DIR}":/workspace \
  -v "${M2_VOLUME}":/root/.m2 \
  -w /workspace \
  "${MAVEN_IMAGE}" \
  mvn -B "$@"
