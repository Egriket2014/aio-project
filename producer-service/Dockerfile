FROM maven:3.9-eclipse-temurin-24 AS build
WORKDIR /workspace

COPY pom.xml .
COPY producer-service/pom.xml producer-service/pom.xml
COPY consumer-service/pom.xml consumer-service/pom.xml

RUN mvn -B -pl producer-service -am -DskipTests dependency:go-offline

COPY producer-service/src producer-service/src

RUN mvn -B -pl producer-service -am -DskipTests package

FROM eclipse-temurin:24-jre

RUN apt-get update \
    && apt-get install -y --no-install-recommends curl \
    && rm -rf /var/lib/apt/lists/* \
    && groupadd --system app \
    && useradd --system --gid app app

WORKDIR /app

COPY --from=build --chown=app:app /workspace/producer-service/target/producer-service-1.0-SNAPSHOT.jar app.jar

USER app

EXPOSE 8080 9090

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
