FROM eclipse-temurin:21.0.13.1_2-jdk-alpine-3.24 AS builder
WORKDIR /app

COPY .mvn/ .mvn
COPY mvnw pom.xml ./

RUN chmod +x mvnw

RUN ./mvnw -B dependency:go-offline

COPY src ./src

RUN ./mvnw -B clean package -Dmaven.test.skip=true -Dspotless.check.skip=true

FROM eclipse-temurin:21.0.13.1_2-jre-alpine-3.24

RUN apk add --no-cache postgresql-client

ARG APP_UID=10001
ARG APP_GID=10001

WORKDIR /app

RUN [ "${APP_UID}" -gt 0 ] \
        && [ "${APP_GID}" -gt 0 ] \
        && ! getent passwd "${APP_UID}" >/dev/null \
        && ! getent group "${APP_GID}" >/dev/null \
        && addgroup -S -g "${APP_GID}" spring \
        && adduser -S -u "${APP_UID}" -G spring spring \
        && mkdir -p /app/backups \
        && chown -R spring:spring /app

COPY --from=builder --chown=spring:spring \
    /app/target/gymApp-*.jar app.jar

ENV JAVA_TOOL_OPTIONS="-XX:InitialRAMPercentage=25.0 -XX:MaxRAMPercentage=75.0 -XX:+ExitOnOutOfMemoryError"

USER spring

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]