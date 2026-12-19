FROM gradle:jdk27-alpine AS builder

WORKDIR /source

#Copy transaction-service sources
COPY ./transaction-service/settings.gradle.kts ./settings.gradle.kts
COPY ./transaction-service/src ./src
COPY ./transaction-service/openapi ./openapi
COPY ./transaction-service/build.gradle.kts ./build.gradle.kts
COPY ./transaction-service/dev.env ./.env
COPY ../_gradle ../_gradle

#Build project
RUN gradle --no-daemon clean genApi genApi bootJar -x test

FROM eclipse-temurin:27-jre

RUN apt-get update && apt-get install -y curl

WORKDIR /app

COPY --from=builder /source/build/libs/*.jar ./transaction-service.jar

EXPOSE 8083
ENTRYPOINT ["java", "-jar", "transaction-service.jar", "--spring.profiles.active=prod"]