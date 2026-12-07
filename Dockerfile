# Stage 1: Build the application
FROM maven:3.9-eclipse-temurin-21@sha256:99e61abcff91a9b1333463bd8451fb18495d6eba9250ac66a338b518f8278320 AS builder

ENV MAVEN_OPTS="-Xmx384m"

WORKDIR /app

COPY pom.xml .

RUN mvn dependency:go-offline -B

COPY src ./src

RUN mvn clean verify -B -DskipITs


# Stage 2: Hardened runtime
FROM eclipse-temurin:21-jre-noble@sha256:54999a956a8bf8be9af0052790a6a832bf91a62fad3199fd194c3cc28057fc62

WORKDIR /app

RUN groupadd --system --gid 999 spring \
    && useradd --system --uid 999 --gid 999 \
       --no-create-home --shell /usr/sbin/nologin spring

COPY --from=builder --chown=0:0 --chmod=444 \
    /app/target/inventory-service-0.0.1-SNAPSHOT.jar app.jar

USER 999:999

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
