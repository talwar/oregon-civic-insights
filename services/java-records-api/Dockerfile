# ============================================================
# Oregon Public Records API — INTENTIONALLY VULNERABLE DEMO
# Multi-stage build
# ============================================================

# ---- Build stage ----
FROM maven:3.8-openjdk-11 AS build
WORKDIR /build
COPY pom.xml .
RUN mvn -B dependency:go-offline
COPY src ./src
RUN mvn -B clean package -DskipTests

# ---- Runtime stage ----
FROM openjdk:11-jre-slim
WORKDIR /app
COPY --from=build /build/target/java-records-api.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
