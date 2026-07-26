FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app

COPY pom.xml .
RUN mvn -B dependency:go-offline -Pdocker

COPY src ./src
RUN mvn -B package -DskipTests -Pdocker

FROM eclipse-temurin:17-jre-jammy
WORKDIR /app

RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/* \
    && groupadd -r app && useradd -r -g app app

COPY --from=build /app/target/schedule-parc-test-*.war app.war
RUN chown app:app app.war

USER app

EXPOSE 8091

HEALTHCHECK --interval=15s --timeout=10s --start-period=120s --retries=8 \
  CMD curl -sf http://127.0.0.1:8091/actuator/health || exit 1

ENTRYPOINT ["sh", "-c", "java -XX:+UseContainerSupport -Dspring.profiles.active=${SPRING_PROFILES_ACTIVE:-docker} -jar app.war"]
