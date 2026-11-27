# syntax=docker/dockerfile:1.7

# ---------- Build stage ----------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /workspace

# Resolve dependencies first so they are cached between builds
COPY pom.xml .
RUN --mount=type=cache,target=/root/.m2 mvn -B -q dependency:go-offline

COPY src ./src
ARG SKIP_TESTS=true
RUN --mount=type=cache,target=/root/.m2 mvn -B -q package -DskipTests=${SKIP_TESTS} \
    && java -Djarmode=layertools -jar target/employee-service-*.jar extract --destination target/layers

# ---------- Runtime stage ----------
FROM eclipse-temurin:17-jre-noble AS runtime

LABEL org.opencontainers.image.title="employee-service" \
      org.opencontainers.image.description="Employee management REST microservice" \
      org.opencontainers.image.version="1.0.0"

# Patch OS packages and create an unprivileged user
RUN apt-get update \
    && apt-get upgrade -y --no-install-recommends \
    && rm -rf /var/lib/apt/lists/* \
    && groupadd --system --gid 10001 app \
    && useradd --system --uid 10001 --gid app --home-dir /app --shell /usr/sbin/nologin app

WORKDIR /app

# Layered jar: dependencies change less often than application code
COPY --from=build --chown=app:app /workspace/target/layers/dependencies/ ./
COPY --from=build --chown=app:app /workspace/target/layers/spring-boot-loader/ ./
COPY --from=build --chown=app:app /workspace/target/layers/snapshot-dependencies/ ./
COPY --from=build --chown=app:app /workspace/target/layers/application/ ./

USER 10001:10001

ENV JAVA_OPTS="-XX:MaxRAMPercentage=75 -XX:+ExitOnOutOfMemoryError -Djava.security.egd=file:/dev/./urandom" \
    SPRING_PROFILES_ACTIVE=oracle \
    LOG_FILE=""

EXPOSE 8080

HEALTHCHECK --interval=15s --timeout=3s --start-period=60s --retries=5 \
    CMD curl -fsS http://127.0.0.1:8080/actuator/health/readiness || exit 1

ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS org.springframework.boot.loader.JarLauncher"]
