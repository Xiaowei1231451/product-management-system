FROM maven:3.9-openjdk-17 AS builder

WORKDIR /app

COPY pom.xml .
COPY product-service/pom.xml ./product-service/
COPY common/pom.xml ./common/

RUN mvn dependency:go-offline -B

COPY product-service/src ./product-service/src

RUN mvn clean package -DskipTests -pl product-service -am

FROM openjdk:17-slim

WORKDIR /app

COPY --from=builder /app/product-service/target/product-service-*.jar app.jar

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "app.jar"]
