# Employee Service

Resilient and secure REST microservice to manage employees, built with **Java 17**, **Spring Boot 2.7**,
**Spring Data JPA**, **Oracle Database** and **Spring Security**, following DevSecOps practices.

The only prerequisite is **Docker** (with Docker Compose v2). Build, tests, database and security scans run in
containers. Nothing has to be installed on the host.

---

## Table of contents

1. [Tech stack](#tech-stack)
2. [Quick start](#quick-start)
3. [API](#api)
4. [Data model and rules](#data-model-and-rules)
5. [Error handling](#error-handling)
6. [Security](#security)
7. [Logging and observability](#logging-and-observability)
8. [Tests](#tests)
9. [DevSecOps](#devsecops)
10. [Configuration](#configuration)
11. [Project structure](#project-structure)
12. [Git Flow](#git-flow)
13. [Evidence](#evidence)

---

## Tech stack

| Concern | Choice |
|---------|--------|
| Language / framework | Java 17, Spring Boot 2.7.18 |
| Persistence | Spring Data JPA / Hibernate, Flyway migrations |
| Database | Oracle Database 23 Free (Docker); H2 in Oracle mode for local runs and tests |
| API docs | springdoc-openapi (Swagger UI + OpenAPI 3 contract) |
| Security | Spring Security (HTTP Basic, BCrypt, roles) |
| Operations | Spring Boot Actuator (health, liveness, readiness) |
| Tests | JUnit 5, Mockito, MockMvc, AssertJ, Postman/Newman |
| Quality / security | JaCoCo, SpotBugs + FindSecBugs, CodeQL, CycloneDX, Trivy, Gitleaks, Hadolint |
| Delivery | Docker multi-stage image, docker-compose, GitHub Actions, Jenkinsfile |

## Quick start

```bash
# 1. Create your local environment file and change the passwords
cp .env.example .env

# 2. Build the image and start Oracle + the service
docker compose up -d --build

# 3. Wait until the service is healthy (Oracle takes ~30-60 s on first start)
docker compose ps
curl http://localhost:8080/actuator/health
```

| URL | Description |
|-----|-------------|
| http://localhost:8080/swagger-ui.html | Swagger UI (use the credentials from `.env`) |
| http://localhost:8080/v3/api-docs | OpenAPI contract (JSON) |
| http://localhost:8080/v3/api-docs.yaml | OpenAPI contract (YAML), also versioned in [`docs/openapi.yaml`](docs/openapi.yaml) |
| http://localhost:8080/actuator/health | Health check (public) |

Stop everything with `docker compose down`, or `docker compose down -v` to also delete the database volume.

### Run without Oracle

The `local` profile (the default outside Docker) uses an in-memory H2 database in Oracle mode. Development
credentials are `reader / reader-local-pwd` and `admin / admin-local-pwd`.

```bash
docker run --rm -p 8080:8080 -v "$PWD":/workspace -v employee-service-m2:/root/.m2 -w /workspace \
  maven:3.9-eclipse-temurin-17 mvn -B spring-boot:run
```

## API

Base path: `/employees`. JSON in and out. All endpoints require HTTP Basic authentication.

| Method | Path | Role | Success | Errors |
|--------|------|------|---------|--------|
| GET | `/employees` | USER, ADMIN | 200 list | 401 |
| GET | `/employees/{id}` | USER, ADMIN | 200 | 400, 401, 404 |
| POST | `/employees` | ADMIN | 201 list | 400, 401, 403, 422 |
| PUT | `/employees/{id}` | ADMIN | 200 | 400, 401, 403, 404, 422 |
| DELETE | `/employees/{id}` | ADMIN | 204 | 400, 401, 403, 404 |
| GET | `/employees/search?name={name}` | USER, ADMIN | 200 list (may be empty) | 400, 401 |

### Examples

```bash
source .env
ADMIN="$API_ADMIN_USERNAME:$API_ADMIN_PASSWORD"
READER="$API_READER_USERNAME:$API_READER_PASSWORD"

# Create one or several employees in a single request (a single JSON object is also accepted)
curl -u "$ADMIN" -H 'Content-Type: application/json' http://localhost:8080/employees -d '[
  {"firstName":"Juan","middleName":"Carlos","paternalSurname":"Perez","maternalSurname":"Lopez",
   "age":30,"sex":"MALE","birthDate":"15-03-1995","jobTitle":"Software Engineer"},
  {"firstName":"Maria","paternalSurname":"Gomez","age":28,"sex":"FEMALE",
   "birthDate":"01-01-1997","jobTitle":"QA Engineer","active":true}
]'

curl -u "$READER" http://localhost:8080/employees
curl -u "$READER" http://localhost:8080/employees/1
curl -u "$READER" "http://localhost:8080/employees/search?name=jua"

# Partial update: only the fields sent are changed
curl -u "$ADMIN" -X PUT -H 'Content-Type: application/json' http://localhost:8080/employees/1 \
  -d '{"jobTitle":"Tech Lead","active":false}'

curl -u "$ADMIN" -X DELETE http://localhost:8080/employees/1
```

> Ages in the examples must match the birth date on the day you run them (see the rules below).

### Postman

Import [`postman/employee-service.postman_collection.json`](postman/employee-service.postman_collection.json).
It contains every endpoint plus error and security scenarios, each with automated assertions. Credentials
are collection variables that match `.env.example`.

## Data model and rules

| Field | Type | Rules |
|-------|------|-------|
| `id` | number | Generated (identity) |
| `firstName` | string | Required, max 50, letters/spaces/`'`/`-` |
| `middleName` | string | Optional, max 50, same pattern |
| `paternalSurname` | string | Required, max 50, same pattern |
| `maternalSurname` | string | Optional, max 50, same pattern |
| `age` | number | Required, 18-100, **must match `birthDate`** |
| `sex` | enum | `MALE`, `FEMALE`, `OTHER` |
| `birthDate` | string | Required, format **`dd-MM-yyyy`**, in the past |
| `jobTitle` | string | Required, max 100 |
| `createdAt` | string | Set automatically on insert (`dd-MM-yyyy HH:mm:ss`), read-only |
| `active` | boolean | Defaults to `true` |

- **Bulk insert is atomic:** if one employee in the request is invalid, none is stored.
- **POST** accepts up to 100 employees per request.
- **PUT** works as a partial update. Omitted or `null` fields keep their value, and an empty body is rejected.
- **Search** is case-insensitive and partial (minimum 2 characters). It matches the first name, middle name
  and both surnames.
- Text values are trimmed and repeated spaces are collapsed. Unknown JSON properties are rejected.
- The schema is versioned with Flyway (`src/main/resources/db/migration`) and includes check constraints and
  indexes.

## Error handling

Every error uses the same body, without stack traces or internal details:

```json
{
  "timestamp": "27-11-2026 18:21:08",
  "status": 400,
  "error": "Bad Request",
  "message": "Request validation failed",
  "path": "/employees",
  "correlationId": "4f1c2b0e-8d1e-4a43-9a0e-3c8c3f1d2a77",
  "violations": [
    { "field": "[0].firstName", "message": "must not be blank" }
  ]
}
```

| Status | When |
|--------|------|
| 400 | Bean validation errors, malformed JSON, wrong date format, invalid enum, unknown property, bad id |
| 401 | Missing or invalid credentials |
| 403 | Authenticated user without the required role |
| 404 | Employee not found (`EmployeeNotFoundException`) |
| 405 / 415 | Unsupported method or content type |
| 409 | Database integrity violation |
| 422 | Business rule broken, e.g. age does not match birth date (`AgeMismatchException`) |
| 500 | Unexpected error (logged with correlation id, generic message to the client) |

## Security

- **HTTP Basic, stateless.** Passwords are hashed with BCrypt, and credentials come from environment
  variables. The service will not start without them.
- **Roles.** `USER` can only read. `ADMIN` can read and write.
- **Security headers.** The service sends CSP, HSTS, `X-Frame-Options: DENY`, `nosniff` and
  `Referrer-Policy`.
- **Hardened container.** The app runs as a non-root user on a read-only filesystem, with all Linux
  capabilities dropped and `no-new-privileges` set.

See [SECURITY.md](SECURITY.md) for the full controls, accepted risks and next steps.

## Logging and observability

- Logging is configured in `application.yml`: pattern, levels, and file rotation. In containers, logs go
  to stdout only.
- Each request gets an `X-Correlation-Id`. If the client sends one, it is reused, otherwise one is
  generated. It is returned in the response header and in error bodies, and it is printed on every log line.
- Every request is logged with its headers, status and duration. The `Authorization`, `Cookie` and API key
  headers are masked, and client values are sanitized against log forging.
- Actuator exposes `health` (with `liveness` and `readiness` groups) and `info`.

```bash
docker compose logs -f app
```

## Tests

```bash
# Unit + integration tests, JaCoCo coverage gate (>= 80 %), SAST and SBOM
./scripts/mvn-docker.sh -Psast verify

# API tests: runs the Postman collection with Newman against the running stack
./scripts/api-tests.sh
```

| Level | What | Where |
|-------|------|-------|
| Unit | Service with Mockito, mapper, business rules, logging filters | `src/test/.../service`, `mapper`, `logging` |
| Web slice | Controller with MockMvc: status codes, validation, error bodies | `EmployeeControllerTest` |
| Persistence | Repository and Flyway schema on H2 in Oracle mode | `EmployeeRepositoryTest` |
| Integration | Full stack: security, MVC, JPA, transactions | `EmployeeApiIntegrationTest` |
| API / contract | Postman collection, 18 requests and 29 assertions | `postman/` |

Reports: `target/site/jacoco/index.html` (coverage) and `target/surefire-reports/`.

## DevSecOps

```bash
./scripts/devsecops-scan.sh
```

This single command runs the same checks as the CI pipelines:

**Gitleaks** (secrets) → **Hadolint** (Dockerfile) → **tests + JaCoCo gate** → **SpotBugs/FindSecBugs**
(SAST) → **CycloneDX** (SBOM) → **Trivy** (dependencies, misconfiguration and image).

- **GitHub Actions:** `.github/workflows/ci.yml` (pipeline) and `codeql.yml` (CodeQL SAST). Dependabot is
  configured for Maven, Docker and GitHub Actions.
- **Jenkins:** `Jenkinsfile` runs the same stages, using Docker agents.

## Configuration

| Variable | Description | Default |
|----------|-------------|---------|
| `SPRING_PROFILES_ACTIVE` | `local` (H2) or `oracle` | `local` (`oracle` in the image) |
| `DB_URL` | JDBC URL | `jdbc:oracle:thin:@//localhost:1521/FREEPDB1` |
| `DB_USERNAME` / `DB_PASSWORD` | Application schema credentials | required with `oracle` |
| `ORACLE_PASSWORD` | Oracle SYS/SYSTEM password (database container) | required |
| `API_READER_USERNAME` / `API_READER_PASSWORD` | Read-only API user (password 12-72 chars) | required |
| `API_ADMIN_USERNAME` / `API_ADMIN_PASSWORD` | Administrator API user (password 12-72 chars) | required |
| `API_DOCS_ENABLED` | Expose Swagger UI / OpenAPI | `true` |
| `LOG_HEADERS_ENABLED` | Log request headers (masked) | `true` |
| `APP_LOG_LEVEL` | Application log level | `INFO` |
| `DB_POOL_MAX` | Hikari maximum pool size | `10` |

## Project structure

```
src/main/java/com/invex/employee
├── config/        # OpenAPI and clock beans
├── constants/     # API paths, validation limits, messages, security and trace keys
├── controller/    # REST controller + OpenAPI contract interface (EmployeeApi)
├── domain/        # JPA entity and enums
├── dto/           # Request/response records and error body
├── exception/     # Custom exceptions and global handler
├── logging/       # Correlation id and request logging filters
├── mapper/        # DTO <-> entity mapping
├── repository/    # Spring Data JPA repository
├── security/      # Spring Security configuration
└── service/       # Use cases (interface + implementation) and business rules
```

Design notes:
- **Layers.** The code is split into controller, service, repository and domain layers. The controller depends
  on the `EmployeeService` interface, not on its implementation (dependency inversion).
- **Single responsibility.** Mapping, business rules, error translation and security each live in their own
  class.
- **Records and functional style.** DTOs are records. Mapping and partial updates use streams, `Optional`
  and method references.
- **No magic values.** Limits, paths and messages are defined in `constants`.

## Git Flow

- `main`: released versions, tagged (`v1.0.0`).
- `develop`: integration branch.
- `feature/*`: one branch per feature, merged into `develop` with `--no-ff`.
- `release/*`: release preparation, merged into `main` and back into `develop`.
- Commit messages follow Conventional Commits (`feat:`, `fix:`, `docs:`, `chore:`).

## Evidence

Screenshots and recordings of the running service go in `docs/evidence/`.
