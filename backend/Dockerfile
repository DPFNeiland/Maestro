FROM eclipse-temurin:25-jdk-alpine AS build

WORKDIR /workspace
COPY .mvn .mvn
COPY mvnw pom.xml ./
RUN chmod +x mvnw && ./mvnw -B -ntp dependency:go-offline

COPY src src
RUN ./mvnw -B -ntp -DskipTests package

FROM eclipse-temurin:25-jre-alpine

RUN apk add --no-cache curl \
    && addgroup -S qsoft \
    && adduser -S qsoft -G qsoft

WORKDIR /app
COPY --from=build --chown=qsoft:qsoft /workspace/target/qsoft-ai-governance.jar app.jar

USER qsoft
EXPOSE 8080

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
