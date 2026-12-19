FROM gradle:jdk27-alpine AS builder

WORKDIR /source

#Copy currency-rate-service sources
COPY ./currency-rate-service/settings.gradle.kts ./settings.gradle.kts
COPY ./currency-rate-service/src ./src
COPY ./currency-rate-service/openapi ./openapi
COPY ./currency-rate-service/build.gradle.kts ./build.gradle.kts
COPY ./currency-rate-service/dev.env ./.env
COPY ../_gradle ../_gradle

#Build project
RUN gradle --no-daemon clean genApi genApi bootJar -x test

FROM eclipse-temurin:27-jre

RUN apt-get update && apt-get install -y curl

WORKDIR /app

COPY --from=builder /source/build/libs/*.jar ./currency-rate-service.jar

EXPOSE 8085
ENTRYPOINT ["java", "-jar", "currency-rate-service.jar", "--spring.profiles.active=prod"]