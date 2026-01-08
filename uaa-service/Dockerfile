FROM maven:3.9-openjdk-17 AS builder

WORKDIR /app

COPY pom.xml .
COPY uaa-service/pom.xml ./uaa-service/
COPY common/pom.xml ./common/

RUN mvn dependency:go-offline -B

COPY uaa-service/src ./uaa-service/src

RUN mvn clean package -DskipTests -pl uaa-service -am

FROM openjdk:17-slim

WORKDIR /app

COPY --from=builder /app/uaa-service/target/uaa-service-*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
