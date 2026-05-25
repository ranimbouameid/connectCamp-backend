# ============================================================
# Stage 1 — BUILD
# Eclipse Temurin 17 (JDK) + Maven pour compiler le projet
# ============================================================
FROM eclipse-temurin:17-jdk-alpine AS builder

# FIX: install Maven explicitly — the JDK image does not include it
RUN apk add --no-cache maven

WORKDIR /build

# Copier uniquement le pom.xml d'abord → couche de cache Maven
# Si les sources changent mais pas le pom.xml, les dépendances
# ne sont pas re-téléchargées (gain de temps CI/CD).
COPY pom.xml .

# Télécharger toutes les dépendances en avance (offline après)
RUN mvn dependency:go-offline -B --no-transfer-progress

# Copier le code source
COPY src ./src

# Compiler et packager (skip tests → exécutés séparément en CI)
RUN mvn package -DskipTests -B --no-transfer-progress

# ============================================================
# Stage 2 — RUNTIME
# Eclipse Temurin 17 JRE seul (image ~200 MB vs ~500 MB JDK)
# ============================================================
FROM eclipse-temurin:17-jre-alpine AS runtime

# Métadonnées OCI
LABEL maintainer="ESPRIT – ProjetPiDev" \
      app="campway-backend" \
      version="0.0.1-SNAPSHOT" \
      java="17" \
      framework="spring-boot-3.4.4"

# ── Sécurité : utilisateur non-root ─────────────────────────
RUN addgroup -S campway && adduser -S campway -G campway

WORKDIR /app

# FIX: create the uploads directory so Spring Boot file uploads don't crash
# (matches the volume mount path in docker-compose.yaml: /app/uploads)
RUN mkdir -p uploads && chown campway:campway uploads

# Copier uniquement le JAR final depuis le stage builder
COPY --from=builder /build/target/*.jar app.jar

# Changer le propriétaire
RUN chown campway:campway app.jar

USER campway

# ── Variables d'environnement (surchargeables au démarrage) ──
# FIX: sensitive values are left empty — never hardcode secrets in the image.
#      Always inject DB_PASSWORD, JWT_SECRET, MAIL_PASSWORD at runtime via
#      docker-compose environment or a secrets manager.
ENV SPRING_DATASOURCE_URL="jdbc:mysql://mysql:3306/CampwayDB?createDatabaseIfNotExist=true&useUnicode=true&serverTimezone=UTC" \
    DB_USERNAME="root" \
    DB_PASSWORD="" \
    JWT_SECRET="" \
    MAIL_USERNAME="" \
    MAIL_PASSWORD="" \
    JAVA_OPTS="-Xms256m -Xmx512m -XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0"

# Port exposé (correspond à server.port dans application.properties)
EXPOSE 9099

# ── Health check intégré ─────────────────────────────────────
# Spring Actuator expose /actuator/health sur le même port
HEALTHCHECK --interval=30s --timeout=5s --start-period=60s --retries=3 \
  CMD wget -qO- http://localhost:9099/actuator/health | grep -q '"status":"UP"' || exit 1

# ── Point d'entrée ───────────────────────────────────────────
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]