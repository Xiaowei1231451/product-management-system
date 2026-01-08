FROM maven:3.9-openjdk-17 AS builder

WORKDIR /app

COPY pom.xml .
COPY gateway-service/pom.xml ./gateway-service/
COPY common/pom.xml ./common/

RUN mvn dependency:go-offline -B

COPY gateway-service/src ./gateway-service/src

RUN mvn clean package -DskipTests -pl gateway-service -am

FROM openjdk:17-slim

WORKDIR /app

COPY --from=builder /app/gateway-service/target/gateway-service-*.jar app.jar

EXPOSE 7573

ENTRYPOINT ["java", "-jar", "app.jar"]
