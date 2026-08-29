# Stage 1: Build application using Maven and Temurin JDK 26
FROM maven:3-eclipse-temurin-26-alpine AS builder
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

# Stage 2: Minimal runtime environment with Java 26
FROM eclipse-temurin:26-jre-alpine
WORKDIR /app
COPY --from=builder /app/target/*.jar app.jar

EXPOSE 8888

ENTRYPOINT ["java", "-jar", "app.jar"]
