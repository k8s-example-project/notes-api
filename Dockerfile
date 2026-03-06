# Build stage
FROM maven:3.9-eclipse-temurin-21-jammy AS builder

WORKDIR /build

# Copy dependency manifests first for better layer caching
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copy source and build (skip tests for faster image build; run tests in CI)
COPY src ./src
RUN mvn package -DskipTests -B

# Runtime stage
FROM eclipse-temurin:21-jre-jammy

RUN addgroup --system appgroup && adduser --system --ingroup appgroup --no-create-home appuser
USER appuser

WORKDIR /app

# Copy the built artifact from builder stage
COPY --from=builder /build/target/*.jar app.jar

# Default JVM options (tuned for containers)
ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=80.0"

EXPOSE 8080

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
