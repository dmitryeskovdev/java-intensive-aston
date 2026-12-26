FROM maven:3.9.9-eclipse-temurin-21-alpine AS builder
WORKDIR /build

COPY pom.xml .
COPY config-server/pom.xml config-server/
COPY discovery-server/pom.xml discovery-server/
COPY api-gateway/pom.xml api-gateway/
COPY user-service/pom.xml user-service/
COPY notification-service/pom.xml notification-service/

COPY config-server/src config-server/src
COPY discovery-server/src discovery-server/src
COPY api-gateway/src api-gateway/src
COPY user-service/src user-service/src
COPY notification-service/src notification-service/src

RUN mvn clean package -DskipTests -B

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

RUN apk add --no-cache curl

ARG MODULE_NAME
COPY --from=builder /build/${MODULE_NAME}/target/*.jar app.jar

ENTRYPOINT ["java", "-jar", "app.jar"]
