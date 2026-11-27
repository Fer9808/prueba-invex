#!/usr/bin/env sh
# Runs the DevSecOps checks locally, every tool inside a container (nothing installed on the host).
# Usage: ./scripts/devsecops-scan.sh
set -eu

PROJECT_DIR="$(cd "$(dirname "$0")/.." && pwd)"
IMAGE="${IMAGE:-employee-service:1.0.0}"
TRIVY_IMAGE="aquasec/trivy:0.58.1"
TRIVY_CACHE="employee-service-trivy"
cd "${PROJECT_DIR}"

step() { printf '\n==> %s\n' "$1"; }

step "Secrets scan (Gitleaks)"
docker run --rm -v "${PROJECT_DIR}":/repo zricethezav/gitleaks:v8.21.2 \
  detect --source /repo --config /repo/.gitleaks.toml --redact --no-banner

step "Dockerfile lint (Hadolint)"
docker run --rm -i -v "${PROJECT_DIR}/.hadolint.yaml":/.config/hadolint.yaml hadolint/hadolint:v2.12.0 < Dockerfile

step "Build, unit tests, coverage gate, SAST (SpotBugs + FindSecBugs) and SBOM (CycloneDX)"
./scripts/mvn-docker.sh -Psast clean verify

step "Dependency scan over the SBOM (Trivy SCA)"
docker run --rm -v "${PROJECT_DIR}":/src -v "${TRIVY_CACHE}":/root/.cache "${TRIVY_IMAGE}" \
  sbom --quiet --exit-code 1 --severity HIGH,CRITICAL --ignorefile /src/.trivyignore.yaml /src/target/bom.json

step "IaC / misconfiguration scan (Trivy config)"
docker run --rm -v "${PROJECT_DIR}":/src -v "${TRIVY_CACHE}":/root/.cache "${TRIVY_IMAGE}" \
  config --quiet --exit-code 1 --severity HIGH,CRITICAL /src

step "Container image build and scan (Trivy image)"
docker build -q -t "${IMAGE}" . >/dev/null
docker run --rm -v /var/run/docker.sock:/var/run/docker.sock -v "${PROJECT_DIR}":/src \
  -v "${TRIVY_CACHE}":/root/.cache "${TRIVY_IMAGE}" \
  image --quiet --exit-code 1 --severity HIGH,CRITICAL --ignore-unfixed \
  --ignorefile /src/.trivyignore.yaml "${IMAGE}"

printf '\nAll DevSecOps checks passed.\n'
