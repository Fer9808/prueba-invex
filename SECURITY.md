# Security and DevSecOps

## Controls in the delivery pipeline

Every control runs in a container, both locally (`./scripts/devsecops-scan.sh`) and in CI
(`.github/workflows/ci.yml`, `Jenkinsfile`). Any HIGH or CRITICAL finding fails the build.

| Stage | Tool | What it protects against |
|-------|------|--------------------------|
| Secrets scan | Gitleaks | Credentials committed to the repository (full git history) |
| Unit & integration tests | JUnit 5, Mockito, MockMvc | Regressions, including authorization rules |
| Coverage gate | JaCoCo (≥ 80 % lines) | Untested code reaching the main branch |
| SAST | SpotBugs + FindSecBugs, CodeQL (`security-extended`) | Injection, log forging, insecure configuration, unsafe code |
| SBOM | CycloneDX (`target/bom.json`) | Supply chain visibility and auditability |
| SCA | Trivy over the SBOM, Dependabot | Known vulnerable dependencies |
| Dockerfile lint | Hadolint | Image build bad practices |
| IaC / misconfiguration | Trivy config | Insecure Dockerfile / compose settings |
| Image scan | Trivy image | Vulnerable OS packages and libraries in the final image |

## Application security

- Authentication: stateless HTTP Basic with BCrypt-hashed credentials loaded from environment variables;
  the service does not start without them.
- Authorization: `ROLE_USER` can read, `ROLE_ADMIN` can create, update and delete.
- CSRF is disabled on purpose: the API is stateless and uses no cookies or sessions.
- Security headers: Content-Security-Policy, HSTS, `X-Frame-Options: DENY`, `X-Content-Type-Options`,
  `Referrer-Policy: no-referrer`.
- Input validation on every payload and parameter; unknown JSON properties are rejected.
- Error responses never include stack traces or internal messages.
- Logs mask `Authorization`, cookies and API keys, and sanitize client values to prevent log forging.
- Correlation id (`X-Correlation-Id`) on every request for traceability.
- Swagger UI / OpenAPI can be disabled per environment with `API_DOCS_ENABLED=false`.

## Container security

- Multi-stage build; the runtime image only contains the JRE and the application.
- Runs as an unprivileged user (UID 10001); OS packages are upgraded at build time.
- docker-compose hardening: read-only root filesystem, `no-new-privileges`, all Linux capabilities dropped,
  CPU/memory limits, database port bound to localhost only.
- Secrets come from a git-ignored `.env` file (template: `.env.example`).

## Dependency risk management

The exercise requires Spring Boot 2.7.x, whose open source support ended in November 2023.
Every library with an open source fix compatible with Boot 2.7 is pinned to its patched version in `pom.xml`
(Tomcat, Spring Framework 5.3.39, Spring Security 5.7.14, Jackson, Logback, SnakeYAML, H2).

The remaining findings have no compatible open source fix. Each one is recorded in `.trivyignore.yaml` with its
justification, mitigation and an expiry date, after which the pipeline fails again and forces a review.
Mitigations applied:

- CVE-2025-22228: configured passwords are limited to 72 characters, the BCrypt input limit.
- CVE-2026-22733: Cloud Foundry actuator endpoints are disabled.
- Only `health` and `info` actuator endpoints are exposed.

**Removal plan:** migrate to Spring Boot 3.5.x (javax → jakarta, Spring Security 6), which clears every
accepted finding.

## Recommended next steps

- Replace HTTP Basic with OAuth2 / OIDC (e.g. Keycloak) and JWT resource server.
- Store secrets in a vault (HashiCorp Vault, AWS Secrets Manager) instead of environment files.
- DAST with OWASP ZAP against the running container in a staging stage.
- Sign images and SBOMs (Cosign) and enforce signature verification at deploy time.
- Pin base images by digest; rate limiting and TLS termination at the API gateway.
- SonarQube quality gate for maintainability metrics.
