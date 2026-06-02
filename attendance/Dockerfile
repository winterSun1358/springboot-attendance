# =====================================
# 后端 Dockerfile — 多阶段构建
# =====================================

# Stage 1: Build
FROM eclipse-temurin:21-jdk-alpine AS builder
WORKDIR /build
COPY mvnw pom.xml ./
COPY .mvn .mvn
RUN ./mvnw dependency:go-offline -B
COPY src src
RUN ./mvnw package -DskipTests -B

# Stage 2: Run
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=builder /build/target/attendance.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
