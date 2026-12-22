# Multi-stage build. Build context is the repo root:
#   docker build -f docs/deploy/docker/Dockerfile -t url-shortener .
FROM eclipse-temurin:21-jdk AS build
WORKDIR /workspace
COPY gradlew settings.gradle build.gradle gradle.properties ./
COPY gradle ./gradle
COPY apps/backend/build.gradle apps/backend/build.gradle
RUN ./gradlew :apps:backend:dependencies --no-daemon -q || true
COPY apps/backend/src apps/backend/src
RUN ./gradlew :apps:backend:bootJar --no-daemon -x test

FROM eclipse-temurin:21-jre
WORKDIR /app
RUN groupadd -r app && useradd -r -g app app
COPY --from=build /workspace/apps/backend/build/libs/*.jar app.jar
USER app
EXPOSE 8080
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
