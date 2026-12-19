FROM gradle:jdk27-alpine AS builder

WORKDIR /source

#Copy individuals-api sources
COPY ./individuals-api/settings.gradle.kts ./settings.gradle.kts
COPY ./individuals-api/src ./src
COPY ./individuals-api/openapi ./openapi
COPY ./individuals-api/build.gradle.kts ./build.gradle.kts
COPY ./individuals-api/dev.env ./.env
COPY ../_gradle ../_gradle

#Build project
RUN gradle --no-daemon clean genApi genApi bootJar -x test

FROM eclipse-temurin:27-jre

RUN apt-get update && apt-get install -y curl

WORKDIR /app

COPY --from=builder /source/build/libs/*.jar ./individuals-api.jar

EXPOSE 8081
ENTRYPOINT ["java", "-jar", "individuals-api.jar", "--spring.profiles.active=prod"]