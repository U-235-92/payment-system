FROM gradle:jdk27-alpine AS builder

WORKDIR /source

#Copy person-service sources
COPY ./person-service/settings.gradle.kts ./settings.gradle.kts
COPY ./person-service/src ./src
COPY ./person-service/openapi ./openapi
COPY ./person-service/build.gradle.kts ./build.gradle.kts
COPY ./person-service/dev.env ./.env
COPY ../_gradle ../_gradle

#Build project
RUN gradle --no-daemon clean genApi genApi bootJar -x test

FROM eclipse-temurin:27-jre

RUN apt-get update && apt-get install -y curl

WORKDIR /app

COPY --from=builder /source/build/libs/*.jar ./person-service.jar

EXPOSE 8082
ENTRYPOINT ["java", "-jar", "person-service.jar", "--spring.profiles.active=prod"]