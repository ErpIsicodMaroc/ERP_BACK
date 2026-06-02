FROM eclipse-temurin:21-jre-alpine

LABEL maintainer="ERP Maroc Team"
LABEL service="developer-toolkit-service"
LABEL version="1.0.0"

WORKDIR /app

# Créer un utilisateur non-root
RUN addgroup -S spring && adduser -S spring -G spring

# Copier le JAR
COPY target/developer-toolkit-service-*.jar app.jar

# Changer les permissions
RUN chown spring:spring app.jar

USER spring:spring

# Exposer le port
EXPOSE 8096

# Health check
HEALTHCHECK --interval=30s --timeout=3s --start-period=40s --retries=3 \
  CMD wget --no-verbose --tries=1 --spider http://localhost:8096/actuator/health || exit 1

# Démarrage
ENTRYPOINT ["java", \
  "-Djava.security.egd=file:/dev/./urandom", \
  "-Dspring.profiles.active=${SPRING_PROFILES_ACTIVE:prod}", \
  "-jar", \
  "app.jar"]
