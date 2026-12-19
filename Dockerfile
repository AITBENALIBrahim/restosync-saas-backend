# ==========================================
# Stage 1: Build Stage
# ==========================================
FROM maven:3.9.6-eclipse-temurin-21-alpine AS builder
WORKDIR /build

# Copy dependency file first to leverage Docker layer caching
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source code and build the executable JAR file
COPY src ./src
RUN mvn clean package -DskipTests

# ==========================================
# Stage 2: Runtime Stage
# ==========================================
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# Install curl for container health checks
RUN apk add --no-cache curl

# Create a non-root system user to enhance security
RUN addgroup -S restosync && adduser -S spring -G restosync
USER spring:restosync

# Copy only the JAR file produced in the first stage
COPY --from=builder /build/target/*.jar app.jar

EXPOSE 8081

# Automatically check container health every 30 seconds via Actuator
HEALTHCHECK --interval=30s --timeout=5s --start-period=25s --retries=3 \
CMD curl -f http://localhost:8081/actuator/health || exit 1

# Run the application with memory usage optimization for containerized environments
ENTRYPOINT ["java", "-XX:+UseContainerSupport", "-XX:MaxRAMPercentage=75.0", "-jar", "app.jar"]