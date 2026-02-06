ARG MSVC_NAME=jl-msa-cuenta

FROM eclipse-temurin:21-jdk AS builder

ARG MSVC_NAME

WORKDIR /app/$MSVC_NAME

COPY ./$MSVC_NAME/gradlew .
COPY ./$MSVC_NAME/gradle ./gradle
COPY ./$MSVC_NAME/build.gradle .
COPY ./$MSVC_NAME/settings.gradle .
COPY ./$MSVC_NAME/src ./src

RUN chmod +x ./gradlew && ./gradlew clean build -x test --no-daemon

FROM eclipse-temurin:21-jre

ARG MSVC_NAME=jl-msa-cuenta

WORKDIR /app
RUN mkdir ./logs

ARG TARGET_FOLDER=/app/$MSVC_NAME/build/libs
COPY --from=builder $TARGET_FOLDER/*.jar app.jar

ARG PORT_APP=8082
ENV PORT=$PORT_APP
EXPOSE $PORT

ENTRYPOINT ["java", "-jar", "app.jar"]