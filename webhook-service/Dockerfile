FROM gradle:jdk27-alpine AS builder

WORKDIR /source

#Copy webhook-service sources
COPY ./webhook-service/settings.gradle.kts ./settings.gradle.kts
COPY ./webhook-service/src ./src
COPY ./webhook-service/openapi ./openapi
COPY ./webhook-service/build.gradle.kts ./build.gradle.kts
COPY ./webhook-service/dev.env ./.env
COPY ../_gradle ../_gradle

#Build project
RUN gradle --no-daemon clean genApi genApi bootJar -x test

FROM eclipse-temurin:27-jre

RUN apt-get update && apt-get install -y curl

WORKDIR /app

COPY --from=builder /source/build/libs/*.jar ./webhook-service.jar

EXPOSE 8088
ENTRYPOINT ["java", "-jar", "webhook-service.jar", "--spring.profiles.active=prod"]