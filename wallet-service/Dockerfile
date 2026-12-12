FROM gradle:jdk27-alpine AS builder

WORKDIR /source

#Copy wallet-service sources
COPY ./wallet-service/settings.gradle.kts ./settings.gradle.kts
COPY ./wallet-service/src ./src
COPY ./wallet-service/openapi ./openapi
COPY ./wallet-service/build.gradle.kts ./build.gradle.kts
COPY ./wallet-service/dev.env ./.env
COPY ../_gradle ../_gradle

#Build project
RUN gradle --no-daemon clean genApi genApi bootJar -x test

FROM eclipse-temurin:27-jre

RUN apt-get update && apt-get install -y curl

WORKDIR /app

COPY --from=builder /source/build/libs/*.jar ./wallet-service.jar

EXPOSE 8084
ENTRYPOINT ["java", "-jar", "wallet-service.jar", "--spring.profiles.active=prod"]